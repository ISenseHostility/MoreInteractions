#!/usr/bin/env node
/*
 * Renders every branding image from the HTML sources in ./src.
 *
 *   node render.js            render everything
 *   node render.js header     render only outputs whose path contains "header"
 *
 * Needs Playwright with Chromium: npm install && npx playwright install chromium
 */
const path = require('path');
const fs = require('fs');
const { chromium } = require('playwright');

const ROOT = __dirname;
const REPO = path.resolve(ROOT, '..');

// Section headers: file name, title, icon.
const headers = [
  ['about', 'About', 'sheep'],
  ['features', 'Features', 'sword'],
  ['installation', 'Installation', 'chest'],
  ['configuration', 'Configuration', 'gear'],
  ['datapacks', 'Tags & datapacks', 'nametag'],
  ['compatibility', 'Compatibility', 'puzzle'],
  ['faq', 'FAQ', 'question'],
  ['building', 'Building from source', 'pickaxe'],
  ['changelog', 'Changelog', 'book'],
  ['support', 'Support', 'bubble'],
];

// One tile per interaction.
const features = ['sword-shearing', 'feather-plucking', 'food-poisoning', 'squids', 'touch-fire', 'touch-cactus', 'broken-tool-drops', 'crack-bricks'];

const badges = [
  ['curseforge', 'platform', { platform: 'curseforge' }],
  ['modrinth', 'platform', { platform: 'modrinth' }],
  ['github', 'platform', { platform: 'github' }],
  ['fabric', 'loader', { loader: 'fabric' }],
  ['forge', 'loader', { loader: 'forge' }],
  ['neoforge', 'loader', { loader: 'neoforge' }],
  ['requires-balm', 'requires', { name: 'Balm' }],
  ['requires-fabric-api', 'requires', { name: 'Fabric API' }],
];

// The in-game icon goes into both Minecraft versions.
const modIcons = ['1.20.1', '1.21.1'].map((v) => ({
  page: 'icon.html', query: { scale: 8 }, out: `../${v}/common/src/main/resources/more_interactions.png`,
}));

const jobs = [
  { page: 'icon.html', query: { scale: 16 }, out: 'icon.png' },
  ...modIcons,
  { page: 'logo.html', out: 'logo.png' },
  { page: 'banner.html', out: 'banner.png' },
  { page: 'footer.html', out: 'footer.png' },
  ...headers.map(([file, title, icon]) => ({ page: 'header.html', query: { title, icon }, out: `headers/${file}.png` })),
  ...features.map((name) => ({ page: 'feature.html', query: { name }, out: `features/${name}.png` })),
  ...badges.map(([file, kind, q]) => ({ page: 'badge.html', query: { kind, ...q }, out: `badges/${file}.png` })),
];

(async () => {
  const filter = process.argv[2];
  const todo = jobs.filter((j) => !filter || j.out.includes(filter));
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 2000, height: 1200 }, deviceScaleFactor: 1 });
  page.on('pageerror', (e) => console.error('page error:', e.message));
  page.on('console', (m) => m.type() === 'error' && console.error('console:', m.text()));
  for (const job of todo) {
    const url = new URL('file://' + path.join(ROOT, 'src', job.page));
    for (const [k, v] of Object.entries(job.query || {})) url.searchParams.set(k, v);
    await page.goto(url.href);
    await page.waitForSelector('body[data-ready="1"]', { timeout: 15000 });
    const out = path.resolve(ROOT, job.out);
    fs.mkdirSync(path.dirname(out), { recursive: true });
    await page.locator('#art').screenshot({ path: out, omitBackground: true });
    console.log('rendered', path.relative(REPO, out));
  }
  await browser.close();
})().catch((e) => {
  console.error(e);
  process.exit(1);
});
