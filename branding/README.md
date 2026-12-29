# Branding

Every image used by the README and the CurseForge description,
plus the in-game mod icon. They're drawn in code: each image is a small HTML page
that paints pixel art on a canvas, and `render.js` screenshots them to GIF and
PNG with headless Chromium.

| Output | Source | Size |
| --- | --- | --- |
| `icon.gif` | `src/icon.html` | 512 × 512 |
| `../1.20.1/common/src/main/resources/more_interactions.png`, `../1.21.1/...` | `src/icon.html` | 256 × 256 (in-game icon) |
| `logo.gif` | `src/logo.html` | wordmark |
| `banner.gif` | `src/banner.html` | 1600 × 512 |
| `footer.gif` | `src/footer.html` | 1600 × 208 |
| `headers/*.gif` | `src/header.html?title=…&icon=…` | 1600 × 160 |
| `features/*.gif` | `src/feature.html?name=…` | 128 × 128 |
| `badges/*.png` | `src/badge.html?kind=…` | 80 px tall |

Every GIF has a PNG of the same name next to it: its first frame, for places that
don't show GIFs. Don't delete those, because older versions of the CurseForge page
load them.

## Rendering

```bash
cd branding
npm install
npx playwright install chromium
node render.js
```

`node render.js headers` only renders outputs whose path contains `headers`
(any part of the output path works as a filter), and `node render.js .gif` only
what moves.

To change something, open the page in a browser to preview it (for example
`src/header.html?title=Features&icon=sword`), edit, then render again.

- Colours, sprites and drawing helpers live in `src/lib/pixel.js`.
- Fonts and text styles live in `src/lib/base.css`.
- Section headers, feature tiles and badges are listed at the top of `render.js`.

## Movement

A page that moves hands its drawing to `show` in `src/lib/pixel.js`, which draws one
frame at a time. `clock` holds the current frame, and everything that moves reads it,
mostly through `sway`, `loop`, `hop` and `along` (a way from place to place). A frame
takes 80 ms.

- The first frame has to be the picture without any movement, because it's also the
  PNG. Things that come and go are out of sight then, behind something or outside the
  picture.
- Use a multiple of 24 frames, so that everything is back in its place at the end of
  the loop.
- To add movement to a page, list it with `moving` in `render.js`.

## Fonts

[Jersey 10](https://fonts.google.com/specimen/Jersey+10),
[Silkscreen](https://fonts.google.com/specimen/Silkscreen) and
[Pixelify Sans](https://fonts.google.com/specimen/Pixelify+Sans),
all under the SIL Open Font License (`src/fonts/OFL.txt`).
