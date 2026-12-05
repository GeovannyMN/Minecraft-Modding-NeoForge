"""Paints assets/vohasarpro/textures/entity/capivara.png on the UV layout of QuadrupedVohasarModel."""

import struct
import zlib

W = H = 64

FUR = (138, 106, 71)
FUR_DARK = (110, 82, 53)
BELLY = (169, 138, 99)
SNOUT = (92, 65, 40)
EYE = (43, 29, 18)

pixels = [[(0, 0, 0, 0) for _ in range(W)] for _ in range(H)]


def fill(x, y, w, h, color):
    for yy in range(y, y + h):
        for xx in range(x, x + w):
            if 0 <= xx < W and 0 <= yy < H:
                pixels[yy][xx] = color + (255,)


def box(u, v, w, h, d, base, overrides=None):
    """Faces of a box in the vanilla layout: up, down, east, north, west, south."""
    overrides = overrides or {}
    faces = {
        "up": (u + d, v, w, d),
        "down": (u + d + w, v, w, d),
        "east": (u, v + d, d, h),
        "north": (u + d, v + d, w, h),
        "west": (u + d + w, v + d, d, h),
        "south": (u + d + w + d, v + d, w, h),
    }
    for name, (x, y, fw, fh) in faces.items():
        fill(x, y, fw, fh, overrides.get(name, base))
    return faces


# body: 10 x 8 x 16 at (0, 0)
body = box(0, 0, 10, 8, 16, FUR, {"up": FUR_DARK, "down": BELLY})
# head: 8 x 8 x 8 at (0, 28)
head = box(0, 28, 8, 8, 8, FUR, {"up": FUR_DARK, "north": SNOUT})
# ears: 2 x 3 x 2 at (36, 0)
box(36, 0, 2, 3, 2, FUR_DARK)
# legs: 3 x 6 x 3 at (40, 28)
box(40, 28, 3, 6, 3, FUR_DARK)
# tail: 2 x 2 x 3 at (52, 0)
box(52, 0, 2, 2, 3, FUR_DARK)

# eyes and nose on the head's front (north) face
nx, ny, nw, nh = head["north"]
fill(nx + 1, ny + 2, 1, 1, EYE)
fill(nx + nw - 2, ny + 2, 1, 1, EYE)
fill(nx + nw // 2 - 1, ny + nh - 2, 2, 1, EYE)

raw = b"".join(b"\x00" + b"".join(struct.pack("4B", *p) for p in row) for row in pixels)


def chunk(tag, data):
    body = tag + data
    return struct.pack(">I", len(data)) + body + struct.pack(">I", zlib.crc32(body) & 0xFFFFFFFF)


png = b"\x89PNG\r\n\x1a\n"
png += chunk(b"IHDR", struct.pack(">IIBBBBB", W, H, 8, 6, 0, 0, 0))
png += chunk(b"IDAT", zlib.compress(raw, 9))
png += chunk(b"IEND", b"")

with open("src/main/resources/assets/vohasarpro/textures/entity/capivara.png", "wb") as f:
    f.write(png)

print("wrote", len(png), "bytes; body north face", body["north"], "head north", head["north"])
