"""Build the interactive 3D mob viewer: one self-contained HTML page, published with GitHub Pages.

A GitHub wiki can't run JavaScript, so anything with buttons or sliders lives here and the mob pages link to it.
Models come from mob_models, textures are embedded, and piranha stats are read from PiranhaTuning.java.
"""
import base64
import json
import re
from pathlib import Path

import mob_models as m

OUT = m.WIKI / "build/viewer"
URL = "https://finleyaubin.github.io/ExtraBiomes/"


def options(mob):
    """Selectors for one mob. Each selector picks the texture of one layer."""
    if mob == "puckoo":
        def group(key, label, choices, translucent):
            return {"key": key, "label": label,
                    "options": [{"label": name, "texture": path, "translucent": translucent} for name, path in choices]}
        return [
            group("base", "Base", [(n, f"puckoo/puckoo_base_{i}.png") for i, n in enumerate(["White", "Brown", "Pink", "Yellow"])], False),
            group("markings", "Markings", [(n, f"puckoo/koi{i}.png") for i, n in enumerate(["None", "Full orange", "Red", "Semi orange"])], True),
        ]
    variants = [v for v in m.MOBS[mob][1] if v[0] not in m.RENDER_ONLY.get(mob, ())]
    return [{"key": "variant", "label": "Colour" if mob in ("hoppleshroom", "jellyfish") else "Texture",
             "options": [{"label": label, "texture": layers[0][0], "translucent": layers[0][1]} for label, layers in variants]}]


def piranha_size():
    src = (m.COMMON / "java/net/winepicfin/extrabiomes/entity/custom/PiranhaTuning.java").read_text()
    c = {k: float(v) for k, v in re.findall(r"(?:double|float) (\w+) = ([\d.]+)F?;", src)}
    lo, mid, hi = c["SIZE_MIN_SCALE"], c["SIZE_NORMAL_SCALE"], c["SIZE_MAX_SCALE"]
    return {"min": lo, "max": hi, "default": mid, "smallMax": (lo + mid) / 2, "largeMin": (mid + hi) / 2,
            "health": [c["HEALTH_AT_MIN_SCALE"], c["HEALTH_AT_MAX_SCALE"]],
            "damage": [c["ATTACK_DAMAGE_AT_MIN_SCALE"], c["ATTACK_DAMAGE_AT_MAX_SCALE"]]}


def quads_of(mob, variant):
    faces, tw, th = m.load_model(mob, variant)
    quads = []
    for corners, normal, (u1, v1, u2, v2), flat in faces:
        uv = [(u2, v1), (u1, v1), (u1, v2), (u2, v2)]
        quads.append([[round(x, 4) for c, (u, v) in zip(corners, uv) for x in (*c, u / tw, v / th)],
                      [round(x, 4) for x in normal], int(flat)])
    return quads


def mob_data(mob, name):
    quads = quads_of(mob, m.MOBS[mob][1][0][0])
    groups = options(mob)
    for g in groups:
        for o in g["options"]:
            if mob in m.VARIANT_MODELS:
                o["quads"] = quads_of(mob, o["label"])
            o["texture"] = "data:image/png;base64," + base64.b64encode((m.TEXTURES / o["texture"]).read_bytes()).decode()
    out = {"name": name, "quads": quads, "groups": groups}
    if mob == "piranha":
        out["size"] = piranha_size()
    return out


def build(names):
    """names: {mob id: display name}. Writes build/viewer/index.html."""
    data = {mob: mob_data(mob, names[mob]) for mob in sorted(m.MOBS, key=lambda k: names[k])}
    OUT.mkdir(parents=True, exist_ok=True)
    (OUT / "index.html").write_text(TEMPLATE.replace("/*DATA*/null", json.dumps(data, separators=(",", ":"))))
    (OUT / ".nojekyll").write_text("")


def button(mob):
    label = {"puckoo": "Pick the base and markings", "piranha": "Pick the texture and size",
             "hoppleshroom": "Pick the colour", "jellyfish": "Pick the colour"}.get(mob, "Spin it yourself")
    return [f'<p><a href="{URL}?mob={mob}"><kbd>&nbsp;{label} in the 3D viewer →&nbsp;</kbd></a></p>', ""]


TEMPLATE = r"""<!DOCTYPE html>
<html lang="en">
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>ExtraBiomes mob viewer</title>
<style>
  :root { --bg: #f3f5f8; --panel: #fff; --text: #1f2328; --muted: #656d76; --line: #d0d7de; --accent: #2f7d32; }
  @media (prefers-color-scheme: dark) {
    :root { --bg: #0d1117; --panel: #161b22; --text: #e6edf3; --muted: #8d96a0; --line: #30363d; --accent: #3fa344; }
  }
  * { box-sizing: border-box; }
  body { margin: 0; background: var(--bg); color: var(--text); font: 15px/1.5 system-ui, sans-serif; }
  main { max-width: 720px; margin: auto; padding: 20px 16px 40px; }
  h1 { font-size: 20px; margin: 0 0 14px; }
  .row { display: flex; flex-wrap: wrap; gap: 6px; }
  button { font: inherit; color: inherit; background: var(--panel); border: 1px solid var(--line); border-radius: 6px; padding: 6px 12px; cursor: pointer; }
  button:hover { border-color: var(--accent); }
  button[aria-pressed=true] { background: var(--accent); border-color: var(--accent); color: #fff; }
  canvas { display: block; width: 100%; aspect-ratio: 4 / 3; margin: 14px 0; background: var(--panel); border: 1px solid var(--line); border-radius: 10px; touch-action: none; cursor: grab; }
  canvas:active { cursor: grabbing; }
  fieldset { border: 0; padding: 0; margin: 0 0 16px; }
  legend, label.title { display: block; padding: 0; margin-bottom: 6px; font-size: 12px; font-weight: 600; letter-spacing: .06em; text-transform: uppercase; color: var(--muted); }
  input[type=range] { width: 100%; accent-color: var(--accent); }
  .stats { display: grid; grid-template-columns: repeat(3, 1fr); gap: 8px; margin-top: 10px; }
  .stats div { background: var(--panel); border: 1px solid var(--line); border-radius: 8px; padding: 8px 10px; }
  .stats small { display: block; color: var(--muted); }
  .stats b { font-variant-numeric: tabular-nums; }
  .note, footer { color: var(--muted); font-size: 13px; margin-top: 10px; }
  a { color: inherit; }
</style>
<main>
  <h1>ExtraBiomes mobs</h1>
  <nav class="row" id="mobs"></nav>
  <canvas id="view" aria-label="3D model. Drag to rotate."></canvas>
  <div id="controls"></div>
  <div class="row"><button id="spin" aria-pressed="true">Auto rotate</button></div>
  <footer>Drag to rotate. <a id="wiki" href="#">Read about this mob on the wiki</a></footer>
</main>
<script>
const DATA = /*DATA*/null;
const query = new URLSearchParams(location.search);
let mob = DATA[query.get("mob")] ? query.get("mob") : "puckoo";
let chosen, size, yaw = Math.PI / 4, pitch = 25 * Math.PI / 180, spinning = !query.has("still");
const canvas = document.getElementById("view");
const gl = canvas.getContext("webgl", {premultipliedAlpha: false});
if (!gl) canvas.replaceWith(Object.assign(document.createElement("p"), {textContent: "Your browser can't show 3D models (WebGL is unavailable)."}));

function shader(type, src) {
  const s = gl.createShader(type);
  gl.shaderSource(s, src); gl.compileShader(s);
  if (!gl.getShaderParameter(s, gl.COMPILE_STATUS)) throw new Error(gl.getShaderInfoLog(s));
  return s;
}
let prog, buf, loc = {};
if (gl) {
  prog = gl.createProgram();
  gl.attachShader(prog, shader(gl.VERTEX_SHADER, `
    attribute vec3 pos, normal; attribute vec2 uv; attribute float flatFace;
    uniform vec2 angle; uniform vec3 fit; uniform float aspect, size;
    varying vec2 vUv; varying float vShade, vHide;
    vec3 view(vec3 p) {
      float sy = sin(angle.x), cy = cos(angle.x), sp = sin(angle.y), cp = cos(angle.y);
      float x = p.x * cy + p.z * sy, z = -p.x * sy + p.z * cy;
      return vec3(x, p.y * cp - z * sp, p.y * sp + z * cp);
    }
    void main() {
      vec3 v = view(pos * size), n = view(normal);
      vHide = flatFace > .5 && n.z <= .000001 ? 1. : 0.;
      if (n.z < 0.) n = -n;
      vShade = min(1., .58 + .5 * max(0., dot(n, vec3(-.35, .75, .56))));
      vUv = uv;
      gl_Position = vec4(v.x * fit.x / aspect, (v.y - fit.y) * fit.x, -v.z * fit.z, 1);
    }`));
  gl.attachShader(prog, shader(gl.FRAGMENT_SHADER, `
    precision mediump float;
    uniform sampler2D tex; uniform float translucent;
    varying vec2 vUv; varying float vShade, vHide;
    void main() {
      vec4 c = texture2D(tex, vUv);
      if (vHide > .5 || c.a < .1) discard;
      gl_FragColor = vec4(c.rgb * vShade, translucent > .5 ? c.a : 1.);
    }`));
  gl.linkProgram(prog); gl.useProgram(prog);
  for (const a of ["pos", "normal", "uv", "flatFace"]) loc[a] = gl.getAttribLocation(prog, a);
  for (const u of ["angle", "fit", "aspect", "size", "translucent"]) loc[u] = gl.getUniformLocation(prog, u);
  buf = gl.createBuffer();
  gl.bindBuffer(gl.ARRAY_BUFFER, buf);
  [["pos", 3, 0], ["uv", 2, 12], ["normal", 3, 20], ["flatFace", 1, 32]].forEach(([a, n, off]) => {
    gl.enableVertexAttribArray(loc[a]); gl.vertexAttribPointer(loc[a], n, gl.FLOAT, false, 36, off);
  });
  gl.enable(gl.DEPTH_TEST); gl.depthFunc(gl.LEQUAL);
  gl.blendFuncSeparate(gl.SRC_ALPHA, gl.ONE_MINUS_SRC_ALPHA, gl.ONE, gl.ONE_MINUS_SRC_ALPHA);
}

const textures = new Map();
function texture(url) {
  if (!textures.has(url)) {
    const t = {handle: gl.createTexture(), ready: false}, img = new Image();
    img.onload = () => {
      gl.bindTexture(gl.TEXTURE_2D, t.handle);
      gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, gl.RGBA, gl.UNSIGNED_BYTE, img);
      for (const [k, v] of [["MIN_FILTER", gl.NEAREST], ["MAG_FILTER", gl.NEAREST], ["WRAP_S", gl.CLAMP_TO_EDGE], ["WRAP_T", gl.CLAMP_TO_EDGE]])
        gl.texParameteri(gl.TEXTURE_2D, gl["TEXTURE_" + k], v);
      t.ready = true;
    };
    img.src = url;
    textures.set(url, t);
  }
  return textures.get(url);
}

function draw() {
  const d = DATA[mob], dpr = devicePixelRatio || 1;
  const w = Math.round(canvas.clientWidth * dpr), h = Math.round(canvas.clientHeight * dpr);
  if (canvas.width !== w || canvas.height !== h) { canvas.width = w; canvas.height = h; }
  gl.viewport(0, 0, w, h);
  gl.clearColor(0, 0, 0, 0); gl.depthMask(true); gl.clear(gl.COLOR_BUFFER_BIT | gl.DEPTH_BUFFER_BIT);
  let lo = Infinity, hi = -Infinity, radius = 0;
  const shape = d.groups[0].options[chosen[0]].quads || d.quads;
  for (const [c] of shape) for (let i = 0; i < 20; i += 5) {
    lo = Math.min(lo, c[i + 1]); hi = Math.max(hi, c[i + 1]); radius = Math.max(radius, Math.hypot(c[i], c[i + 2]));
  }
  // Framed for the largest size, so the size slider visibly grows and shrinks the mob.
  const most = d.size ? d.size.max : 1, scale = d.size ? size : 1;
  const extent = most * Math.max(2 * radius / (w / h), (hi - lo) + radius);
  gl.uniform2f(loc.angle, yaw, pitch);
  gl.uniform3f(loc.fit, 1.75 / extent, scale * (lo + hi) / 2 * Math.cos(pitch), .5 / (most * (radius + Math.abs(hi) + 1)));
  gl.uniform1f(loc.aspect, w / h);
  gl.uniform1f(loc.size, scale);
  const sy = Math.sin(yaw), cy = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
  const depth = c => { let z = 0; for (let i = 0; i < 20; i += 5) z += c[i + 1] * sp + (-c[i] * sy + c[i + 2] * cy) * cp; return z; };
  d.groups.forEach((g, gi) => {
    const o = g.options[chosen[gi]], t = texture(o.texture);
    if (!t.ready) return;
    let quads = o.quads || d.quads;
    if (o.translucent) {
      quads = [...quads].sort((a, b) => depth(a[0]) - depth(b[0]));
      gl.enable(gl.BLEND); gl.depthMask(false);
    } else { gl.disable(gl.BLEND); gl.depthMask(true); }
    const verts = [];
    for (const [c, n, flat] of quads) for (const k of [0, 1, 2, 0, 2, 3]) verts.push(...c.slice(k * 5, k * 5 + 5), ...n, flat);
    gl.bufferData(gl.ARRAY_BUFFER, new Float32Array(verts), gl.DYNAMIC_DRAW);
    gl.bindTexture(gl.TEXTURE_2D, t.handle);
    gl.uniform1f(loc.translucent, o.translucent ? 1 : 0);
    gl.drawArrays(gl.TRIANGLES, 0, quads.length * 6);
  });
}

function el(tag, props, ...kids) {
  const e = Object.assign(document.createElement(tag), props);
  e.append(...kids); return e;
}
function buttons(labels, current, pick) {
  const row = el("div", {className: "row"});
  labels.forEach((label, i) => {
    const b = el("button", {type: "button", textContent: label, onclick() {
      [...row.children].forEach((x, j) => x.setAttribute("aria-pressed", j === i));
      pick(i);
    }});
    b.setAttribute("aria-pressed", i === current);
    row.append(b);
  });
  return row;
}
function remember() {
  const q = new URLSearchParams({mob}), d = DATA[mob];
  d.groups.forEach((g, i) => { if (g.options.length > 1) q.set(g.key, chosen[i]); });
  if (d.size) q.set("size", size.toFixed(2));
  try { history.replaceState(null, "", "?" + q); } catch (e) {}
}
function show(id, fromUrl) {
  mob = id;
  const d = DATA[mob], controls = document.getElementById("controls");
  chosen = d.groups.map(g => {
    const n = fromUrl ? parseInt(query.get(g.key)) : 0;
    return n >= 0 && n < g.options.length ? n : 0;
  });
  controls.replaceChildren();
  d.groups.forEach((g, gi) => {
    if (g.options.length < 2) return;
    controls.append(el("fieldset", {}, el("legend", {textContent: g.label}),
      buttons(g.options.map(o => o.label), chosen[gi], i => { chosen[gi] = i; remember(); })));
  });
  if (d.size) {
    const s = d.size, asked = fromUrl ? parseFloat(query.get("size")) : NaN;
    size = isFinite(asked) ? Math.min(s.max, Math.max(s.min, asked)) : s.default;
    const input = el("input", {type: "range", id: "size", min: s.min, max: s.max, step: .01, value: size});
    const out = {}, stats = el("div", {className: "stats"});
    for (const k of ["Size", "Health", "Attack damage"]) stats.append(el("div", {}, el("small", {textContent: k}), out[k] = el("b", {})));
    const update = () => {
      size = +input.value;
      const f = (size - s.min) / (s.max - s.min), at = r => r[0] + f * (r[1] - r[0]);
      const band = size < s.smallMax ? "small" : size < s.largeMin ? "normal" : "large";
      out.Size.textContent = size.toFixed(2) + "× (" + band + ")";
      out.Health.textContent = at(s.health).toFixed(1) + " (" + (at(s.health) / 2).toFixed(1) + " ♥)";
      out["Attack damage"].textContent = at(s.damage).toFixed(1);
    };
    input.oninput = () => { update(); remember(); };
    update();
    controls.append(el("fieldset", {}, el("label", {className: "title", htmlFor: "size", textContent: "Size"}), input, stats,
      el("p", {className: "note", textContent: "Attack damage is lower if the Weaker Piranhas config option is on."})));
  }
  document.getElementById("wiki").href = "https://github.com/finleyaubin/ExtraBiomes/wiki/" + d.name.replaceAll(" ", "-");
  [...document.getElementById("mobs").children].forEach(b => b.setAttribute("aria-pressed", b.dataset.id === id));
  if (!fromUrl) remember();
}
for (const [id, d] of Object.entries(DATA)) {
  const b = el("button", {type: "button", textContent: d.name, onclick: () => show(id, false)});
  b.dataset.id = id;
  document.getElementById("mobs").append(b);
}
show(mob, true);

const spin = document.getElementById("spin");
const setSpin = on => { spinning = on; spin.setAttribute("aria-pressed", on); };
spin.onclick = () => setSpin(!spinning);
setSpin(spinning && !matchMedia("(prefers-reduced-motion: reduce)").matches);
let drag = null;
canvas.onpointerdown = e => { drag = [e.clientX, e.clientY]; canvas.setPointerCapture(e.pointerId); setSpin(false); };
canvas.onpointerup = canvas.onpointercancel = () => drag = null;
canvas.onpointermove = e => {
  if (!drag) return;
  yaw += (e.clientX - drag[0]) * .01;
  pitch = Math.min(1.5, Math.max(-1.5, pitch + (e.clientY - drag[1]) * .01));
  drag = [e.clientX, e.clientY];
};
let last = performance.now();
if (gl) requestAnimationFrame(function tick(now) {
  if (spinning) yaw += (now - last) * .0006;
  last = now; draw(); requestAnimationFrame(tick);
});
</script>
</html>
"""
