// Mirrors the Java LarchLeavesTintSource: greenness from 2D simplex noise, shade from 3D simplex noise,
// both seeded exactly like Java's SimplexNoise(LegacyRandomSource(seed)). The 9 shade textures are
// 3 greenness bands x 3 shade levels, so the Java colormap is quantised to those.
const GREENNESS_SEED = 0x6EE7n;
const SHADE_SEED = 0x1A4C4n;
const GREENNESS_FREQUENCY = 0.02;
const SHADE_FREQUENCY = 0.08;
const TYPICAL_GREENNESS = 0.3;
const GREENNESS_SPREAD = 0.4;
const BANDS = 3;

const MASK_48 = (1n << 48n) - 1n;
const GRADIENT = [
  [1, 1, 0], [-1, 1, 0], [1, -1, 0], [-1, -1, 0], [1, 0, 1], [-1, 0, 1], [1, 0, -1], [-1, 0, -1],
  [0, 1, 1], [0, -1, 1], [0, 1, -1], [0, -1, -1], [1, 1, 0], [0, -1, 1], [-1, 1, 0], [0, -1, -1],
];
const F2 = 0.5 * (Math.sqrt(3) - 1);
const G2 = (3 - Math.sqrt(3)) / 6;
const F3 = 1 / 3;
const G3 = 1 / 6;

class LegacyRandom {
  constructor(seed) {
    this.seed = (seed ^ 0x5DEECE66Dn) & MASK_48;
  }

  next(bits) {
    this.seed = (this.seed * 0x5DEECE66Dn + 0xBn) & MASK_48;
    return Number(BigInt.asIntN(32, this.seed >> BigInt(48 - bits)));
  }

  nextInt(bound) {
    if ((bound & -bound) === bound) return Number((BigInt(bound) * BigInt(this.next(31))) >> 31n);
    let bits, value;
    do {
      bits = this.next(31);
      value = bits % bound;
    } while (((bits - value + (bound - 1)) | 0) < 0);
    return value;
  }

  nextDouble() {
    return (this.next(26) * 134217728 + this.next(27)) * 2 ** -53;
  }
}

class SimplexNoise {
  constructor(seed) {
    const random = new LegacyRandom(seed);
    random.nextDouble();
    random.nextDouble();
    random.nextDouble();
    this.p = Array.from({ length: 256 }, (_, i) => i);
    for (let i = 0; i < 256; i++) {
      const j = i + random.nextInt(256 - i);
      [this.p[i], this.p[j]] = [this.p[j], this.p[i]];
    }
  }

  perm(i) {
    return this.p[i & 255];
  }

  corner(gradientIndex, x, y, z, falloff) {
    const t = falloff - x * x - y * y - z * z;
    if (t < 0) return 0;
    const g = GRADIENT[gradientIndex];
    return t * t * t * t * (g[0] * x + g[1] * y + g[2] * z);
  }

  get2d(x, y) {
    const s = (x + y) * F2;
    const i = Math.floor(x + s);
    const j = Math.floor(y + s);
    const t = (i + j) * G2;
    const x0 = x - (i - t);
    const y0 = y - (j - t);
    const i1 = x0 > y0 ? 1 : 0;
    const j1 = 1 - i1;
    const gi0 = this.perm(i + this.perm(j)) % 12;
    const gi1 = this.perm(i + i1 + this.perm(j + j1)) % 12;
    const gi2 = this.perm(i + 1 + this.perm(j + 1)) % 12;
    return 70 * (
      this.corner(gi0, x0, y0, 0, 0.5)
      + this.corner(gi1, x0 - i1 + G2, y0 - j1 + G2, 0, 0.5)
      + this.corner(gi2, x0 - 1 + 2 * G2, y0 - 1 + 2 * G2, 0, 0.5));
  }

  get3d(x, y, z) {
    const s = (x + y + z) * F3;
    const i = Math.floor(x + s);
    const j = Math.floor(y + s);
    const k = Math.floor(z + s);
    const t = (i + j + k) * G3;
    const x0 = x - (i - t);
    const y0 = y - (j - t);
    const z0 = z - (k - t);
    let i1, j1, k1, i2, j2, k2;
    if (x0 >= y0) {
      if (y0 >= z0) [i1, j1, k1, i2, j2, k2] = [1, 0, 0, 1, 1, 0];
      else if (x0 >= z0) [i1, j1, k1, i2, j2, k2] = [1, 0, 0, 1, 0, 1];
      else [i1, j1, k1, i2, j2, k2] = [0, 0, 1, 1, 0, 1];
    } else if (y0 < z0) [i1, j1, k1, i2, j2, k2] = [0, 0, 1, 0, 1, 1];
    else if (x0 < z0) [i1, j1, k1, i2, j2, k2] = [0, 1, 0, 0, 1, 1];
    else [i1, j1, k1, i2, j2, k2] = [0, 1, 0, 1, 1, 0];
    const gi0 = this.perm(i + this.perm(j + this.perm(k))) % 12;
    const gi1 = this.perm(i + i1 + this.perm(j + j1 + this.perm(k + k1))) % 12;
    const gi2 = this.perm(i + i2 + this.perm(j + j2 + this.perm(k + k2))) % 12;
    const gi3 = this.perm(i + 1 + this.perm(j + 1 + this.perm(k + 1))) % 12;
    return 32 * (
      this.corner(gi0, x0, y0, z0, 0.6)
      + this.corner(gi1, x0 - i1 + G3, y0 - j1 + G3, z0 - k1 + G3, 0.6)
      + this.corner(gi2, x0 - i2 + 2 * G3, y0 - j2 + 2 * G3, z0 - k2 + 2 * G3, 0.6)
      + this.corner(gi3, x0 - 1 + 3 * G3, y0 - 1 + 3 * G3, z0 - 1 + 3 * G3, 0.6));
  }
}

const greennessNoise = new SimplexNoise(GREENNESS_SEED);
const shadeNoise = new SimplexNoise(SHADE_SEED);

function toLevel(fraction) {
  return Math.min(BANDS - 1, Math.floor(fraction * BANDS));
}

export function larchShadeIndexAt({ x, y, z }) {
  const noise = greennessNoise.get2d(x * GREENNESS_FREQUENCY, z * GREENNESS_FREQUENCY);
  const greenness = Math.min(1, Math.max(0, TYPICAL_GREENNESS + noise * GREENNESS_SPREAD));
  const shade = (shadeNoise.get3d(x * SHADE_FREQUENCY, y * SHADE_FREQUENCY, z * SHADE_FREQUENCY) + 1) / 2;
  return toLevel(greenness) * BANDS + toLevel(shade);
}
