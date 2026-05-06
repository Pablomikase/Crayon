#!/usr/bin/env node
// Renderiza screenshots de Play Store: HTML/CSS + Puppeteer → PNG 1080x1920
import puppeteer from 'puppeteer';
import { readFile, writeFile, mkdir, access } from 'node:fs/promises';
import { join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';
import { parseArgs } from 'node:util';

const ROOT = dirname(fileURLToPath(import.meta.url));

const { values } = parseArgs({
  options: {
    theme: { type: 'string', default: 'default' },
    locale: { type: 'string', default: 'es-419' },
    only: { type: 'string' },
    debug: { type: 'boolean', default: false },
  },
});

const LANG_BY_LOCALE = { 'es-419': 'es', 'en-US': 'en' };

async function loadJson(path) {
  return JSON.parse(await readFile(path, 'utf8'));
}

async function loadTheme(name, seen = new Set()) {
  if (seen.has(name)) throw new Error(`Theme cycle detected: ${name}`);
  seen.add(name);
  const theme = await loadJson(join(ROOT, 'config/themes', `${name}.json`));
  if (!theme.extends) return theme;
  const parent = await loadTheme(theme.extends, seen);
  return {
    ...parent,
    ...theme,
    tokens: { ...parent.tokens, ...theme.tokens },
    decorations: { ...(parent.decorations || {}), ...(theme.decorations || {}) },
  };
}

const kebab = (s) => s.replace(/[A-Z]/g, (c) => '-' + c.toLowerCase());
const escapeHtml = (s) => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');

async function fileExists(path) {
  try { await access(path); return true; } catch { return false; }
}

async function imageToDataUri(path) {
  const buf = await readFile(path);
  const ext = path.toLowerCase().split('.').pop();
  const mime = ext === 'jpg' || ext === 'jpeg' ? 'image/jpeg' : 'image/png';
  return `data:${mime};base64,${buf.toString('base64')}`;
}

async function renderOne({ browser, screen, caption, theme, locale }) {
  const sourcePath = join(ROOT, 'sources', screen.source);
  if (!(await fileExists(sourcePath))) {
    console.warn(`  ⚠ Falta source: sources/${screen.source} — saltando #${screen.id}`);
    return false;
  }

  const [htmlTpl, cssTpl] = await Promise.all([
    readFile(join(ROOT, 'templates/screenshot.html'), 'utf8'),
    readFile(join(ROOT, 'templates/styles.css'), 'utf8'),
  ]);

  const cssVars = Object.entries(theme.tokens)
    .map(([k, v]) => `  --${kebab(k)}: ${v};`)
    .join('\n');

  const sourceUri = await imageToDataUri(sourcePath);

  const html = htmlTpl
    .replace('{{LANG}}', LANG_BY_LOCALE[locale] || 'es')
    .replace('/* THEME_VARS */', cssVars)
    .replace('/* INLINE_CSS */', cssTpl)
    .replace('{{CAPTION}}', escapeHtml(caption))
    .replace('{{SCREEN_SRC}}', sourceUri)
    .replace('{{DECORATION_TOP}}', theme.decorations?.top || '')
    .replace('{{DECORATION_BOTTOM}}', theme.decorations?.bottom || '');

  const outDir = join(ROOT, 'output', locale, theme.name);
  await mkdir(outDir, { recursive: true });
  const outPath = join(outDir, `${screen.id}.png`);

  if (values.debug) {
    await writeFile(outPath.replace(/\.png$/, '.html'), html, 'utf8');
  }

  const page = await browser.newPage();
  await page.setViewport({ width: 1080, height: 1920, deviceScaleFactor: 1 });
  await page.setContent(html, { waitUntil: 'networkidle0' });
  await page.evaluateHandle('document.fonts.ready');
  await page.screenshot({ path: outPath, type: 'png', captureBeyondViewport: false, clip: { x: 0, y: 0, width: 1080, height: 1920 } });
  await page.close();

  console.log(`  ✓ ${locale}/${theme.name}/${screen.id}.png`);
  return true;
}

async function main() {
  console.log(`\n→ theme=${values.theme}  locale=${values.locale}\n`);

  const [theme, screensCfg, captionsCfg] = await Promise.all([
    loadTheme(values.theme),
    loadJson(join(ROOT, 'config/screens.json')),
    loadJson(join(ROOT, 'config/captions.json')),
  ]);

  const captions = captionsCfg[values.locale];
  if (!captions) {
    throw new Error(`Locale "${values.locale}" no existe en captions.json. Disponibles: ${Object.keys(captionsCfg).join(', ')}`);
  }

  const onlyIds = values.only ? new Set(values.only.split(',').map((s) => Number(s.trim()))) : null;
  const targets = screensCfg.screens.filter((s) => !onlyIds || onlyIds.has(s.id));

  if (targets.length === 0) {
    console.log('No hay screens que renderizar.');
    return;
  }

  const browser = await puppeteer.launch({ headless: true, args: ['--font-render-hinting=none'] });
  try {
    let rendered = 0;
    for (const screen of targets) {
      const caption = captions[String(screen.id)];
      if (!caption) {
        console.warn(`  ⚠ Falta caption para #${screen.id} en ${values.locale} — saltando`);
        continue;
      }
      const ok = await renderOne({ browser, screen, caption, theme, locale: values.locale });
      if (ok) rendered++;
    }
    console.log(`\n${rendered}/${targets.length} screenshots generados → output/${values.locale}/${theme.name}/\n`);
  } finally {
    await browser.close();
  }
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});
