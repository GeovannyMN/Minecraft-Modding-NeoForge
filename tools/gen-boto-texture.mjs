#!/usr/bin/env node
// Gera a textura 64x64 do boto: 5 cores chapadas, transicoes duras, sem gradiente.
// Uso: node tools/gen-boto-texture.mjs
// Imprime os texOffs para conferir com BotoModel.createBodyLayer().
import { writeFileSync } from "node:fs";
import { deflateSync } from "node:zlib";

const SIZE = 64;
const PALETTE = {
  PINK: "#E8A1AD",   // flanco
  ROSE: "#D07E8E",   // faixa entre o dorso e o flanco
  DEEP: "#B05E70",   // dorso, nadadeiras, cauda
  CREAM: "#F7DDE0",  // barriga
  INK: "#3A202A",    // olho, boca, espiraculo
};

// Caixas do rig: id -> { w, h, d, paint(face, lx, ly) }.
// lx/ly sao pixels dentro da face, com a orientacao que o modelo amostra.
const boxes = new Map();

function flank(ly, h) {
  if (ly === 0) return "DEEP";
  if (ly === 1) return "ROSE";
  if (ly >= h - 1) return "CREAM";
  return "PINK";
}

function bodyBox(id, w, h, d) {
  boxes.set(id, {
    w, h, d,
    paint(face, lx, ly) {
      if (face === "down") return "CREAM";
      if (face === "up") return "DEEP";
      return flank(ly, h);
    },
  });
}

bodyBox("body/chest", 8, 7, 9);
bodyBox("body/mid", 7, 6, 7);
bodyBox("body/stock", 4, 4, 7);

// Melon: bandas iguais, mais olho 2x2 no extremo frontal dos flancos.
boxes.set("head/melon", {
  w: 7, h: 6, d: 6,
  paint(face, lx, ly, w, h, d) {
    if (face === "down") return "CREAM";
    if (face === "up") {
      // Espiraculo: 1x2 no centro, logo atras da borda frontal (ly = d-1).
      return lx === Math.floor(w / 2) && ly >= d - 2 ? "INK" : "DEEP";
    }
    if (face === "west" && lx >= d - 2 && ly >= 2 && ly <= 3) return "INK";
    if (face === "east" && lx <= 1 && ly >= 2 && ly <= 3) return "INK";
    return flank(ly, h);
  },
});

// Testa em degrau: so a face de cima aparece; o resto e rosa.
boxes.set("head/brow", {
  w: 5, h: 1, d: 3,
  paint(face) {
    if (face === "up") return "DEEP";
    if (face === "down") return "PINK";
    return "ROSE";
  },
});

// Rostro: lado rosa com linha de boca INK na fileira de baixo, dorso escuro.
boxes.set("head/rostrum", {
  w: 3, h: 2, d: 5,
  paint(face, lx, ly) {
    if (face === "up") return "DEEP";
    if (face === "down") return "CREAM";
    if (face === "north") return ly === 1 ? "INK" : "PINK";
    if (face === "south") return "PINK";
    return ly === 1 ? "INK" : "PINK";
  },
});

// Nadadeira dorsal: toda DEEP (silhueta escura).
for (const id of ["dorsal/base", "dorsal/tip"]) {
  boxes.set(id, {
    w: id.endsWith("base") ? 2 : 1,
    h: 2,
    d: id.endsWith("base") ? 4 : 3,
    paint() { return "DEEP"; },
  });
}

// Cauda: topo DEEP, baixo CREAM, bordas DEEP.
boxes.set("tail/fluke", {
  w: 12, h: 1, d: 6,
  paint(face) {
    return face === "down" ? "CREAM" : "DEEP";
  },
});

// Peitorais: espessura 1, entao as faces largas sao west/east -> DEEP.
for (const side of ["right_fin", "left_fin"]) {
  boxes.set(`${side}/base`, { w: 1, h: 3, d: 5, paint() { return "DEEP"; } });
  boxes.set(`${side}/tip`, { w: 1, h: 2, d: 3, paint() { return "DEEP"; } });
}

// Packing em prateleiras: altura decrescente, sobra zero (regioes podem encostar).
const layout = new Map();
const packing = [...boxes.entries()]
  .map(([id, box]) => ({ id, rw: 2 * (box.w + box.d), rh: box.d + box.h, ...box }))
  .sort((a, b) => b.rh - a.rh || b.rw - a.rw);

let shelfY = 0;
let cursorX = 0;
let shelfH = 0;
for (const box of packing) {
  if (cursorX + box.rw > SIZE) {
    shelfY += shelfH;
    cursorX = 0;
    shelfH = 0;
  }
  if (shelfY + box.rh > SIZE) {
    throw new Error(`layout nao cabe em ${SIZE}x${SIZE} (parou em ${box.id})`);
  }
  layout.set(box.id, { u: cursorX, v: shelfY, ...box });
  cursorX += box.rw;
  shelfH = Math.max(shelfH, box.rh);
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
const rgb = (hex) => [parseInt(hex.slice(1, 3), 16), parseInt(hex.slice(3, 5), 16), parseInt(hex.slice(5, 7), 16)];

for (const l of layout.values()) {
  for (const face of ["down", "up", "west", "north", "east", "south"]) {
    const r = faceRect(l, face);
    for (let ly = 0; ly < r.h; ly++) {
      for (let lx = 0; lx < r.w; lx++) {
        const key = l.paint(face, lx, ly, l.w, l.h, l.d);
        const [red, green, blue] = rgb(PALETTE[key]);
        const offset = ((r.y + ly) * SIZE + r.x + lx) * 4;
        pixels[offset] = red;
        pixels[offset + 1] = green;
        pixels[offset + 2] = blue;
        pixels[offset + 3] = 255;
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
const ihdr = Buffer.alloc(13);
ihdr.writeUInt32BE(SIZE, 0);
ihdr.writeUInt32BE(SIZE, 4);
ihdr[8] = 8;  // bit depth
ihdr[9] = 6;  // RGBA
const raw = Buffer.alloc((SIZE * 4 + 1) * SIZE);
for (let y = 0; y < SIZE; y++) {
  raw[y * (SIZE * 4 + 1)] = 0; // filtro none
  pixels.copy(raw, y * (SIZE * 4 + 1) + 1, y * SIZE * 4, (y + 1) * SIZE * 4);
}
const png = Buffer.concat([
  Buffer.from([0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A]),
  chunk("IHDR", ihdr),
  chunk("IDAT", deflateSync(raw, { level: 9 })),
  chunk("IEND", Buffer.alloc(0)),
]);
writeFileSync("src/main/resources/assets/vohasarpro/textures/entity/boto.png", png);

for (const [id, l] of [...layout].sort((a, b) => a[0].localeCompare(b[0]))) {
  console.log(`${id.padEnd(18)} texOffs(${l.u}, ${l.v})  ${l.w}x${l.h}x${l.d}`);
}
console.log(`png ${SIZE}x${SIZE}, ${layout.size} regioes, ${new Set(Object.values(PALETTE)).size} cores`);
