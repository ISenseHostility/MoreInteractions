# Branding

Every image used by the README and the CurseForge description,
plus the in-game mod icon. They're drawn in code: each image is a small HTML page
that paints pixel art on a canvas, and `render.js` screenshots them to PNG with
headless Chromium.

| Output | Source | Size |
| --- | --- | --- |
| `icon.png` | `src/icon.html` | 512 × 512 |
| `icon.gif` | `src/icon.html`, frame by frame | 512 × 512, animated |
| `../1.20.1/common/src/main/resources/more_interactions.png`, `../1.21.1/...` | `src/icon.html` | 256 × 256 (in-game icon) |
| `logo.png` | `src/logo.html` | wordmark |
| `banner.png` | `src/banner.html` | 1600 × 512 |
| `footer.png` | `src/footer.html` | 1600 × 208 |
| `headers/*.png` | `src/header.html?title=…&icon=…` | 1600 × 160 |
| `features/*.png` | `src/feature.html?name=…` | 128 × 128 |
| `badges/*.png` | `src/badge.html?kind=…` | 80 px tall |

## Rendering

```bash
cd branding
npm install
npx playwright install chromium
node render.js
```

`node render.js headers` only renders outputs whose path contains `headers`
(any part of the output path works as a filter).

To change something, open the page in a browser to preview it (for example
`src/header.html?title=Features&icon=sword`), edit, then render again.

- Colours, sprites and drawing helpers live in `src/lib/pixel.js`.
- Fonts and text styles live in `src/lib/base.css`.
- Section headers, feature tiles and badges are listed at the top of `render.js`.

## Fonts

[Jersey 10](https://fonts.google.com/specimen/Jersey+10),
[Silkscreen](https://fonts.google.com/specimen/Silkscreen) and
[Pixelify Sans](https://fonts.google.com/specimen/Pixelify+Sans),
all under the SIL Open Font License (`src/fonts/OFL.txt`).
