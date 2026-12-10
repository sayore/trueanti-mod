#version 150

uniform float GameTime;
uniform vec3 CamPos;

in vec4 vColor;
in vec2 vMeta;
in vec3 vWorldRay;

out vec4 fragColor;

float hash12(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

float hash13(vec3 p3) {
    p3 = fract(p3 * 0.1031);
    p3 += dot(p3, p3.zyx + 31.32);
    return fract((p3.x + p3.y) * p3.z);
}

float noise2(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = hash12(i);
    float b = hash12(i + vec2(1.0, 0.0));
    float c = hash12(i + vec2(0.0, 1.0));
    float d = hash12(i + vec2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

float fbm2(vec2 p) {
    float v = 0.0;
    float a = 0.5;
    for (int i = 0; i < 4; i++) {
        v += a * noise2(p);
        p *= 2.03;
        a *= 0.5;
    }
    return v;
}

vec3 hue2rgb(float h) {
    vec3 p = abs(fract(vec3(h) + vec3(1.0, 2.0 / 3.0, 1.0 / 3.0)) * 6.0 - 3.0);
    return clamp(p - 1.0, 0.0, 1.0);
}

vec2 dirToEquirect(vec3 d) {
    float u = atan(d.z, d.x) / 6.2831853 + 0.5;
    float v = asin(clamp(d.y, -0.9999, 0.9999)) / 3.1415926 + 0.5;
    return vec2(u, v);
}

float starLayer(vec3 d, float scale, float thresh) {
    vec3 p = d * scale;
    vec3 id = floor(p);
    vec3 f = fract(p) - 0.5;
    float h = hash13(id);
    if (h < thresh) return 0.0;
    float dist = length(f);
    return smoothstep(0.32, 0.04, dist) * ((h - thresh) / (1.0 - thresh));
}

void main() {
    int mode = int(floor(vMeta.x + 0.5));
    vec3 dir = normalize(vWorldRay);
    vec2 skyUV = dirToEquirect(dir);
    float t = GameTime * 1200.0;
    vec3 tint = vColor.rgb;
    vec3 col = tint;

    if (mode == 0) {
        // 0: PURE_FLAT - true shadowless solid color
        col = tint;
    } else if (mode == 1) {
        // 1: CHROMATIC_GRADIENT
        float g = dir.y * 0.5 + 0.5;
        vec3 shift = hue2rgb(fract(skyUV.x + t * 0.05));
        col = mix(tint * 0.55, mix(tint, shift, 0.45), g);
    } else if (mode == 2) {
        // 2: IRIDESCENT_PEARL
        float fres = pow(1.0 - abs(dir.y), 1.4);
        vec3 pearl = hue2rgb(fract(dir.x * 0.35 + dir.z * 0.35 + t * 0.06));
        col = mix(tint, pearl, 0.42 + 0.35 * fres);
    } else if (mode == 3) {
        // 3: NEON_PULSE
        float pulse = 0.65 + 0.35 * sin(t * 2.5 + dir.y * 5.0);
        float edge = smoothstep(0.85, 0.98, abs(sin(skyUV.x * 40.0)));
        col = tint * pulse + vec3(0.25) * edge * tint;
    } else if (mode == 4) {
        // 4: VANTABLACK_VOID
        col = tint * 0.03;
    } else if (mode == 5) {
        // 5: PASTEL_DREAM
        float n = fbm2(skyUV * vec2(8.0, 4.0) + vec2(t * 0.02, 0.0));
        vec3 pastel = mix(vec3(0.95, 0.80, 0.92), vec3(0.75, 0.92, 0.98), n);
        col = mix(pastel, tint, 0.45);
    } else if (mode == 6) {
        // 6: HOLOGRAM_SCAN
        float scan = smoothstep(0.65, 0.98, sin(dir.y * 90.0 - t * 6.0));
        float grid = smoothstep(0.92, 0.99, cos(skyUV.x * 120.0));
        col = tint * (0.35 + 0.65 * scan + 0.4 * grid);
    } else if (mode == 7) {
        // 7: PRISM_REFRACTION
        float band = fract(dir.x * 1.2 + dir.y * 0.8 + dir.z * 1.1 + t * 0.08);
        col = mix(hue2rgb(band), tint, 0.3);
    } else if (mode == 8) {
        // 8: DAY_SKYBOX
        float h = clamp(dir.y, -1.0, 1.0);
        vec3 zenith = vec3(0.18, 0.48, 0.95);
        vec3 horizon = vec3(0.68, 0.86, 1.0);
        vec3 ground = vec3(0.45, 0.62, 0.78);
        vec3 sky = h >= 0.0 ? mix(horizon, zenith, pow(h, 0.55)) : mix(horizon, ground, -h);
        vec2 cUV = dir.xz / max(abs(dir.y) + 0.25, 0.25);
        float clouds = smoothstep(0.52, 0.78, fbm2(cUV * 1.4 + vec2(t * 0.03, 0.0)));
        sky = mix(sky, vec3(1.0), clouds * smoothstep(0.0, 0.25, h) * 0.85);
        col = sky * mix(vec3(1.0), tint, 0.35);
    } else if (mode == 9) {
        // 9: NIGHT_STARFIELD
        vec3 space = mix(vec3(0.01, 0.015, 0.045), vec3(0.03, 0.04, 0.11), clamp(dir.y * 0.5 + 0.5, 0.0, 1.0));
        float s1 = starLayer(dir, 55.0, 0.965);
        float s2 = starLayer(dir + vec3(0.37), 95.0, 0.975);
        float twinkle = 0.75 + 0.25 * sin(t * 3.0 + dir.x * 30.0);
        col = space + (s1 * 1.1 + s2 * 0.7) * twinkle * mix(vec3(0.9, 0.95, 1.0), tint, 0.5);
    } else if (mode == 10) {
        // 10: SUNSET_HORIZON
        float h = clamp(dir.y, -1.0, 1.0);
        vec3 top = vec3(0.16, 0.08, 0.32);
        vec3 mid = vec3(0.95, 0.35, 0.25);
        vec3 low = vec3(1.0, 0.78, 0.30);
        vec3 sky = h > 0.0 ? mix(mid, top, pow(h, 0.5)) : mix(low, mid * 0.4, -h);
        float sunDot = max(dot(dir, normalize(vec3(0.6, 0.12, 0.8))), 0.0);
        sky += vec3(1.0, 0.85, 0.45) * pow(sunDot, 48.0);
        col = sky * mix(vec3(1.0), tint, 0.35);
    } else if (mode == 11) {
        // 11: AURORA_BOREALIS
        vec3 base = vec3(0.015, 0.025, 0.06) + starLayer(dir, 60.0, 0.97) * 0.8;
        float wave = sin(dir.x * 6.0 + t * 0.4 + fbm2(dir.xz * 4.0) * 3.0);
        float curtain = smoothstep(0.0, 0.65, dir.y) * smoothstep(0.95, 0.15, dir.y);
        float band = pow(max(0.0, 1.0 - abs(wave) * 1.8), 2.5) * curtain;
        vec3 aur = mix(vec3(0.1, 0.95, 0.55), vec3(0.55, 0.2, 0.95), fract(dir.z * 0.5 + t * 0.05));
        col = base + aur * band * 1.3 * mix(vec3(1.0), tint, 0.45);
    } else if (mode == 12) {
        // 12: STORM_LIGHTNING
        float n = fbm2(skyUV * vec2(10.0, 5.0) + vec2(t * 0.12, 0.0));
        float flash = pow(max(0.0, sin(t * 7.3) * sin(t * 13.7)), 14.0);
        vec3 storm = mix(vec3(0.05, 0.07, 0.12), vec3(0.22, 0.28, 0.38), n);
        col = (storm + vec3(0.7, 0.85, 1.0) * flash * (0.4 + 0.6 * n)) * mix(vec3(1.0), tint, 0.4);
    } else if (mode == 13) {
        // 13: END_VOID_PORTAL
        float n1 = fbm2(skyUV * 12.0 + vec2(t * 0.05, -t * 0.03));
        float n2 = fbm2(skyUV * 24.0 - vec2(t * 0.08, t * 0.04));
        vec3 endCol = mix(vec3(0.02, 0.01, 0.04), vec3(0.18, 0.55, 0.65), smoothstep(0.55, 0.85, n1));
        endCol += vec3(0.65, 0.2, 0.85) * smoothstep(0.65, 0.92, n2) * 0.7;
        col = endCol * mix(vec3(1.0), tint, 0.45);
    } else if (mode == 14) {
        // 14: OVERCAST_MIST
        float m = fbm2(dir.xz * 2.5 + vec2(t * 0.02, t * 0.01));
        col = mix(vec3(0.58, 0.63, 0.68), vec3(0.84, 0.87, 0.90), m) * mix(vec3(1.0), tint, 0.4);
    } else if (mode == 15) {
        // 15: BLOOD_MOON_ECLIPSE
        vec3 sky = vec3(0.06, 0.01, 0.02) + starLayer(dir, 55.0, 0.975) * vec3(1.0, 0.4, 0.4);
        float mDot = dot(dir, normalize(vec3(0.3, 0.45, 0.84)));
        float moon = smoothstep(0.985, 0.989, mDot);
        float corona = pow(max(0.0, mDot), 64.0);
        col = sky + vec3(0.95, 0.12, 0.10) * (corona * 0.9 + moon * 0.6) * mix(vec3(1.0), tint, 0.35);
    } else if (mode == 16) {
        // 16: DEEP_NEBULA
        float n1 = fbm2(dir.xy * 3.5 + vec2(t * 0.02, 0.0));
        float n2 = fbm2(dir.yz * 4.5 - vec2(0.0, t * 0.025));
        vec3 neb = mix(vec3(0.04, 0.01, 0.08), vec3(0.75, 0.18, 0.85), n1) + vec3(0.15, 0.65, 0.95) * n2 * 0.6;
        col = neb * mix(vec3(1.0), tint, 0.45) + starLayer(dir, 70.0, 0.97) * 0.85;
    } else if (mode == 17) {
        // 17: BLACK_HOLE
        vec3 center = normalize(vec3(0.0, 0.15, 1.0));
        float d = acos(clamp(dot(dir, center), -1.0, 1.0));
        float hole = smoothstep(0.18, 0.21, d);
        float ring = exp(-pow((d - 0.26) * 18.0, 2.0));
        float swirl = fbm2(vec2(atan(dir.y - center.y, dir.x - center.x) * 3.0 + t * 0.6, d * 12.0));
        vec3 acc = mix(vec3(1.0, 0.45, 0.08), vec3(1.0, 0.92, 0.65), swirl) * ring * 1.5;
        col = (vec3(0.01, 0.01, 0.02) + starLayer(dir, 65.0, 0.97) * 0.7) * hole + acc * mix(vec3(1.0), tint, 0.4);
    } else if (mode == 18) {
        // 18: WARP_HYPERSPACE
        vec2 p = vec2(atan(dir.y, dir.x), length(dir.xy));
        float streak = smoothstep(0.85, 0.99, hash12(vec2(floor(p.x * 32.0), floor(p.y * 8.0 - t * 6.0))));
        col = vec3(0.02, 0.04, 0.12) + streak * tint * 1.25;
    } else if (mode == 19) {
        // 19: CYBER_GRID_INFINITY
        float y = dir.y;
        if (y < -0.02) {
            vec2 gp = dir.xz / (-y);
            gp.y += t * 1.5;
            vec2 g = abs(fract(gp * 0.8 - 0.5) - 0.5) / fwidth(gp * 0.8);
            float line = 1.0 - min(min(g.x, g.y), 1.0);
            float fade = exp(y * 2.5);
            col = mix(vec3(0.03, 0.01, 0.08), tint * 1.2, line * (1.0 - fade * 0.4));
        } else {
            col = mix(vec3(0.18, 0.02, 0.25), vec3(0.02, 0.01, 0.05), clamp(y * 2.5, 0.0, 1.0));
        }
    } else if (mode == 20) {
        // 20: MATRIX_RAIN
        float colId = floor(skyUV.x * 96.0);
        float speed = 0.6 + hash12(vec2(colId, 1.0)) * 1.2;
        float y = fract(skyUV.y * 8.0 + t * speed + hash12(vec2(colId, 2.0)));
        float drop = smoothstep(0.0, 0.15, y) * smoothstep(0.85, 0.1, y);
        float glyph = step(0.45, hash12(vec2(colId, floor(skyUV.y * 48.0 + t * speed * 6.0))));
        col = vec3(0.0, 0.04, 0.01) + tint * drop * glyph * 1.3;
    } else if (mode == 21) {
        // 21: QUANTUM_FOAM
        float n = fbm2(dir.xy * 8.0 + vec2(t * 0.4, -t * 0.3));
        float bubbles = smoothstep(0.55, 0.72, n) - smoothstep(0.72, 0.85, n);
        col = tint * (0.25 + 1.1 * bubbles);
    } else if (mode == 22) {
        // 22: SOLAR_PLASMA
        float n = fbm2(skyUV * 10.0 + vec2(t * 0.2, -t * 0.15));
        vec3 hot = mix(vec3(0.7, 0.12, 0.02), vec3(1.0, 0.92, 0.35), smoothstep(0.25, 0.82, n));
        col = hot * mix(vec3(1.0), tint, 0.35);
    } else if (mode == 23) {
        // 23: WORMSPACE_TUNNEL
        float ang = atan(dir.y, dir.x) / 3.1415926;
        float rad = length(dir.xy) + 0.08;
        float rings = sin(1.0 / rad * 4.0 - t * 4.0 + ang * 3.0);
        col = mix(vec3(0.04, 0.02, 0.1), tint, smoothstep(-0.2, 0.8, rings));
    } else if (mode == 24) {
        // 24: INFINITE_HALLWAY
        vec2 uv = dir.xy / max(abs(dir.z), 0.15);
        float d = max(abs(uv.x), abs(uv.y));
        float bands = smoothstep(0.0, 0.08, abs(fract(log2(d + 0.05) * 1.5 - t * 0.4) - 0.5));
        col = tint * (0.35 + 0.65 * bands) * clamp(1.2 - d * 0.15, 0.2, 1.0);
    } else if (mode == 25) {
        // 25: CHECKER_INFINITY
        vec2 gp = dir.xz / max(abs(dir.y), 0.06);
        float c = mod(floor(gp.x * 1.5) + floor(gp.y * 1.5), 2.0);
        float fade = smoothstep(0.0, 0.25, abs(dir.y));
        col = mix(tint * 0.15, tint, c) * fade + tint * 0.25 * (1.0 - fade);
    } else if (mode == 26) {
        // 26: MIRROR_WATER
        vec2 wp = dir.xz / max(abs(dir.y) + 0.2, 0.2);
        float rip = sin(wp.x * 4.0 + t * 1.8) * cos(wp.y * 4.0 - t * 1.4);
        col = mix(vec3(0.04, 0.25, 0.45), tint, 0.55 + 0.35 * rip);
    } else if (mode == 27) {
        // 27: LAVA_MAGMA_CORE
        float n = fbm2(skyUV * 12.0 + vec2(t * 0.08, 0.0));
        float crack = smoothstep(0.45, 0.58, n);
        col = mix(vec3(0.10, 0.03, 0.02), vec3(1.0, 0.42, 0.05) * mix(vec3(1.0), tint, 0.4), crack);
    } else if (mode == 28) {
        // 28: SAKURA_PETALS
        vec3 bg = mix(vec3(0.98, 0.85, 0.92), tint, 0.45);
        float pet = starLayer(dir + vec3(t * 0.03, -t * 0.05, 0.0), 32.0, 0.94);
        col = mix(bg, vec3(1.0, 0.65, 0.82), pet);
    } else if (mode == 29) {
        // 29: FIREFLY_FOREST
        vec3 bg = vec3(0.02, 0.05, 0.03);
        float ff = starLayer(dir + vec3(sin(t * 0.4) * 0.1, cos(t * 0.3) * 0.1, 0.0), 28.0, 0.95);
        col = bg + tint * ff * 1.3;
    } else if (mode == 30) {
        // 30: SNOWFALL_BLIZZARD
        vec3 bg = mix(vec3(0.45, 0.52, 0.62), tint, 0.35);
        float snow = starLayer(dir + vec3(t * 0.05, -t * 0.12, 0.0), 42.0, 0.93);
        col = bg + vec3(0.95, 0.98, 1.0) * snow;
    } else {
        // 31: KALEIDOSCOPE_MANDALA
        float r = length(dir.xy);
        float a = atan(dir.y, dir.x);
        a = abs(mod(a, 0.785398) - 0.392699);
        float pat = sin(r * 18.0 - t * 2.0) * cos(a * 12.0 + t);
        col = mix(tint * 0.25, hue2rgb(fract(pat * 0.5 + t * 0.08)) * mix(vec3(1.0), tint, 0.5), smoothstep(-0.3, 0.6, pat));
    }

    fragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}
