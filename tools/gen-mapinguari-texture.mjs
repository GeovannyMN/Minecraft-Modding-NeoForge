#!/usr/bin/env node
// Gera as texturas 128x128 do Mapinguari: corpo (mapinguari.png) e mascara emissiva dos olhos
// (mapinguari_glow.png). Uso: node tools/gen-mapinguari-texture.mjs [--preview out.png]
//   [--yaw 30] [--pitch 18]
// Imprime os texOffs para conferir com MapinguariModel.createBodyLayer().
import { writeFileSync } from "node:fs";
import { deflateSync } from "node:zlib";

const SIZE = 128;
const PALETTE = {
  FUR_DARK: "#241A12",
  FUR: "#3B2C1E",
  FUR_LIGHT: "#55402A",
  MANE: "#6A5134",
  MANE_LIGHT: "#8A6B45",
  SKIN: "#7A5F45",
  SKIN_DARK: "#55412D",
  BONE: "#DCCBA4",
  BONE_DARK: "#A48E68",
  MAW: "#120A07",
  TONGUE: "#6E2023",
  EYE: "#FFB020",
  EYE_HI: "#FFF0B8",
  EYE_DARK: "#0A0604",
  SCAR: "#9A7B54",
};

const FACES = ["down", "up", "west", "north", "east", "south"];
const rgb = (hex) => [parseInt(hex.slice(1, 3), 16), parseInt(hex.slice(3, 5), 16), parseInt(hex.slice(5, 7), 16)];

// ---- ruido deterministico (a textura tem que sair igual a cada execucao) ----
function rand(seed, face, x, y) {
  let h = (seed * 374761393 + FACES.indexOf(face) * 668265263 + x * 2147483647 + y * 1274126177) >>> 0;
  h = (h ^ (h >>> 13)) * 1103515245 >>> 0;
  return ((h ^ (h >>> 16)) >>> 0) / 4294967295;
}

function fur(seed, face, x, y, w, h, belly = true) {
  const r = rand(seed, face, x, y);
  let key = r < 0.2 ? "FUR_DARK" : r > 0.9 ? "FUR_LIGHT" : "FUR";
  if ((x + seed * 3) % 7 === 0) key = "FUR_DARK";
  else if ((x + seed * 5) % 13 === 0 && key === "FUR") key = "FUR_LIGHT";
  if (face !== "up" && face !== "down") {
    if (y === 0) key = "FUR_DARK";
    else if (belly && y >= h - 2 && key !== "FUR_DARK") key = "FUR_LIGHT";
  }
  return key;
}

function mane(seed, face, x, y) {
  const r = rand(seed, face, x, y);
  let key = r < 0.34 ? "FUR_DARK" : r < 0.78 ? "MANE" : "MANE_LIGHT";
  if ((x + seed) % 5 === 0) key = "FUR_DARK";
  if ((x * 2 + seed) % 11 === 0) key = "MANE_LIGHT";
  return key;
}

function skin(seed, face, x, y) {
  const r = rand(seed, face, x, y);
  return r < 0.3 ? "SKIN_DARK" : r > 0.9 ? "FUR_LIGHT" : "SKIN";
}

function bone(seed, x, y) {
  return rand(seed, "north", x, y) < 0.4 ? "BONE_DARK" : "BONE";
}

function scarAt(scars, face, x, y) {
  return scars.some((s) => s.face === face && x === s.x + (y - s.y) && y >= s.y && y < s.y + s.len);
}

function furBox(seed, { belly = true, scars = [] } = {}) {
  return (face, x, y, w, h) => {
    if (scarAt(scars, face, x, y)) return "SCAR";
    return fur(seed, face, x, y, w, h, belly);
  };
}

const maneBox = (seed) => (face, x, y) => mane(seed, face, x, y);
const clawBox = (seed) => (face, x, y) => (y === 0 ? "BONE_DARK" : bone(seed, x, y));

function tooth(seed, x) {
  return (x + seed) % 2 === 0 ? "BONE" : "MAW";
}

// ---- caixas do rig (coordenadas de mundo: chao em y=24, frente em -z) ----
const boxes = [];
const box = (id, x, y, z, w, h, d, paint) => boxes.push({ id, x, y, z, w, h, d, paint });

// Corpo: peito largo, corcova, ombreiras e a boca na barriga.
box("body/torso", -8, 6, -5, 16, 11, 10, furBox(1, {
  scars: [{ face: "west", x: 2, y: 2, len: 6 }, { face: "east", x: 6, y: 4, len: 5 }],
}));
box("body/chest", -9, 0, -5.5, 18, 10, 11, furBox(2, {
  scars: [{ face: "north", x: 3, y: 1, len: 7 }, { face: "north", x: 13, y: 2, len: 4 }],
}));
box("body/hump", -7, -8, 0, 14, 10, 5, maneBox(3));
box("body/deltoid_right", -12, -6, -4, 4, 7, 8, maneBox(4));
box("body/deltoid_left", 8, -6, -4, 4, 7, 8, maneBox(5));
box("body/belly_maw", -4, 12, -6, 8, 4, 1, (face, x, y, w, h) => {
  if (face !== "north") return "FUR_DARK";
  if (y === 0) return tooth(0, x);
  if (y === h - 1) return tooth(1, x);
  return x >= 1 && x <= w - 2 ? "TONGUE" : "MAW";
});

// Cabeca: craneo com olhos nos cantos, testa pesada, focinho e presas.
box("head/skull", -6, -4, -13, 12, 10, 8, (face, x, y, w, h) => {
  if (face === "north") {
    const eyeRight = x <= 1 && y >= 2 && y <= 3;
    const eyeLeft = x >= w - 2 && y >= 2 && y <= 3;
    if (eyeRight) return x === 0 && y === 2 ? "EYE_HI" : "EYE";
    if (eyeLeft) return x === w - 1 && y === 2 ? "EYE_HI" : "EYE";
    if (y <= 1) return x % 2 === 0 ? "FUR_DARK" : "MANE";
    if ((x === 2 || x === 3 || x === w - 3 || x === w - 4) && y <= 4) return "EYE_DARK";
    if (y >= 8) return "SKIN";
    return fur(9, face, x, y, w, h, false);
  }
  if (face === "west" || face === "east") {
    const front = face === "west" ? x >= 6 : x <= 1;
    if (front && y >= 2 && y <= 3) {
      return y === 2 && (face === "west" ? x === 6 : x === 0) ? "EYE_HI" : "EYE";
    }
    if ((face === "west" ? x === 5 : x === 2) && y >= 2 && y <= 4) return "EYE_DARK";
    if (y <= 1) return "FUR_DARK";
    return fur(9, face, x, y, w, h, false);
  }
  if (face === "up") return mane(9, face, x, y);
  if (face === "down") return "FUR_DARK";
  return fur(9, face, x, y, w, h, false);
});
box("head/brow", -5.5, -6, -14.5, 11, 2, 2, (face, x, y) => {
  if (face === "north") {
    if (y === 0) return "FUR_DARK";
    return x <= 3 || x >= 7 ? "BONE_DARK" : "FUR_DARK";
  }
  return mane(10, face, x, y);
});
box("head/muzzle", -4.5, 0, -17, 9, 5, 5, (face, x, y, w, h) => {
  if (face === "north") {
    if (y === 0) return "FUR_DARK";
    if (y === 2 && (x === 2 || x === 6)) return "MAW";
    if (y === h - 1) return tooth(0, x);
    return skin(11, face, x, y);
  }
  if (face === "down") {
    if (y === 0 || y === h - 1) return tooth(1, x);
    return x >= 1 && x <= w - 2 ? "TONGUE" : "MAW";
  }
  if (face === "west" || face === "east") {
    if (y === h - 1) return "MAW";
    if (y === 0) return "FUR_DARK";
    return skin(11, face, x, y);
  }
  if (face === "up") return fur(11, face, x, y, w, h, false);
  return "FUR_DARK";
});
box("head/fang_right", -4, 5, -16, 1, 1, 1, (face, x, y) => bone(12, x, y));
box("head/fang_left", 3, 5, -16, 1, 1, 1, (face, x, y) => bone(12, x, y));

// Mandibula: parte solta, filha da cabeca; o queixo e as presas de baixo.
box("jaw/mandible", -4, 6.5, -16.5, 8, 3, 4, (face, x, y, w, h) => {
  if (face === "up") {
    if (y === 0 || y === h - 1) return tooth(0, x);
    return x >= 1 && x <= w - 2 ? "TONGUE" : "MAW";
  }
  if (face === "north") {
    if (y === 0) return tooth(1, x);
    return skin(13, face, x, y);
  }
  if (face === "west" || face === "east") {
    return y === 0 ? "MAW" : fur(13, face, x, y, w, h, false);
  }
  return fur(13, face, x, y, w, h, true);
});
box("jaw/chin", -3.5, 9.5, -15, 7, 1, 2, maneBox(14));
box("jaw/fang_right", -2, 5.5, -15.5, 1, 1, 1, (face, x, y) => bone(15, x, y));
box("jaw/fang_left", 1, 5.5, -15.5, 1, 1, 1, (face, x, y) => bone(15, x, y));

// Bracos longos de knuckle-walker: antebraco grosso, punho enorme e tres garras.
const arm = (side, pivotX, outerFace) => {
  box(`${side}/upper`, pivotX - 3, -1, -3, 6, 12, 6, furBox(side === "right_arm" ? 16 : 17, {
    belly: false,
    scars: [{ face: outerFace, x: 2, y: 5, len: 4 }],
  }));
  box(`${side}/forearm`, pivotX - 3.5, 9, -3.5, 7, 9, 7, furBox(side === "right_arm" ? 18 : 19, {
    belly: false,
    scars: [{ face: outerFace, x: 1, y: 4, len: 3 }],
  }));
  box(`${side}/fist`, pivotX - 4, 17, -4.5, 8, 4, 9, (face, x, y, w, h) => {
    if (face === "up" && y === 0 && (x === 1 || x === 4 || x === 7)) return "BONE_DARK";
    if (face === "north" && y === 0 && (x === 1 || x === 4 || x === 7)) return "BONE";
    return fur(20, face, x, y, w, h, false);
  });
  for (const offset of [-3.5, -0.5, 2.5]) {
    box(`${side}/claw_${offset}`, pivotX + offset, 19, -5.5, 1, 3, 1, clawBox(21));
  }
};
arm("right_arm", -10.5, "west");
arm("left_arm", 10.5, "east");

// Pernas curtas e pesadas, com pe largo e tres garras na frente.
const leg = (side, pivotX) => {
  box(`${side}/thigh`, pivotX - 3.5, 16, -4, 7, 6, 8, furBox(side === "right_leg" ? 22 : 23, {
    belly: false,
  }));
  box(`${side}/foot`, pivotX - 4, 20, -5, 8, 3, 10, (face, x, y, w, h) => {
    if (face === "up") return mane(24, face, x, y);
    return fur(24, face, x, y, w, h, face === "south");
  });
  for (const offset of [-3.5, -0.5, 2.5]) {
    box(`${side}/toe_${offset}`, pivotX + offset, 22, -7, 1, 2, 2, clawBox(25));
  }
};
leg("right_leg", -5);
leg("left_leg", 5);

// Cauda curta com tufo de juba.
box("tail/tail", -2, 12, 4.5, 4, 4, 9, furBox(26, { belly: false }));
box("tail/tuft", -2.5, 11.5, 12.5, 5, 5, 4, maneBox(27));

// ---- shelf packing (altura decrescente; regioes podem encostar, nao sobrepor) ----
const layout = new Map();
const packing = boxes
  .map((b) => ({ ...b, rw: 2 * (b.w + b.d), rh: b.h + b.d }))
  .sort((a, b) => b.rh - a.rh || b.rw - a.rw);

let shelfY = 0;
let cursorX = 0;
let shelfH = 0;
for (const b of packing) {
  if (cursorX + b.rw > SIZE) {
    shelfY += shelfH;
    cursorX = 0;
    shelfH = 0;
  }
  if (shelfY + b.rh > SIZE) {
    throw new Error(`layout nao cabe em ${SIZE}x${SIZE} (parou em ${b.id})`);
  }
  layout.set(b.id, { u: cursorX, v: shelfY, ...b });
  cursorX += b.rw;
  shelfH = Math.max(shelfH, b.rh);
}

// Mapa face -> retangulo na textura, igual a ModelPart.Cube (1.21.1).
function faceRect(l, face) {
  const { u, v, w, h, d } = l;
  switch (face) {
    case "down": return { x: u + d, y: v, w, h: d };
    case "up": return { x: u + d + w, y: v, w, h: d };
    case "west": return { x: u, y: v + d, w: d, h };
    case "north": return { x: u + d, y: v + d, w, h };
    case "east": return { x: u + d + w, y: v + d, w: d, h };
    case "south": return { x: u + 2 * d + w, y: v + d, w, h };
    default: throw new Error(face);
  }
}

const pixels = Buffer.alloc(SIZE * SIZE * 4); // transparente
const glow = Buffer.alloc(SIZE * SIZE * 4); // mascara emissiva

for (const l of layout.values()) {
  for (const face of FACES) {
    const r = faceRect(l, face);
    for (let ly = 0; ly < r.h; ly++) {
      for (let lx = 0; lx < r.w; lx++) {
        const key = l.paint(face, lx, ly, r.w, r.h, l.d);
        const [red, green, blue] = rgb(PALETTE[key]);
        const o = ((r.y + ly) * SIZE + r.x + lx) * 4;
        pixels[o] = red;
        pixels[o + 1] = green;
        pixels[o + 2] = blue;
        pixels[o + 3] = 255;
        if (key === "EYE" || key === "EYE_HI") {
          glow[o] = red;
          glow[o + 1] = green;
          glow[o + 2] = blue;
          glow[o + 3] = 255;
        }
      }
    }
  }
}

// ---- PNG minimo (IHDR + IDAT + IEND), sem dependencias ----
const crcTable = new Uint32Array(256).map((_, n) => {
  let c = n;
  for (let k = 0; k < 8; k++) c = c & 1 ? 0xEDB88320 ^ (c >>> 1) : c >>> 1;
  return c >>> 0;
});
function crc32(buf) {
  let c = 0xFFFFFFFF;
  for (const byte of buf) c = crcTable[(c ^ byte) & 0xFF] ^ (c >>> 8);
  return (c ^ 0xFFFFFFFF) >>> 0;
}
function chunk(type, data) {
  const length = Buffer.alloc(4);
  length.writeUInt32BE(data.length);
  const body = Buffer.concat([Buffer.from(type, "ascii"), data]);
  const crc = Buffer.alloc(4);
  crc.writeUInt32BE(crc32(body));
  return Buffer.concat([length, body, crc]);
}
function encode(width, height, buffer) {
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(width, 0);
  ihdr.writeUInt32BE(height, 4);
  ihdr[8] = 8;
  ihdr[9] = 6;
  const raw = Buffer.alloc((width * 4 + 1) * height);
  for (let y = 0; y < height; y++) {
    raw[y * (width * 4 + 1)] = 0;
    buffer.copy(raw, y * (width * 4 + 1) + 1, y * width * 4, (y + 1) * width * 4);
  }
  return Buffer.concat([
    Buffer.from([0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A]),
    chunk("IHDR", ihdr),
    chunk("IDAT", deflateSync(raw, { level: 9 })),
    chunk("IEND", Buffer.alloc(0)),
  ]);
}
writeFileSync("src/main/resources/assets/vohasarpro/textures/entity/mapinguari.png", encode(SIZE, SIZE, pixels));
writeFileSync("src/main/resources/assets/vohasarpro/textures/entity/mapinguari_glow.png", encode(SIZE, SIZE, glow));

for (const [id, l] of [...layout].sort((a, b) => a[0].localeCompare(b[0]))) {
  console.log(`${id.padEnd(24)} texOffs(${l.u}, ${l.v})  ${l.w}x${l.h}x${l.d}`);
}
const area = boxes.reduce((sum, b) => sum + 2 * (b.w + b.d) * (b.h + b.d), 0);
console.log(`png ${SIZE}x${SIZE}, ${layout.size} regioes, ${area} texels, ${new Set(Object.values(PALETTE)).size} cores`);

// ---- previa isometrica opcional (textura amostrada por face) ----
const arg = (name, fallback) => {
  const index = process.argv.indexOf(name);
  return index > 0 && process.argv[index + 1] ? Number(process.argv[index + 1]) : fallback;
};
const previewIndex = process.argv.indexOf("--preview");
if (previewIndex > 0 && process.argv[previewIndex + 1]) {
  const W = 640;
  const H = 600;
  const out = Buffer.alloc(W * H * 4);
  for (let i = 0; i < out.length; i += 4) {
    out[i] = 22; out[i + 1] = 20; out[i + 2] = 24; out[i + 3] = 255;
  }
  const yaw = arg("--yaw", 32) * Math.PI / 180;
  const pitch = arg("--pitch", 18) * Math.PI / 180;
  const cosY = Math.cos(yaw), sinY = Math.sin(yaw);
  const cosP = Math.cos(pitch), sinP = Math.sin(pitch);
  const SCALE = 10;
  const CENTER_X = 0, CENTER_Y = 7, CENTER_Z = -1;
  const project = (x, y, z) => {
    const cx = x - CENTER_X, cy = y - CENTER_Y, cz = z - CENTER_Z;
    const x1 = cx * cosY + cz * sinY;
    const z1 = -cx * sinY + cz * cosY;
    const y2 = cy * cosP - z1 * sinP;
    const depth = cy * sinP + z1 * cosP;
    return [W / 2 + x1 * SCALE, H / 2 + y2 * SCALE, depth];
  };
  const corner = (b, v) => {
    const { x, y, z, w, h, d } = b;
    switch (v) {
      case 0: return [x, y, z];
      case 1: return [x + w, y, z];
      case 2: return [x + w, y + h, z];
      case 3: return [x, y + h, z];
      case 4: return [x, y, z + d];
      case 5: return [x + w, y, z + d];
      case 6: return [x + w, y + h, z + d];
      case 7: return [x, y + h, z + d];
      default: throw new Error(v);
    }
  };
  const faceVertices = {
    down: [5, 4, 0, 1],
    up: [2, 3, 7, 6],
    west: [0, 4, 7, 3],
    north: [1, 0, 3, 2],
    east: [5, 1, 2, 6],
    south: [4, 5, 6, 7],
  };
  const faceUv = (l, face) => {
    const { u, v, w, h, d } = l;
    switch (face) {
      case "down": return [[u + d + w, v], [u + d, v], [u + d, v + d], [u + d + w, v + d]];
      case "up": return [[u + d + 2 * w, v + d], [u + d + w, v + d], [u + d + w, v], [u + d + 2 * w, v]];
      case "west": return [[u + d, v + d], [u, v + d], [u, v + d + h], [u + d, v + d + h]];
      case "north": return [[u + d + w, v + d], [u + d, v + d], [u + d, v + d + h], [u + d + w, v + d + h]];
      case "east": return [[u + 2 * d + w, v + d], [u + d + w, v + d], [u + d + w, v + d + h], [u + 2 * d + w, v + d + h]];
      case "south": return [[u + 2 * d + 2 * w, v + d], [u + 2 * d + w, v + d], [u + 2 * d + w, v + d + h], [u + 2 * d + 2 * w, v + d + h]];
      default: throw new Error(face);
    }
  };

  const faces = [];
  for (const b of boxes) {
    const l = layout.get(b.id);
    for (const face of FACES) {
      const corners = faceVertices[face].map((v) => project(...corner(b, v)));
      const uv = faceUv(l, face).map(([u, v]) => [u / SIZE, v / SIZE]);
      const depth = corners.reduce((sum, c) => sum + c[2], 0) / 4;
      faces.push({ face, corners, uv, depth });
    }
  }
  faces.sort((a, b) => b.depth - a.depth);

  const edge = (ax, ay, bx, by, px, py) => (bx - ax) * (py - ay) - (by - ay) * (px - ax);
  function triangle(ax, ay, bx, by, cx, cy, ua, va, ub, vb, uc, vc) {
    const minX = Math.max(0, Math.floor(Math.min(ax, bx, cx)));
    const maxX = Math.min(W - 1, Math.ceil(Math.max(ax, bx, cx)));
    const minY = Math.max(0, Math.floor(Math.min(ay, by, cy)));
    const maxY = Math.min(H - 1, Math.ceil(Math.max(ay, by, cy)));
    const area = (bx - ax) * (cy - ay) - (by - ay) * (cx - ax);
    if (Math.abs(area) < 1e-6) return;
    for (let py = minY; py <= maxY; py++) {
      for (let px = minX; px <= maxX; px++) {
        const w0 = edge(bx, by, cx, cy, px + 0.5, py + 0.5) / area;
        const w1 = edge(cx, cy, ax, ay, px + 0.5, py + 0.5) / area;
        const w2 = edge(ax, ay, bx, by, px + 0.5, py + 0.5) / area;
        if (w0 < 0 || w1 < 0 || w2 < 0) continue;
        const u = ua * w0 + ub * w1 + uc * w2;
        const v = va * w0 + vb * w1 + vc * w2;
        const tu = Math.min(SIZE - 1, Math.max(0, Math.floor(u * SIZE)));
        const tv = Math.min(SIZE - 1, Math.max(0, Math.floor(v * SIZE)));
        const src = (tv * SIZE + tu) * 4;
        if (pixels[src + 3] === 0) continue;
        const o = (py * W + px) * 4;
        out[o] = pixels[src];
        out[o + 1] = pixels[src + 1];
        out[o + 2] = pixels[src + 2];
        out[o + 3] = 255;
      }
    }
  }

  for (const { corners, uv } of faces) {
    const p = corners.map(([x, y]) => [x, y]);
    const q = uv.map(([u, v]) => [u, v]);
    triangle(p[0][0], p[0][1], p[1][0], p[1][1], p[2][0], p[2][1], q[0][0], q[0][1], q[1][0], q[1][1], q[2][0], q[2][1]);
    triangle(p[0][0], p[0][1], p[2][0], p[2][1], p[3][0], p[3][1], q[0][0], q[0][1], q[2][0], q[2][1], q[3][0], q[3][1]);
  }
  writeFileSync(process.argv[previewIndex + 1], encode(W, H, out));
  console.log(`preview ${W}x${H} (yaw ${arg("--yaw", 32)}, pitch ${arg("--pitch", 18)})`);
}
