---
description: Publica una nueva versión de Crayon a Play Store (track internal) usando Gradle Play Publisher, genera release notes desde git, sube versión y crea tag.
argument-hint: "[patch|minor|major] (default: patch)"
---

# Release a Play Store (track internal)

Vas a publicar una nueva versión de Crayon al track **internal** de Play Console. La release queda en estado DRAFT — el usuario decide manualmente cuándo promoverla a producción.

**Bump type**: `$ARGUMENTS` (si está vacío, usa `patch`)

---

## Pre-requisitos (verificar antes de empezar)

Ejecuta estas comprobaciones en paralelo y aborta si alguna falla:

1. **Working tree limpio**: `git status --porcelain` no debe devolver nada (excepto archivos del `.claude/` o similares no relacionados con la release). Si hay cambios sin commitear, **pregunta al usuario** si quiere abortar o continuar incluyéndolos.
2. **Branch correcta**: estás en `main`. Si no, pregunta antes de continuar.
3. **Archivos de credenciales**: existen `~/.keys/crayon/play-key.json` y el keystore configurado en `local.properties`. Si no, aborta con instrucciones.
4. **Último tag**: `git describe --tags --abbrev=0` para saber desde qué punto generar release notes.

---

## Pasos

### 1. Determinar nueva versión

Lee `gradle/libs.versions.toml`:
- `projectVersionCode` → siempre +1
- `projectVersionName` → bump semver según `$ARGUMENTS`:
  - `patch` (default): `1.5.1` → `1.5.2`
  - `minor`: `1.5.1` → `1.6.0`
  - `major`: `1.5.1` → `2.0.0`

Muestra al usuario la nueva versión calculada (`vX.Y.Z (versionCode N)`) y **pide confirmación** antes de proseguir.

### 2. Generar release notes

```bash
git log <último-tag>..HEAD --oneline --no-merges
```

#### Audiencia y tono (CRÍTICO)

Las release notes en Google Play **las leen los padres y madres**, no los niños (que en su mayoría no leen aún). Estos textos son su único aviso de qué cambia en la app que usan sus hijos. Por eso:

- **Tono amigable, cálido y cercano** — como hablándole a un padre que confía la app a su hijo. Nada de jerga técnica.
- **Enfoque en el beneficio para el niño y la tranquilidad del adulto** — qué experiencia nueva tendrá el niño, qué problema deja de preocupar al padre.
- **Lenguaje sencillo y emocional** — usa verbos cotidianos ("ahora puede dibujar...", "mejoramos...", "arreglamos un fallo que...").
- **Emojis con moderación** — añaden calidez visual y ayudan a escanear la lista. No abuses (1 por bullet máximo).
- **Evita imperativos fríos** ("Added X") y términos de desarrollo ("ViewModel", "refactor", "API").

Ejemplos del tono correcto:
- ✅ "🎨 Nuevo modo espejo: ahora puede dibujar figuras simétricas como por arte de magia"
- ✅ "🐛 Arreglamos un problema que hacía que algunos dibujos se perdieran al guardarlos"
- ✅ "✨ Mejoramos la fluidez al pintar — el lápiz responde más rápido"
- ❌ "Refactor de PaintingViewModel"
- ❌ "Added new feature flag for mirror mode"
- ❌ "🎨🎨🎨 NUEVO! Mirror Mode!! 🎉🎉🎉" (excesivo, marketinero)

#### Reglas de contenido

- **Idiomas a generar**: SIEMPRE genera release notes para **todos los idiomas que ya existen** en `app/src/main/play/release-notes/`. Lista los directorios primero con `ls app/src/main/play/release-notes/` para ver qué idiomas hay (mínimo `es-419`, posiblemente `en-US` u otros). NO inventes traducciones a idiomas que no estaban antes.
- **Filtra commits**: ignora `chore:`, `refactor:`, `docs:`, `test:`, `ci:`, `build:`. Incluye `feat:` y `fix:`. Si un commit no encaja en un patrón, evalúa si afecta al usuario final.
- **Agrupa cambios similares** en un solo bullet si tiene sentido (no hagas listas de 10 puntos cuando 3 lo cuentan mejor).
- **Formato**: bullets con `•` al inicio de cada línea o emoji+texto. NO uses markdown (Play Store no lo renderiza, se ve literal).

#### Límite de caracteres por idioma (CRÍTICO — verificar antes de escribir)

Google Play impone un **máximo de 500 caracteres por idioma** en release notes. **Antes** de escribir cada archivo:

1. Cuenta caracteres del texto generado para ese idioma (incluyendo saltos de línea, emojis, espacios).
2. Si excede 500 → recórtalo (combina bullets, elimina los menos relevantes, acorta frases).
3. Verifica de nuevo después de recortar.
4. Solo cuando todos los idiomas cumplan el límite, escribe los archivos.

Reporta al usuario el conteo final por idioma (ej. "es-419: 387/500, en-US: 412/500") como confirmación.

#### Flujo de aprobación

Muestra al usuario el **borrador completo de todos los idiomas** con conteo de caracteres y **pide confirmación o ediciones** antes de escribir nada al disco. El usuario puede:
- Aprobar todo
- Pedir cambios de tono/contenido
- Pedir traducción adicional o eliminación de un idioma

Cuando esté aprobado, escribe los archivos en:
- `app/src/main/play/release-notes/<idioma>/internal.txt` para cada idioma existente.

Tras escribir, **vuelve a verificar** que cada archivo tiene ≤500 caracteres con `wc -m` (cuenta caracteres incluyendo el salto final).

### 3. Actualizar versiones en `libs.versions.toml`

Edita las dos líneas:
```toml
projectVersionCode = "<nuevo>"
projectVersionName = "<nuevo>"
```

### 4. Publicar AAB al track internal

```bash
./gradlew :app:publishReleaseBundle
```

Esto:
- Compila el AAB en modo release (firmado automáticamente con el keystore configurado)
- Lo sube al track `internal` de Play Console como **DRAFT**

Si falla, **NO continúes** con commit/tag — investiga el error y reporta al usuario.

### 5. Commit + tag

Si la publicación fue exitosa:

```bash
git add gradle/libs.versions.toml app/src/main/play/release-notes/
git commit -m "release: vX.Y.Z (versionCode N)

<copia aquí las release notes en español>

Co-Authored-By: Claude Opus 4.7 <noreply@anthropic.com>"

git tag -a vX.Y.Z -m "Release vX.Y.Z"
```

### 6. Push (con confirmación)

**Pregunta al usuario** si quiere que se haga el push (commit + tag) al remoto. NO pushees automáticamente — es una acción que afecta el repo compartido.

Si el usuario confirma:
```bash
git push origin main
git push origin vX.Y.Z
```

### 7. Resumen final

Reporta al usuario:
- Versión publicada (vX.Y.Z, versionCode N)
- Track: internal (DRAFT)
- Conteo de caracteres por idioma de las release notes
- Tag creado (y pusheado o no)
- **Próximo paso manual**: el usuario debe entrar a Play Console, revisar el draft en internal, y decidir cuándo promoverlo a producción

---

## Reglas importantes

- **NO promuevas a producción automáticamente** — el track final siempre es `internal` y queda en DRAFT.
- **NO uses `--no-verify`** ni saltes validaciones de Gradle/git.
- **Confirma antes de cada paso destructivo**: publicar, commit, tag, push.
- **Si el usuario aborta a mitad de proceso**: revierte lo que hayas escrito (versión, release notes) si no se ha hecho commit todavía.
- **Mantén la coherencia con el target audience del proyecto**: las release notes deben reflejar mejoras de experiencia para niños, descritas con calidez para los padres que las leen.
