# Release Notes Generator - Google Play Store

## Prompt para Claude Code

Usa este prompt para generar release notes optimizadas para Google Play Store.

---

## Instrucciones para Claude

```
Genera release notes para Google Play Store basadas en los commits de los últimos 3 meses.

REQUISITOS IMPORTANTES:

1. FORMATO:
   - Usa etiquetas de idioma: <es-419> para español y <en-US> para inglés
   - SOLO texto plano dentro de las etiquetas (NO HTML: sin <b>, <br>, <i>, etc.)
   - Máximo 10 líneas de contenido por idioma
   - Una línea en blanco entre cada punto

2. ESTRUCTURA DE CADA IDIOMA:
   Línea 1: Título principal con emoji
   Línea 2: (vacía)
   Líneas 3-9: Características principales (7-8 puntos máximo)
   Línea 10: (vacía)
   Línea 11: Mensaje final sobre el público objetivo

3. CONTENIDO:
   - Empieza cada característica con un emoji relevante
   - Usa formato: "emoji Nombre: Descripción breve"
   - Enfócate en las funcionalidades más importantes
   - Agrupa mejoras menores en una sola línea ("Mejoras: ...")
   - Lenguaje dirigido a PADRES de niños pequeños
   - Evita jerga técnica

4. PÚBLICO OBJETIVO:
   - Crayon está diseñado para niños que NO saben leer
   - Enfatiza: visual, intuitivo, emojis, animaciones
   - Los padres son quienes leen las release notes

5. ANÁLISIS DE COMMITS:
   - Revisa commits con: git log --since="3 months ago" --pretty=format:"%h - %s (%ar)" --no-merges
   - Agrupa commits relacionados en una sola característica
   - Prioriza: nuevas funcionalidades > mejoras UX > mejoras técnicas
   - Omite: refactorizaciones internas, cambios de build, migraciones técnicas (a menos que impacten rendimiento)

6. EJEMPLO DE FORMATO CORRECTO:

<es-419>
🎨 ¡Nuevas herramientas para pequeños artistas!

🔍 Lupa mágica: Dibuja con precisión siguiendo tu dedo
🎨 Paleta mejorada: Colores organizados con emojis divertidos
↩️ Deshacer/Rehacer: Experimenta sin miedo a equivocarte
🧹 Borrador: Corrige errores fácilmente
🖼️ Galería: Todas tus obras guardadas y organizadas
🗑️ Eliminar seguro: Confirmación antes de borrar
🎉 Animaciones divertidas: Celebraciones al guardar tus dibujos
⚡ Mejoras: App más rápida y estable

Diseñado para niños que aún no leen. ¡Pura diversión visual! 🌈
</es-419>

<en-US>
🎨 New tools for little artists!

🔍 Magic magnifier: Draw precisely following your finger
🎨 Enhanced palette: Colors organized with fun emojis
↩️ Undo/Redo: Experiment without fear of mistakes
🧹 Eraser: Fix errors easily
🖼️ Gallery: All your artwork saved and organized
🗑️ Safe delete: Confirmation before removing
🎉 Fun animations: Celebrations when saving your drawings
⚡ Improvements: Faster and more stable app

Designed for kids who can't read yet. Pure visual fun! 🌈
</en-US>

7. ARCHIVO DE SALIDA:
   - Guarda las release notes en: RELEASE_NOTES.md
   - Incluye fecha/versión al inicio
   - Mantén el formato separado por secciones de idioma

PASOS A SEGUIR:
0. Busca la fecha de la última subida del tag más reciente y ponlo en el siguiente paso
1. Ejecuta: git log --since="3 months ago" --pretty=format:"%h - %s (%ar)" --no-merges
2. Analiza y agrupa los commits por tipo de funcionalidad
3. Selecciona las 7-8 características más relevantes para usuarios finales
4. Genera el contenido en español e inglés
5. Verifica que NO haya etiquetas HTML dentro de <es-419> y <en-US>
6. Guarda en RELEASE_NOTES.md

¡Genera las release notes ahora!
```

---

## Emojis Sugeridos por Categoría

| Categoría | Emojis |
|-----------|--------|
| **Dibujo/Arte** | 🎨 🖌️ ✏️ 🖍️ 🎭 |
| **Herramientas** | 🔍 🧹 ↩️ ⚡ 🔧 |
| **Organización** | 🖼️ 📁 🗂️ 📚 |
| **Acciones** | 🗑️ 💾 ✅ ❌ 🔄 |
| **Efectos** | 🎉 ✨ 💫 🌟 ⭐ |
| **Navegación** | 🧭 🏠 📱 👆 |
| **Colores** | 🌈 🎨 🖍️ 🎪 |
| **Niños** | 👶 🧒 👨‍👩‍👧‍👦 🎈 🎪 |

---

## Límites de Google Play

- **Límite de caracteres**: 500 caracteres por idioma
- **Sin HTML**: Solo texto plano (emojis permitidos)
- **Formato**: Saltos de línea permitidos
- **Idiomas**: Usa códigos ISO (es-419, en-US, etc.)

---

## Comandos Útiles

```bash
# Ver commits de los últimos 3 meses
git log --since="3 months ago" --oneline --no-merges

# Ver commits con más detalle
git log --since="3 months ago" --pretty=format:"%h - %s (%ar)" --no-merges

# Contar commits por tipo (Feat, Fix, Refactor)
git log --since="3 months ago" --oneline --no-merges | grep -E "^[a-f0-9]+ (Feat|Fix|Refactor)" | wc -l

# Ver solo los Feat (features)
git log --since="3 months ago" --oneline --no-merges | grep "Feat:"
```

---

## Checklist de Validación

Antes de publicar en Google Play, verifica:

- [ ] Sin etiquetas HTML dentro de `<es-419>` y `<en-US>`
- [ ] Máximo 10 líneas de contenido por idioma
- [ ] Emojis incluidos y relevantes
- [ ] Lenguaje enfocado a padres (no técnico)
- [ ] Menciona que la app es para niños que no leen
- [ ] Características más importantes están incluidas
- [ ] Traducción al inglés es correcta y natural
- [ ] No excede 500 caracteres por idioma
- [ ] Probado copiando directamente a Google Play Console

---

## Notas

- Este prompt está optimizado para **Crayon**, una app de dibujo para niños
- Ajusta el período de tiempo (3 meses) según tus necesidades
- Personaliza los emojis según el tema de tu app
- Mantén el tono alegre y accesible para padres

---

**Última actualización**: Diciembre 2025
