# Play Listing — Estado del trabajo

> Documento vivo para retomar la actualización de la ficha de Google Play.
> Generado durante la sesión del 2026-05-02.

---

## ✅ Hecho en la sesión del 2026-05-02

### Textos del listing

- **es-419 reescrito**:
  - `short-description.txt` — 72/80 chars, tono filosófico ("refugio creativo, sin anuncios, sin compras, sin prisa")
  - `full-description.txt` — ~1.970/4.000 chars, estructura nueva: apertura emocional → qué puede hacer el peque → por qué Crayon es diferente → diseño no-lector → para padres → cierre filosófico
- **en-US creado de cero**:
  - `title.txt` (`Crayon: Paint & Create`)
  - `short-description.txt` (74/80)
  - `full-description.txt` (~1.784/4.000)
- **Tono nuevo alineado con `docs/ROADMAP.md`**: foco en process-over-result, sin streaks, sin comparación social, lenguaje cálido al padre. Reemplaza la copy anterior estilo "feature list comercial".

### Estructura en-US

- Creado `app/src/main/play/listings/en-US/` completo
- Duplicados los `graphics/` desde es-419 como punto de partida (icon, feature-graphic, phone, tablet, large-tablet)
- ⚠️ Los screenshots son los mismos píxeles que es-419 — los textos visibles dentro siguen en español ("Buho", "Oso", "Gato", "Ardilla")

### Reordenado de phone-screenshots (en es-419 y en-US)

Nuevo orden: primero variedad de contenido, luego acción, luego control:

| # nuevo | Antes era | Qué muestra |
|---|---|---|
| 1 | 5 | Biblioteca de animales (hook visual de variedad) |
| 2 | 6 | León a medio pintar (acción + emoción) |
| 3 | 1 | Paleta de colores |
| 4 | 4 | Galería personal |
| 5 | 3 | Slider de grosor |
| 6 | 2 | Outline limpio |

Tablet y large-tablet **no se reordenaron** — los #3 están rotos pero ya estaban al final.

### Limpieza

- Eliminado `release-notes/es-419/alpha.txt` (contenía marketing copy obsoleto y el track alpha no se usa en `/release`). Si alguna vez se necesita, recrear con: `git checkout HEAD~1 -- app/src/main/play/release-notes/es-419/alpha.txt`

---

## 🔜 Pendiente

### 🔴 Alta prioridad — antes del próximo release

- [ ] **Refilmar `tablet-screenshots/3.png` y `large-tablet-screenshots/3.png`**: actualmente muestran 90% en blanco, parece producto roto en Play Store
- [ ] **Validar al publicar**: confirmar que GPP/Play sube correctamente el listing en-US (textos + gráficos heredados). Si Play exige assets propios para en-US, ya están duplicados desde es-419
- [ ] **Generar screenshots actualizados** que reflejen las features actuales que la copy ya promete:
  - Pantalla de inicio nueva (Hero Play Mode picker con dibujar / pintar / cuentos)
  - Lienzo Libre en uso
  - Modo espejo en acción (mariposa simétrica a medio dibujar)

### 🟡 Media prioridad

- [ ] **Captions sobre los screenshots** — copy ya propuesto en sesión, falta diseñar overlay visual:

  | Screenshot | ES | EN |
  |---|---|---|
  | #1 (biblioteca) | Muchos amigos esperando color | Friends waiting to be colored |
  | #2 (mid-coloring) | A su ritmo, sin prisa | At their pace, no rush |
  | #3 (paleta) | Una paleta para descubrir | A palette to discover |
  | #4 (galería) | Una galería solo suya | A gallery just for them |
  | #5 (grosor) | Trazos a su medida | Strokes their size |
  | #6 (outline) | Su lienzo, su decisión | Their canvas, their call |

  **Notas de diseño**: barra superior ~120-150 px, bold ~48-60pt, color cálido (verde-oliva del header o beige), sin emojis en el caption, dejar 50px libres abajo
- [ ] **Set en-US separado** de screenshots con captions traducidos al inglés (hoy comparten archivos con es-419)
- [ ] **Rediseñar feature graphic** (1024×500) con mascota Lottie, claim filosófico, sin grid genérico
- [ ] **Revisar paleta del color picker**: la copy promete "colores suaves" pero los screenshots muestran rojo/magenta/cian saturados. Decidir: actualizar paleta de la app o quitar la promesa de la description (ya no aparece en la nueva, pero conviene dejar la coherencia clara)

### 🟢 Baja prioridad — siguiente iteración de marca

- [ ] **Rediseñar icono** — el actual (caja de crayolas flat-illustration) es genérico, no usa la identidad de Crayon ni la mascota
- [ ] **Considerar Title con keyword "para Niños" / "for Kids"** si se necesita más descubrimiento ASO. Variantes propuestas: `Crayon: Pintar para Niños` (26), `Crayon · Drawing for Kids` (25)

---

## 📂 Archivos tocados en esta sesión

### Modificados
- `app/src/main/play/listings/es-419/short-description.txt`
- `app/src/main/play/listings/es-419/full-description.txt`
- `app/src/main/play/listings/es-419/graphics/phone-screenshots/{1..6}.png` (reordenados)

### Creados
- `app/src/main/play/listings/en-US/title.txt`
- `app/src/main/play/listings/en-US/short-description.txt`
- `app/src/main/play/listings/en-US/full-description.txt`
- `app/src/main/play/listings/en-US/graphics/` (copia de es-419/graphics, con phone-screenshots ya reordenados)

### Eliminados
- `app/src/main/play/release-notes/es-419/alpha.txt`

---

## 🧠 Decisiones tomadas (para no re-debatir)

- **Title sin cambios**: `Crayon: Pintar y Crear` (es) y `Crayon: Paint & Create` (en) — mantener identidad establecida. Variante con "para Niños" descartada por ahora; reabrir solo si las métricas de install conversion piden boost de ASO
- **No tocar release-notes existentes** (`internal.txt` y `production.txt`) — son recientes (v1.5.2) y siguen el formato del skill `/release`
- **No reordenar tablet/large-tablet screenshots** — el #3 está roto pero ya está al final, moverlo empeoraría la primera impresión
- **No crear `en-US/alpha.txt`** — el track alpha no se usa en la pipeline `/release`
- **"Cuentos" se queda como bullet en la description** — el Hero Play Mode picker ya lleva a esa sección aunque la implementación esté evolucionando (commit `d733002`)

---

## 🔗 Referencias

- **Filosofía del producto**: `docs/ROADMAP.md` § "Filosofía como Brújula"
- **Pipeline de release**: `.claude/commands/release.md`
- **Audiencia target**: `CLAUDE.md` § "Target Audience"
- **GPP (Gradle Play Publisher)**: configurado en `app/build.gradle.kts`, credenciales en `~/.keys/crayon/play-key.json`

---

## 🧭 Cómo retomar mañana

1. Leer este doc (estás aquí)
2. Decidir si abordas **Alta prioridad** (refilmar tablet screenshots) o **Media** (diseñar captions)
3. Si vas a publicar, primero correr `./gradlew :app:bootstrapReleaseListing` (dry-run) o publicar directamente con `/release` — y validar en Play Console que el listing en-US se subió bien
