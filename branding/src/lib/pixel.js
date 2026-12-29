/*
 * More Interactions: a tiny pixel-art engine shared by every branding page.
 *
 * Art is drawn on small canvases (1 canvas pixel = 1 art pixel) and scaled up
 * with nearest-neighbour sampling, so every output image stays crisp.
 * Everything is deterministic: random scenery uses a seeded generator.
 *
 * The look: a farmyard in the golden hour. Warm peach sky, meadow greens,
 * oak wood and wool, outlined in a deep brown "ink".
 */
(function (global) {
  'use strict';

  // ---------------------------------------------------------------- palette
  const C = {
    ink: '#24160f',          // outlines

    // Golden-hour sky, top to horizon.
    sky0: '#f28a64',
    sky1: '#f9a26c',
    sky2: '#fdb877',
    sky3: '#ffcd88',
    sky4: '#ffe09f',
    sky5: '#fff0c2',

    sun: '#fff3c4',
    sunCore: '#fffbe8',
    sunRim: '#ffd772',

    cloud: '#fff6e4',
    cloudShade: '#ffd9b0',
    cloudDeep: '#f4b48c',

    // Meadow.
    grassLight: '#a8e05a',
    grass: '#7cc843',
    grassMid: '#5aa634',
    grassDark: '#3d8128',
    grassDeep: '#2a5c20',
    hillFar: '#d6c27a',
    hillMid: '#b5c66a',
    hillNear: '#8cb655',

    dirt: '#9a6a40',
    dirtDark: '#76502e',
    dirtDeep: '#55381f',

    // Oak.
    oakLight: '#dca468',
    oak: '#bf8549',
    oakDark: '#936233',
    oakDeep: '#663f1f',

    // Wool and skin.
    wool: '#fbf8f1',
    woolLight: '#ffffff',
    woolShade: '#e2dccd',
    woolDeep: '#c2b9a5',
    skin: '#f2c3a2',
    skinLight: '#fad8c0',
    skinDark: '#d79a7b',

    // Iron, gold, stone.
    iron: '#dfe5ec',
    ironLight: '#ffffff',
    ironDark: '#9ba6b3',
    ironDeep: '#6c7682',
    gold: '#ffd453',
    goldLight: '#fff1a6',
    goldDark: '#d89b26',
    stone: '#a3a3a3',
    stoneLight: '#c6c6c6',
    stoneDark: '#7b7b7b',
    stoneDeep: '#565656',

    // Accents.
    red: '#e0453c',
    redLight: '#ff7060',
    redDark: '#a42a2c',
    orange: '#f59a2b',
    orangeDark: '#c56b17',
    meat: '#e2675f',
    meatLight: '#f4948a',
    meatDark: '#b2403f',
    fat: '#fbe3d6',
    sick: '#8fd14f',
    sickDark: '#5d9b2d',

    water: '#4fb3e0',
    waterLight: '#8fd8f5',
    waterDark: '#2f86c0',
    waterDeep: '#22629a',
    squid: '#3d5c96',
    squidLight: '#5579b8',
    squidDark: '#2a4170',

    cactus: '#58a33f',
    cactusLight: '#7cc458',
    cactusDark: '#3a7a2a',
    spine: '#f3e6a6',

    flame: '#ff9636',
    flameHot: '#ffd451',
    flameCore: '#fff4c2',
    flameDeep: '#e8572a',

    cream: '#fff1d6',
    creamDim: '#f2d2a6',
    tan: '#c99a6a',
  };

  // ----------------------------------------------------------------- random
  function rng(seed) {
    let a = seed >>> 0;
    return function () {
      a = (a + 0x6d2b79f5) >>> 0;
      let t = a;
      t = Math.imul(t ^ (t >>> 15), t | 1);
      t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
      return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
  }

  // ---------------------------------------------------------------- canvas
  function canvas(w, h) {
    const c = document.createElement('canvas');
    c.width = w;
    c.height = h;
    c.getContext('2d').imageSmoothingEnabled = false;
    return c;
  }

  function px(ctx, x, y, color) {
    if (!color) return;
    ctx.fillStyle = color;
    ctx.fillRect(x, y, 1, 1);
  }

  /** Nearest-neighbour upscale of an art canvas into a new canvas. */
  function scaled(src, s) {
    const c = canvas(src.width * s, src.height * s);
    const ctx = c.getContext('2d');
    ctx.imageSmoothingEnabled = false;
    ctx.drawImage(src, 0, 0, c.width, c.height);
    return c;
  }

  // ------------------------------------------------------------- dithering
  const BAYER4 = [
    [0, 8, 2, 10],
    [12, 4, 14, 6],
    [3, 11, 1, 9],
    [15, 7, 13, 5],
  ];

  /** Picks between two colours using an ordered dither (t in 0..1). */
  function dither(x, y, t, a, b) {
    return (BAYER4[y & 3][x & 3] + 0.5) / 16 < t ? b : a;
  }

  /** Vertical gradient through `stops` (array of colours) with ordered dithering. */
  function vGradient(ctx, x0, y0, w, h, stops) {
    const n = stops.length - 1;
    for (let y = 0; y < h; y++) {
      const f = (y / Math.max(1, h - 1)) * n;
      const i = Math.min(n - 1, Math.floor(f));
      const t = f - i;
      for (let x = 0; x < w; x++) {
        px(ctx, x0 + x, y0 + y, dither(x0 + x, y0 + y, t, stops[i], stops[i + 1]));
      }
    }
  }

  /** Soft circular glow made of dithered rings, drawn only where `mask` allows. */
  function glow(ctx, cx, cy, radius, colors, mask) {
    const n = colors.length;
    for (let y = Math.floor(cy - radius); y <= cy + radius; y++) {
      for (let x = Math.floor(cx - radius); x <= cx + radius; x++) {
        if (mask && !mask(x, y)) continue;
        const d = Math.hypot(x + 0.5 - cx, y + 0.5 - cy) / radius;
        if (d >= 1) continue;
        const f = (1 - d) * n;
        const i = Math.floor(f);
        const t = f - i;
        if (i === 0) {
          if ((BAYER4[y & 3][x & 3] + 0.5) / 16 < t) px(ctx, x, y, colors[0]);
        } else {
          px(ctx, x, y, dither(x, y, t, colors[i - 1], colors[Math.min(i, n - 1)]));
        }
      }
    }
  }

  // ---------------------------------------------------------------- sprites
  /** A sprite from an ASCII map. `.` and space are transparent; other characters are looked up in `pal`. */
  function sprite(rows, pal) {
    const w = rows[0].length;
    rows.forEach((r, i) => {
      if (r.length !== w) throw new Error(`sprite row ${i} is ${r.length} wide, expected ${w}`);
      [...r].forEach((ch) => {
        if (ch !== '.' && ch !== ' ' && !(ch in pal)) throw new Error(`no colour for '${ch}'`);
      });
    });
    const data = rows.map((r) => [...r].map((ch) => (ch === '.' || ch === ' ' ? null : pal[ch])));
    return { w, h: rows.length, data };
  }

  /**
   * A shaded sprite from an inside-test: pixels touching the outside on the top
   * or left get the light shade, on the bottom or right the dark shade, and a
   * one-pixel outline is added around the shape (so the sprite grows by 2).
   */
  function bevel(w, h, inside, col) {
    const ins = (x, y) => x >= 0 && y >= 0 && x < w && y < h && inside(x, y);
    const data = [];
    for (let y = -1; y <= h; y++) {
      const row = [];
      for (let x = -1; x <= w; x++) {
        let c = null;
        if (ins(x, y)) {
          if (!ins(x, y - 1) || !ins(x - 1, y)) c = col.light || col.fill;
          else if (!ins(x, y + 1) || !ins(x + 1, y)) c = col.dark || col.fill;
          else c = col.fill;
          if (col.paint) c = col.paint(x, y, c) || c;
        } else if (col.outline && (ins(x - 1, y) || ins(x + 1, y) || ins(x, y - 1) || ins(x, y + 1))) {
          c = col.outline;
        }
        row.push(c);
      }
      data.push(row);
    }
    return { w: w + 2, h: h + 2, data };
  }

  /** Shaded sprite from a mask drawn with `#` (inside) and `.` (outside). */
  function mask(rows, col) {
    return bevel(rows[0].length, rows.length, (x, y) => rows[y][x] === '#', col);
  }

  /**
   * A sprite from a colour function: `colorAt(x, y)` returns a colour or null.
   * An outline is added around every coloured pixel (the sprite grows by 2).
   */
  function cells(w, h, colorAt, outline = C.ink) {
    const get = (x, y) => (x >= 0 && y >= 0 && x < w && y < h ? colorAt(x, y) : null);
    const data = [];
    for (let y = -1; y <= h; y++) {
      const row = [];
      for (let x = -1; x <= w; x++) {
        let c = get(x, y);
        if (!c && outline && (get(x - 1, y) || get(x + 1, y) || get(x, y - 1) || get(x, y + 1))) c = outline;
        row.push(c || null);
      }
      data.push(row);
    }
    return { w: w + 2, h: h + 2, data };
  }

  /** Several sprites in one: later layers are drawn over earlier ones. */
  function compose(w, h, layers) {
    const data = Array.from({ length: h }, () => Array(w).fill(null));
    layers.forEach(([spr, ox, oy, opts = {}]) => {
      spr.data.forEach((row, j) => row.forEach((c, i) => {
        const x = ox + (opts.flip ? spr.w - 1 - i : i), y = oy + j;
        if (!c || x < 0 || y < 0 || x >= w || y >= h) return;
        if (opts.under && data[y][x] && data[y][x] !== C.ink) return;
        data[y][x] = c;
      }));
    });
    return { w, h, data };
  }

  /**
   * Draws a sprite with its top left corner at (x, y). Its top can lean `lean` pixels to the right while its foot stays,
   * its left end can `tilt` some pixels up and its right end down, and only what `allow(x, y)` says is drawn.
   */
  function draw(ctx, spr, x, y, { flip = false, lean = 0, tilt = 0, allow } = {}) {
    const part = (far) => Math.sign(far) * Math.round(Math.abs(far));
    for (let j = 0; j < spr.h; j++) {
      for (let i = 0; i < spr.w; i++) {
        const c = spr.data[j][flip ? spr.w - 1 - i : i];
        const X = x + i + part(lean * (1 - j / (spr.h - 1))), Y = y + j + part(tilt * (2 * i / (spr.w - 1) - 1));
        if (c && (!allow || allow(X, Y))) px(ctx, X, Y, c);
      }
    }
  }

  // -------------------------------------------------------- sprite library
  const S = {};

  /**
   * A sheep facing right. `shorn` is how much of the fleece (from the back) is already sheared off, 0..1.
   * It can nod its head by one pixel and blink.
   */
  S.sheep = (shorn = 0, { nod = 0, blink = false } = {}) => {
    const cut = Math.round(14 * shorn);
    const bare = (x) => x < cut;
    const fleece = mask([
      '.##.###.##.##.',
      '##############',
      '##############',
      '##############',
      '##############',
      '##############',
      '##############',
      '.############.',
    ].map((r, y) => [...r].map((ch, x) => (bare(x) && (y === 0 || (y === 1 && x % 2 === 0)) ? '.' : ch)).join('')), {
      fill: C.wool, light: C.woolLight, dark: C.woolShade, outline: C.ink,
      paint: (x, y, c) => {
        if (bare(x)) {
          if (c === C.woolLight) return C.skinLight;
          if (c === C.woolShade) return C.skinDark;
          return C.skin;
        }
        return (x * 3 + y * 5) % 7 === 0 && c === C.wool ? C.woolShade : null;
      },
    });
    // Wool covers the top and back of the head; the face shows in front.
    const head = sprite([
      '.oooooo.',
      'owwwwwwo',
      'owwwwvfo',
      'owwfEKfo',
      'owvffffo',
      'owwffNNo',
      '.owffffo',
      '..ooooo.',
    ], { o: C.ink, w: C.wool, v: C.woolShade, f: '#f3dcc0', E: blink ? '#d8b08e' : '#ffffff', K: blink ? '#d8b08e' : C.ink, N: '#d8b08e' });
    const leg = mask(['##', '##', '##'], {
      fill: C.skin, light: C.skinLight, dark: C.skinDark, outline: C.ink,
      paint: (x, y) => (y === 2 ? '#6b5444' : null),
    });
    return compose(22, 15, [
      [leg, 2, 10], [leg, 5, 10], [leg, 9, 10], [leg, 12, 10],
      [fleece, 0, 1],
      [head, 14, nod],
    ]);
  };

  /** A tuft of wool, flying off. A `small` one is nearly gone. */
  S.tuft = (small = false) => mask(small ? ['##', '##'] : ['.##.', '####', '.##.'], { fill: C.wool, light: C.woolLight, dark: C.woolShade, outline: C.ink });

  /** A chicken facing right. `peck` is how far its head is down: 0, 1 or 2. It can also lift its wing and blink. */
  S.chicken = ({ peck = 0, flap = false, blink = false } = {}) => {
    const body = mask([
      '##.......',
      flap ? '######...' : '###......',
      '#########',
      '#########',
      '.########',
      '..######.',
    ], {
      fill: C.wool, light: C.woolLight, dark: C.woolShade, outline: C.ink,
      paint: (x, y) => (y >= 2 - flap && y <= 3 - flap && x >= 3 && x <= 5 ? (y === 2 - flap ? C.woolShade : C.woolDeep) : null),
    });
    const head = sprite([
      '..RR...',
      '.oRRo..',
      'owwwwo.',
      'owwwKo.',
      'owwwwYo',
      'owwwwro',
      'owwwwo.',
      '.oooo..',
    ], { o: C.ink, w: C.wool, K: blink ? C.woolShade : C.ink, Y: C.orange, r: C.red, R: C.red });
    const leg = sprite(['o', 'o', 'oo'].map((r) => r.padEnd(2, '.')), { o: C.orangeDark });
    return compose(15, 14, [
      [leg, 4, 11], [leg, 7, 11],
      [body, 0, 4],
      [head, ...[[6, 0], [7, 2], [8, 5]][peck]],
    ]);
  };

  /** A feather, drifting. It lies `flat` when it turns around in the air. */
  S.feather = (flat = false) => sprite(flat ? ['..oooo.', 'sswwwwo', '..oooo.'] : [
    '....ow',
    '...owo',
    '..owwo',
    '.owwo.',
    'owwo..',
    'oso...',
    's.....',
  ], { o: C.ink, w: C.wool, s: C.woolDeep });

  /** An iron sword, blade up and to the right. */
  S.sword = () => cells(14, 14, (x, y) => {
    const s = x + y, d = x - y;
    // Blade: three pixels wide, lit on the upper edge, with a pointed tip.
    if (y <= 8 && x >= 5 && s >= 12 && s <= 14 && !(x === 13 && y === 0)) {
      if (s === 12) return C.ironLight;
      return s === 13 ? C.iron : C.ironDark;
    }
    // Guard, across the blade.
    if ((d === -5 || d === -4) && y >= 6 && y <= 11 && s >= 12 && s <= 16) return d === -5 ? C.gold : C.goldDark;
    // Grip and pommel.
    if (s === 13 && y >= 10 && y <= 12) return y % 2 ? C.oakDark : C.oak;
    if (x === 0 && y === 13) return C.gold;
    return null;
  });

  /**
   * An iron pickaxe, head at the top right. `part` draws only 'head', 'grip' (upper handle) or 'stub' (lower handle).
   * It can be `turned` around the end of its handle (in radians, clockwise), with `room` more pixels on every side for that.
   */
  S.pickaxe = (part = 'all', turned = 0, room = 0) => {
    const cols = [C.ironLight, C.iron, C.ironDark], cos = Math.cos(turned), sin = Math.sin(turned);
    return cells(12 + 2 * room, 12 + 2 * room, (X, Y) => {
      const dx = X - room, dy = Y - room - 11, x = dx * cos + dy * sin, y = 11 + dy * cos - dx * sin;
      const r = Math.hypot(x, y - 11);
      const inHead = r >= 9.6 && r <= 11.4 && y <= 9 && x >= 2;
      if (inHead) return part === 'all' || part === 'head' ? (r > 10.8 ? cols[0] : (r > 10.2 ? cols[1] : cols[2])) : null;
      if (Math.abs(x + y - 11) < 0.75 && x > -0.5 && x < 8.5) {
        const inPart = part === 'all' || (part === 'grip' && x >= 6) || (part === 'stub' && x <= 3);
        return inPart ? (Math.round(x) % 2 ? C.oak : C.oakDark) : null;
      }
      return null;
    });
  };

  /** A little white-and-gold burst, for things that snap or pop. */
  S.snap = () => sprite([
    '..g..',
    'g.w.g',
    '.www.',
    'g.w.g',
    '..g..',
  ], { w: '#ffffff', g: C.gold });

  /** Shears, open or `closed`. */
  S.shears = (closed = false) => sprite(closed ? [
    '......oo...',
    '.....oWWo..',
    '....oWWDo..',
    '....oWDo...',
    '....oWDo...',
    '....oDo....',
    '...oRoRo...',
    '..oRoooRo..',
    '..oRo.oRo..',
    '..oRo.oRo..',
    '...oo.oo...',
  ] : [
    '........oo.',
    '.......oWo.',
    '...oo.oWDo.',
    '..oWWoWDo..',
    '...oDWDo...',
    '....oDo....',
    '...oRoRo...',
    '..oRoooRo..',
    '.oRo...oRo.',
    '.oRo...oRo.',
    '..ooo.ooo..',
  ], { o: C.ink, W: C.ironLight, D: C.ironDark, R: C.red });

  /** Iron ingot. */
  S.ingot = () => mask([
    '...######.',
    '.########.',
    '##########',
    '########..',
  ], { fill: C.iron, light: C.ironLight, dark: C.ironDark, outline: C.ink });

  /** A raw porkchop with a fatty rim. */
  S.meat = () => {
    const inside = (x, y) => {
      const dx = (x + 0.5 - 6) / 6, dy = (y + 0.5 - 4.5) / 4.5;
      return dx * dx + dy * dy <= 1 && !(x >= 9 && y <= 1);
    };
    return bevel(12, 9, inside, {
      fill: C.meat, light: C.fat, dark: C.meatDark, outline: C.ink,
      paint: (x, y, c) => {
        if (c !== C.meat) return null;
        if ((x === 4 && y === 3) || (x === 7 && y === 5) || (x === 5 && y === 6)) return C.meatLight;
        return null;
      },
    });
  };

  /** Green "stink" bubbles that rise off spoiled food. */
  S.stink = () => sprite([
    '.o....',
    'oGo...',
    '.o..o.',
    '...oGo',
    '.o..o.',
    'oGo...',
    '.o....',
  ], { o: C.sickDark, G: C.sick });

  /** A squid seen from the side, tentacles trailing down. They can be pulled `tight`, and it can blink. */
  S.squid = ({ tight = false, blink = false } = {}) => {
    const body = mask([
      '########',
      '########',
      '########',
      '########',
      '########',
      '########',
    ], {
      fill: C.squid, light: C.squidLight, dark: C.squidDark, outline: C.ink,
      paint: (x, y) => {
        if (y === 3 && (x === 1 || x === 6)) return blink ? C.squidDark : '#ffffff';
        if (y === 3 && (x === 2 || x === 5)) return blink ? C.squidDark : C.ink;
        if (y === 5 && x >= 3 && x <= 4) return C.squidDark;
        return null;
      },
    });
    const legs = sprite(tight ? [
      '.s.s..s.s.',
      '.s..ss..s.',
      '..s.ss.s..',
      '..s.ss.s..',
      '..s....s..',
    ] : [
      '.s.s..s.s.',
      '.s.s..s.s.',
      's..s..s..s',
      's...ss...s',
      '.s......s.',
    ], { s: C.squidDark });
    return compose(10, 13, [[legs, 0, 8], [body, 0, 0]]);
  };

  /** An oak boat, side view. */
  S.boat = () => mask([
    '#................#',
    '##################',
    '##################',
    '.################.',
    '..##############..',
  ], {
    fill: C.oak, light: C.oakLight, dark: C.oakDark, outline: C.ink,
    paint: (x, y) => (y === 2 ? C.oakDark : (x === 0 || x === 17) && y === 0 ? C.oakDeep : null),
  });

  /** A cactus with two arms. */
  S.cactus = (h = 13) => {
    const rows = [];
    for (let y = 0; y < h; y++) {
      let r = '..####..'.split('');
      if (y >= 3 && y <= 5) r[0] = '#';
      if (y === 5) r[1] = '#';
      if (y >= 6 && y <= 7) { r[7] = '#'; }
      if (y === 8) { r[6] = '#'; r[7] = '#'; }
      rows.push(r.join(''));
    }
    return mask(rows, {
      fill: C.cactus, light: C.cactusLight, dark: C.cactusDark, outline: C.ink,
      paint: (x, y, c) => (c === C.cactus && (x * 2 + y * 3) % 5 === 0 ? C.spine : null),
    });
  };

  /** A little fire. Its flames lick from side to side. */
  S.fire = () => {
    const spr = flames();
    spr.data = spr.data.map((row, y) => {
      const by = y > 6 ? 0 : Math.round(0.9 * sway(3) * Math.cos(y) + 0.5 * sway(2));
      return row.map((_, x) => row[x - by] || null);
    });
    return spr;
  };
  const flames = () => sprite([
    '....a.....',
    '...ab..a..',
    '..abba.ba.',
    '..bccbabb.',
    '.abcdcbcba',
    '.bcddccdcb',
    'abcdddddcb',
    'bcddddddcb',
    'bccddddcca',
    '.bcccccbb.',
  ], { a: C.flameDeep, b: C.flame, c: C.flameHot, d: C.flameCore });

  /** A Minecraft-style heart. `half` draws the right half empty. */
  S.heart = (half = false) => sprite([
    '.oo.oo.',
    'oRLoRRo',
    'oRRRRRo',
    'oRRRRDo',
    '.oRRDo.',
    '..oDo..',
    '...o...',
  ].map((r) => (half ? [...r].map((ch, x) => (x >= 4 && 'RLD'.includes(ch) ? 'E' : ch)).join('') : r)),
  { o: C.ink, R: C.red, L: C.redLight, D: C.redDark, E: '#5a2a2a' });

  /** A stone-bricks block. `cracked` is how much of the crack is there: false, true, or something in between (0..1). */
  S.bricks = (cracked = false, size = 12) => {
    const n = size;
    const crack = new Set(['5,2', '6,3', '6,4', '5,5', '7,5', '8,6', '4,6', '3,7', '8,8', '9,9', '6,9', '5,10'].slice(0, Math.round(12 * cracked)));
    return cells(n, n, (x, y) => {
      const row = Math.floor(y / 3);
      const off = row % 2 ? 3 : 0;
      if (y % 3 === 2) return C.stoneDeep;
      if ((x + off) % 6 === 5) return C.stoneDeep;
      if (crack.has(`${x},${y}`)) return C.ink;
      if (y % 3 === 0) return C.stoneLight;
      return (x + off) % 6 === 4 ? C.stoneDark : C.stone;
    });
  };

  /** Sun with a pale core. */
  S.sun = (d = 14) => {
    const r = d / 2;
    return bevel(d, d, (x, y) => Math.hypot(x + 0.5 - r, y + 0.5 - r) <= r, {
      fill: C.sun, light: C.sunCore, dark: C.sunRim, outline: null,
    });
  };

  /** A puffy cloud, `w` wide. */
  S.cloud = (w = 18, seed = 1) => {
    const rand = rng(seed);
    const bumps = [];
    for (let x = 2; x < w - 2; x += 3 + Math.floor(rand() * 3)) bumps.push([x, 2 + rand() * 2.5]);
    const h = 6;
    const inside = (x, y) => {
      if (y >= 3 && x >= 1 && x < w - 1) return true;
      return bumps.some(([bx, br]) => Math.hypot(x + 0.5 - bx - 1, y + 0.5 - 4) <= br);
    };
    return bevel(w, h, inside, { fill: C.cloud, light: '#ffffff', dark: C.cloudShade, outline: null });
  };

  /** A small flower. */
  S.flower = (petal = C.red, centre = C.gold) => sprite([
    '.p.',
    'pcp',
    '.p.',
    '.g.',
    'gg.',
  ], { p: petal, c: centre, g: C.grassDark });

  /** An oak fence: posts with two rails, `w` wide. */
  S.fence = (w = 24) => {
    return cells(w, 9, (x, y) => {
      const post = x % 8 === 0 || x % 8 === 1;
      if (post) return x % 8 === 0 ? C.oakLight : C.oakDark;
      if (y === 2 || y === 3 || y === 6) return y === 6 ? C.oakDark : (y === 2 ? C.oakLight : C.oak);
      return null;
    });
  };

  /** A gear, `turned` by some radians. */
  S.gear = (d = 13, turned = 0) => {
    const c = d / 2;
    const inside = (x, y) => {
      const dx = x + 0.5 - c, dy = y + 0.5 - c;
      const r = Math.hypot(dx, dy);
      const a = Math.atan2(dy, dx) + Math.PI / 8 - turned;
      const tooth = ((a / (Math.PI / 4)) % 1 + 1) % 1 < 0.5;
      if (r < d * 0.16) return false;
      return r <= d * 0.36 || (r <= d * 0.5 && tooth);
    };
    return bevel(d, d, inside, { fill: C.iron, light: C.ironLight, dark: C.ironDark, outline: C.ink });
  };

  S.question = () => mask([
    '.#####.',
    '###.###',
    '##...##',
    '....###',
    '...###.',
    '..###..',
    '..##...',
    '.......',
    '..##...',
    '..##...',
  ], { fill: C.gold, light: C.goldLight, dark: C.goldDark, outline: C.ink });

  /** A chest with a download arrow above it. */
  S.chest = () => mask([
    '############',
    '############',
    '############',
    '############',
    '############',
    '############',
    '############',
    '############',
  ], {
    fill: C.oak, light: C.oakLight, dark: C.oakDark, outline: C.ink,
    paint: (x, y) => {
      if (y === 3) return C.oakDeep;
      if ((x === 5 || x === 6) && (y === 3 || y === 4)) return C.ironLight;
      if ((x === 5 || x === 6) && y === 5) return C.ironDark;
      return null;
    },
  });

  S.arrow = () => mask([
    '..###..',
    '..###..',
    '..###..',
    '#######',
    '.#####.',
    '..###..',
    '...#...',
  ], { fill: C.grass, light: C.grassLight, dark: C.grassDark, outline: C.ink });

  /** A name tag: what datapack tags are all about. `written` is how many of its four letters are there. */
  S.nametag = (written = 4) => {
    const inside = (x, y) => !((x === 0 && (y === 0 || y === 6)) || (x === 1 && (y === 0 || y === 6))) && !(x === 0 && y === 1) && !(x === 0 && y === 5);
    return bevel(14, 7, inside, {
      fill: C.cream, light: '#ffffff', dark: C.creamDim, outline: C.ink,
      paint: (x, y) => {
        if (x === 2 && y === 3) return C.ink;
        if (y === 3 && x >= 5 && x < 5 + 2 * written && x % 2 === 1) return C.tan;
        return null;
      },
    });
  };

  S.puzzle = () => mask([
    '....####........',
    '...######.......',
    '...######.......',
    '....####........',
    '############....',
    '############....',
    '############....',
    '############.##.',
    '..##############',
    '..##############',
    '..##############',
    '..##############',
    '############.##.',
    '############....',
    '############....',
    '############....',
  ], { fill: C.grass, light: C.grassLight, dark: C.grassDark, outline: C.ink });

  /** A speech bubble. `typed` is how many of its three dots are there. */
  S.bubble = (typed = 3) => {
    const inside = (x, y) => {
      const X = x + 0.5, Y = y + 0.5;
      const inRect = (X >= 1 && X <= 14 && Y >= 0 && Y <= 9) && !(
        (X < 2 && Y < 1) || (X > 13 && Y < 1) || (X < 2 && Y > 8) || (X > 13 && Y > 8));
      const tail = Y > 9 && Y <= 12 && X >= 3 && X <= 3 + (12 - Y) * 1.4 + 0.5;
      return inRect || tail;
    };
    const dots = [[4, 4], [5, 4], [4, 5], [5, 5], [7, 4], [8, 4], [7, 5], [8, 5], [10, 4], [11, 4], [10, 5], [11, 5]].slice(0, typed * 4);
    return bevel(15, 12, inside, {
      fill: C.cream, light: '#ffffff', dark: C.creamDim, outline: C.ink,
      paint: (x, y) => (dots.some(([a, b]) => a === x && b === y) ? C.oakDark : null),
    });
  };

  /** A book with a quill-ish bookmark, for the changelog. `written` is how long the writing on its label is, up to 5. */
  S.book = (written = 0) => mask([
    '###########',
    '###########',
    '###########',
    '###########',
    '###########',
    '###########',
    '###########',
    '###########',
    '###########',
  ], {
    fill: C.red, light: C.redLight, dark: C.redDark, outline: C.ink,
    paint: (x, y) => {
      if (x === 1) return C.redDark;
      if (y >= 2 && y <= 3 && x >= 4 && x <= 8) return y === 3 && x < 4 + written ? C.oakDark : C.cream;
      if (x === 9 && y >= 6) return C.gold;
      return null;
    },
  });

  /** A blue butterfly. Its wings go up and down as it flies. */
  S.butterfly = () => sprite(clock.at % 4 < 2 ? ['a.k.a', 'aakaa', '.aka.', '.a.a.'] : ['.....', '.aka.', '.aka.', '..k..'], { a: C.waterDark, k: C.ink });

  /** A little bird facing right, sitting (0) or flying with its wing up (1) or down (2). */
  S.bird = (wing = 0) => sprite([
    wing === 1 ? '.oo.....' : '........',
    wing === 1 ? '.oboooo.' : '....ooo.',
    wing === 1 ? '.obobbKo' : '...obbKo',
    'oo.obbbY',
    'obbDbrro',
    wing === 2 ? '.oDDbro.' : '.obbbro.',
    wing === 2 ? '.oboooo.' : '..ooooo.',
    wing === 2 ? '.oo.....' : '........',
  ], { o: C.ink, b: C.oak, D: C.oakDark, K: C.ink, Y: C.orange, r: C.fat });

  // ------------------------------------------------------------- scenery

  /** A rounded-rectangle frame: clears the corners and draws a 1px outline. */
  function frame(ctx, w, h, r, outline) {
    const inside = (x, y) => {
      if (x < 0 || y < 0 || x >= w || y >= h) return false;
      const cx = x < r ? r : x >= w - r ? w - r : x + 0.5;
      const cy = y < r ? r : y >= h - r ? h - r : y + 0.5;
      return Math.hypot(x + 0.5 - cx, y + 0.5 - cy) <= r;
    };
    for (let y = 0; y < h; y++) {
      for (let x = 0; x < w; x++) {
        if (!inside(x, y)) ctx.clearRect(x, y, 1, 1);
        else if (!inside(x - 1, y) || !inside(x + 1, y) || !inside(x, y - 1) || !inside(x, y + 1)) px(ctx, x, y, outline);
      }
    }
    return inside;
  }

  /** Blocky terrain heights: steps of 1-2 pixels, flat where `flats` ([from, to, height]) say so. */
  function heights(w, seed, base, spread, flats = []) {
    const rand = rng(seed), h = [];
    let cur = base, run = 0;
    for (let x = 0; x < w; x++) {
      const flat = flats.find(([a, b]) => x >= a && x <= b);
      if (flat) { cur = flat[2]; run = 0; }
      else if (run-- <= 0) {
        cur = Math.max(base - spread, Math.min(base + spread, cur + Math.round((rand() - 0.5) * 3)));
        run = 3 + Math.floor(rand() * 6);
      }
      h.push(cur);
    }
    return h;
  }

  /** Grass-topped ground under `top[x]`: a grass lip, then dirt. */
  function ground(ctx, x0, x1, top, bottom, allow) {
    for (let x = x0; x < x1; x++) {
      for (let y = top[x]; y < bottom; y++) {
        if (allow && !allow(x, y)) continue;
        const d = y - top[x];
        let col;
        if (d === 0) col = C.grassLight;
        else if (d === 1) col = C.grass;
        else if (d === 2) col = (x % 3 === 0) ? C.grassMid : C.grass;
        else if (d === 3) col = (x % 2 === 0) ? C.grassMid : C.dirt;
        else col = ((x * 7 + y * 3) % 11 === 0) ? C.dirtDark : (d > 6 && (x + y) % 9 === 0 ? C.dirtDeep : C.dirt);
        px(ctx, x, y, col);
      }
    }
  }

  /** Whether a breeze is just blowing at `x`. It goes over the page from left to right once per loop. */
  function breeze(x) {
    const past = loop() * 270 - 30 - x;
    return past > 0 && past < 22 ? 1 : 0;
  }

  /** Grass blades poking up from the top of the ground. The breeze bends them. */
  function blades(ctx, x0, x1, top, seed, skip) {
    const rand = rng(seed);
    for (let x = x0; x < x1; x++) {
      if (skip && skip(x)) continue;
      const k = rand();
      const bent = top[x + 1] >= top[x] ? breeze(x) : 0;
      if (k > 0.8) px(ctx, x + bent, top[x] - 1, k > 0.93 ? C.grassMid : C.grass);
    }
  }

  // ------------------------------------------------------------- movement
  /** Where the loop is: frame `at` of `frames`. `show` sets it and everything that moves reads it. A PNG is frame 0. */
  const clock = { at: 0, frames: 24 };

  /** A sine wave from -1 to 1 that fits `times` whole periods into 24 frames. It is 0 on the first frame. */
  function sway(times = 1) {
    return Math.sin(2 * Math.PI * clock.at * times / 24);
  }

  /** How far (0..1) something is on its way that starts over `times` times per loop. It is `phase` on the first frame. */
  function loop(times = 1, phase = 0) {
    return ((clock.at * times / clock.frames + phase) % 1 + 1) % 1;
  }

  /** Whether the loop is between two of its frames. */
  function during(from, to) {
    return clock.at >= from && clock.at < to;
  }

  /** How high something is that hops `h` pixels up between two frames of the loop. */
  function hop(from, to, h = 2) {
    const t = (clock.at - from) / (to - from);
    return t > 0 && t < 1 ? Math.round(h * 4 * t * (1 - t)) : 0;
  }

  /** Where something is on its way past `stops` ([t, x, y, ...], by rising t). Also gives the last stop it passed. */
  function along(stops, t) {
    const i = Math.max(0, stops.findLastIndex(([from]) => from <= t));
    const last = stops[i], next = stops[i + 1] || last, part = next === last ? 0 : Math.max(0, (t - last[0]) / (next[0] - last[0]));
    return [Math.round(last[1] + (next[1] - last[1]) * part), Math.round(last[2] + (next[2] - last[2]) * part), last];
  }

  /** A feather on its way along `stops` ([t, x, y, pose]): it falls to the right (0) or to the left (2), or turns around (1). */
  function drifting(ctx, stops, t, allow) {
    const [x, y, [, , , pose = 0]] = along(stops, t);
    if (pose === 1) draw(ctx, S.feather(true), x, y + 2, { allow });
    else draw(ctx, S.feather(), x, y, { flip: pose === 2, allow });
  }

  /** A shine that sweeps over a sprite from the top left while `t` goes from 0 to 1. */
  function glint(spr, t = loop(), color = '#ffffff') {
    const at = Math.round(t * (spr.w + spr.h + 3)) - 3;
    return { w: spr.w, h: spr.h, data: spr.data.map((row, y) => row.map((c, x) => (
      c && c !== C.ink && t > 0 && t < 1 && x + y >= at && x + y < at + 3 ? color : c))) };
  }

  /** Paints the art `scale` times as big into `into`, and lets the renderer ask for every other frame of the loop. */
  function show(w, h, scale, paint, frames = 1, into = document.getElementById('art')) {
    const big = canvas(w * scale, h * scale), out = big.getContext('2d');
    out.imageSmoothingEnabled = false;
    into.prepend(big);
    global.FRAMES = frames;
    global.renderFrame = (at) => {
      clock.at = at;
      clock.frames = frames;
      const art = canvas(w, h);
      paint(art.getContext('2d', { willReadFrequently: true }));
      out.clearRect(0, 0, big.width, big.height);
      out.drawImage(art, 0, 0, big.width, big.height);
    };
    global.renderFrame(0);
    ready();
  }

  // ---------------------------------------------------------------- icon

  /** The 32×32 mod icon: a half-shorn sheep, a sword and a flurry of wool. */
  function icon(c) {
    const W = 32, H = 32, away = Math.cos(2 * Math.PI * clock.at / clock.frames);

    vGradient(c, 0, 0, W, 26, [C.sky1, C.sky2, C.sky3, C.sky4, C.sky5]);
    c.fillStyle = C.sky5; c.fillRect(0, 26, W, H - 26);
    const inside = frame(c, W, H, 3, C.ink);
    glow(c, 7.5, 7.5, 9 + sway(), [C.sky4, C.sky5], (x, y) => inside(x, y) && x > 0 && y > 0);
    draw(c, S.sun(8), 4, 4);
    draw(c, S.cloud(10, 4), 19 - Math.round(1 - away), 5);

    const top = Array(W).fill(25);
    for (let x = 0; x < W; x++) if (x < 7 || x > 26) top[x] = 24;
    ground(c, 1, W - 1, top, H - 1, inside);

    // Snip, snip: the blade goes back and forth, and wool flies off the sheep's back, over it once it is clear.
    const cut = -Math.round(1 - Math.cos(2 * Math.PI * clock.at / 6));
    const low = loop(1, 0.5), high = loop(1, 0.6);
    const tufts = [
      [low, 18 + 14 * low, 12 + 2 * low + 8 * low * low],
      [high, 19 + 11.67 * high, 9 - 10 * high],
    ];
    const fly = (clear) => tufts.filter(([t]) => (t > 0.3) === clear).forEach(([, x, y]) => draw(c, S.tuft(), Math.round(x), Math.round(y)));
    fly(false);
    draw(c, S.sword(), 16 + cut, 6 - cut);
    draw(c, S.sheep(0.4, { nod: during(6, 15) ? 1 : 0, blink: during(18, 21) }), 2, 11, { flip: true });
    fly(true);

    frame(c, W, H, 3, C.ink);
  }

  /** Marks the page as finished once fonts are loaded (the renderer waits on this). */
  function ready() {
    document.fonts.ready.then(() => requestAnimationFrame(() => { document.body.dataset.ready = '1'; }));
  }

  function param(name, fallback) {
    const v = new URLSearchParams(location.search).get(name);
    return v === null ? fallback : v;
  }

  global.PX = {
    C, rng, canvas, px, scaled, dither, vGradient, glow, sprite, bevel, mask, cells, compose, draw, S,
    frame, heights, ground, breeze, blades, clock, sway, loop, during, hop, along, drifting, glint, show, icon, ready, param,
  };
})(window);
