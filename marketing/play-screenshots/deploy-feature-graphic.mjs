#!/usr/bin/env node
// Copia el feature-graphic generado a app/src/main/play/listings/{locale}/graphics/feature-graphic/1.png
import { copyFile, mkdir, access } from 'node:fs/promises';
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
  const src = join(ROOT, 'output', 'feature-graphic', locale, values.theme, '1.png');
  const dstDir = join(REPO, 'app/src/main/play/listings', locale, 'graphics/feature-graphic');
  const dst = join(dstDir, '1.png');

  if (!(await fileExists(src))) {
    console.warn(`⚠ ${locale}: falta output (corre 'npm run build:feature:${locale === 'es-419' ? 'es' : 'en'}' antes)`);
    return 0;
  }

  await mkdir(dstDir, { recursive: true });
  await copyFile(src, dst);
  console.log(`  ✓ ${locale}/feature-graphic/1.png`);
  return 1;
}

async function main() {
  console.log(`\n→ Deploy feature-graphic  theme=${values.theme}  locales=${LOCALES.join(', ')}\n`);
  let total = 0;
  for (const locale of LOCALES) {
    total += await deployLocale(locale);
  }
  console.log(`\n${total} archivos copiados a app/src/main/play/listings/\n`);
  console.log('Siguiente paso: revisar git diff y publicar con ./gradlew :app:publishReleaseListing');
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});
