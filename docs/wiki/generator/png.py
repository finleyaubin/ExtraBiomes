"""Just enough PNG to nearest-neighbour upscale Minecraft textures, with no dependencies."""
import struct
import zlib


def read(path):
    data = path.read_bytes()
    pos, idat, palette, trns = 8, b"", b"", b""
    while pos < len(data):
        length, kind = struct.unpack(">I4s", data[pos:pos + 8])
        body = data[pos + 8:pos + 8 + length]
        if kind == b"IHDR":
            w, h, depth, color, _, _, interlace = struct.unpack(">IIBBBBB", body)
        elif kind == b"PLTE":
            palette = body
        elif kind == b"tRNS":
            trns = body
        elif kind == b"IDAT":
            idat += body
        pos += length + 12
    if interlace or depth > 8:
        raise ValueError(f"{path}: interlaced or 16-bit PNGs aren't supported")
    channels = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}[color]
    stride, bpp = (w * channels * depth + 7) // 8, max(1, channels * depth // 8)
    raw, prev, rows = zlib.decompress(idat), bytearray(stride), []
    for y in range(h):
        f, line = raw[y * (stride + 1)], bytearray(raw[y * (stride + 1) + 1:(y + 1) * (stride + 1)])
        for i in range(stride):
            a, b, c = (line[i - bpp] if i >= bpp else 0), prev[i], (prev[i - bpp] if i >= bpp else 0)
            if f == 1:
                p = a
            elif f == 2:
                p = b
            elif f == 3:
                p = (a + b) // 2
            elif f == 4:
                p = min((a, b, c), key=lambda v: abs(a + b - c - v))
            else:
                p = 0
            line[i] = (line[i] + p) & 255
        prev = line
        if depth < 8:
            vals = [(line[i * depth // 8] >> (8 - depth - i * depth % 8)) & ((1 << depth) - 1) for i in range(w * channels)]
        else:
            vals = list(line)
        row = []
        for x in range(w):
            v = vals[x * channels:(x + 1) * channels]
            if color == 3:
                i = v[0]
                row.append((*palette[i * 3:i * 3 + 3], trns[i] if i < len(trns) else 255))
            elif color in (0, 4):
                g = v[0] * 255 // ((1 << depth) - 1)
                alpha = v[1] if color == 4 else (0 if len(trns) >= 2 and v[0] == trns[1] else 255)
                row.append((g, g, g, alpha))
            elif color == 2:
                key = tuple(trns[1::2]) if trns else None
                row.append((*v, 0 if tuple(v) == key else 255))
            else:
                row.append(tuple(v))
        rows.append(row)
    return rows


def write(rows, dest):
    def chunk(kind, body):
        return struct.pack(">I", len(body)) + kind + body + struct.pack(">I", zlib.crc32(kind + body))

    raw = b"".join(b"\0" + b"".join(bytes(px) for px in row) for row in rows)
    header = struct.pack(">IIBBBBB", len(rows[0]), len(rows), 8, 6, 0, 0, 0)
    dest.write_bytes(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))


def upscale(src, dest, scale):
    rows = read(src)
    rows = rows[:len(rows[0])]  # first frame of animated textures
    write(scaled(rows, scale), dest)


def write_animation(frames, dest):
    """frames is [(rows, milliseconds)]; one frame is written as a plain PNG."""
    if len(frames) == 1:
        return write(frames[0][0], dest)

    def chunk(kind, body):
        return struct.pack(">I", len(body)) + kind + body + struct.pack(">I", zlib.crc32(kind + body))

    height, width = len(frames[0][0]), len(frames[0][0][0])
    out = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0))
    out += chunk(b"acTL", struct.pack(">II", len(frames), 0))
    sequence = 0
    for n, (rows, ms) in enumerate(frames):
        out += chunk(b"fcTL", struct.pack(">IIIIIHHBB", sequence, width, height, 0, 0, ms, 1000, 1, 0))
        sequence += 1
        data = zlib.compress(b"".join(b"\0" + b"".join(bytes(px) for px in row) for row in rows), 9)
        if n == 0:
            out += chunk(b"IDAT", data)
        else:
            out += chunk(b"fdAT", struct.pack(">I", sequence) + data)
            sequence += 1
    dest.write_bytes(out + chunk(b"IEND", b""))


def scaled(rows, scale):
    return [[px for px in row for _ in range(scale)] for row in rows for _ in range(scale)]
