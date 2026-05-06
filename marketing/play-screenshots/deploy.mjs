#!/usr/bin/env node
// Copia los PNGs generados a app/src/main/play/listings/{locale}/graphics/phone-screenshots/
import { copyFile, mkdir, readdir, access } from 'node:fs/promises';
import { join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';
import { parseArgs } from 'node:util';

const ROOT = dirname(fileURLToPath(import.meta.url));
const REPO = join(ROOT, '..', '..');

const { values } = parseArgs({
  options: {
    theme: { type: 'string', default: 'default' },
    locale: { type: 'string' },
  },
});

const LOCALES = values.locale ? [values.locale] : ['es-419', 'en-US'];

async function fileExists(path) {
  try { await access(path); return true; } catch { return false; }
}

async function deployLocale(locale) {
  const src = join(ROOT, 'output', locale, values.theme);
  const dst = join(REPO, 'app/src/main/play/listings', locale, 'graphics/phone-screenshots');

  if (!(await fileExists(src))) {
    console.warn(`⚠ ${locale}: no hay output (corre 'npm run build:${locale === 'es-419' ? 'es' : 'en'}' antes)`);
    return 0;
  }

  await mkdir(dst, { recursive: true });
  const files = (await readdir(src)).filter((f) => f.endsWith('.png')).sort();

  let copied = 0;
  for (const f of files) {
    await copyFile(join(src, f), join(dst, f));
    console.log(`  ✓ ${locale}/${f}`);
    copied++;
  }
  return copied;
}

async function main() {
  console.log(`\n→ Deploy theme=${values.theme}  locales=${LOCALES.join(', ')}\n`);
  let total = 0;
  for (const locale of LOCALES) {
    total += await deployLocale(locale);
  }
  console.log(`\n${total} archivos copiados a app/src/main/play/listings/\n`);
  console.log('Siguiente paso: revisar git diff y publicar con /release o ./gradlew :app:publishReleaseListing');
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});
