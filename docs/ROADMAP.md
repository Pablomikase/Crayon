# Roadmap de Desarrollo - Crayon

> Documento de planificación para aumentar usuarios, engagement y monetización.
> Incluye preparación para el programa [Level Up de Google Play Games](https://play.google.com/console/about/levelup/).

**Última actualización**: Abril 2026

---

## Estado Actual de la App

### Fortalezas
- Arquitectura Clean Architecture multi-módulo bien implementada
- Material 3 Expressive con feedback visual excelente
- Localización en 2 idiomas (EN, ES)
- Analytics comprensivo (34 eventos Firebase)
- Sincronización de contenido remoto funcional (templates SVG)
- Sistema de notificaciones implementado
- Sistema de preferencias de usuario implementado

### Debilidades / Oportunidades
- Sin monetización
- Engagement básico (sin gamificación local, sin daily loop)
- Sin características de retención (streaks, achievements, mascota)
- Sin parental controls (críticos para audiencia infantil)
- Canvas dependiente de plantillas (sin modo libre)
- Toolbar limitado (lápiz + borrador, sin bucket fill, sin pinceles variados)

---

## Bugs Críticos (Resolver Primero)

| Problema | Impacto | Ubicación |
|----------|---------|-----------|
| Memory leak en screenshot | Crashes, OOM, malas reviews | `EditorViewModel.kt` |
| `fallbackToDestructiveMigration()` | Pérdida de pinturas al actualizar | `AppDatabase.kt` |
| Sin auto-save del canvas | Se pierde el trabajo si la app muere | `EditorViewModel.kt` |

**IMPORTANTE**: Estos bugs destruirán la retención si no se arreglan antes de implementar nuevas features.

---

## Análisis de Funcionalidades Propuestas

Priorización por ratio **valor / esfuerzo** (similar a WSJF). Valor pondera retención, engagement, satisfacción de la audiencia infantil y mental health. Esfuerzo pondera complejidad técnica e infraestructura existente.

### Matriz Maestra

| # | Funcionalidad | Valor | Esfuerzo | Ratio | Fase |
|---|---------------|-------|----------|-------|------|
| 11 | Más categorías de plantillas | 8 | 1 | **8.0** | 1 |
| 10 | Colores recientes | 5 | 1 | **5.0** | 1 |
| 1  | Modo Lienzo Libre | 9 | 2 | **4.5** | 1 |
| 17 | Modo Sin Distracciones | 4 | 1 | **4.0** | 1 |
| 9  | Sonidos de feedback | 7 | 2 | **3.5** | 1 |
| 7  | Fondos / Escenas | 8 | 3 | **2.7** | 2 |
| 13 | Favoritos en galería | 5 | 2 | **2.5** | 1 |
| 14 | Mascota reactiva | 7 | 3 | **2.3** | 1 |
| 6  | Reto visual diario | 8 | 4 | **2.0** | 2 |
| 3  | Sellos / Stickers | 8 | 4 | **2.0** | 2 |
| 2  | Bucket Fill | 9 | 5 | **1.8** | 2 |
| 15 | Marco decorativo al guardar | 5 | 3 | **1.7** | 2 |
| 12 | Insignias visuales (local) | 6 | 4 | **1.5** | 2 |
| 5  | Parent Zone (PIN) | 9 | 6 | **1.5** | 3 |
| 18 | Temas estacionales UI | 5 | 4 | **1.25** | 4 |
| 16 | Widget de Android | 6 | 5 | **1.2** | 4 |
| 4  | Estilos de pincel | 7 | 7 | **1.0** | 4 |
| 8  | Modo guiado | 7 | 9 | **0.78** | 4 |

### Funcionalidades Adicionales Sugeridas

| # | Funcionalidad | Valor | Esfuerzo | Ratio | Justificación |
|---|---------------|-------|----------|-------|---------------|
| A | Auto-save / recuperación de dibujo | 8 | 2 | **4.0** | Bug crítico de UX disfrazado. Si la app muere, se pierde el trabajo. |
| B | Onboarding Lottie sin texto | 7 | 2 | **3.5** | Crítico para audiencia no-lectora. Lottie ya está integrado. |
| C | Print intent | 6 | 2 | **3.0** | Los padres adoran imprimir lo que crean los niños. Intent estándar. |
| D | Color mixing (arrastrar colores) | 7 | 4 | **1.75** | Educativo + creativo. Diferenciador único. |
| E | Simetría / espejo | 7 | 4 | **1.75** | Wow factor con poco esfuerzo. Trazos espejados en eje. |
| F | Time-lapse del dibujo | 8 | 6 | **1.3** | Replay animado del proceso. Súper compartible. |
| G | Multi-perfil familiar | 6 | 6 | **1.0** | Una tablet, varios niños. Diferenciador familiar. |
| H | Shape stamps (círculo, estrella) | 6 | 3 | **2.0** | Para los más pequeños que aún no dibujan formas. |

---

## Roadmap por Fases

### FASE 0 — Estabilidad (2-3 semanas)

Pre-requisito de cualquier feature nueva. Sin esto, las nuevas funcionalidades amplifican los bugs.

- [ ] Fix memory leak en screenshot (`EditorViewModel.kt`)
- [ ] Implementar migraciones explícitas de Room DB (eliminar `fallbackToDestructiveMigration`)
- [ ] **Auto-save del canvas (#A)** — guardar estado parcial cada N trazos
- [ ] Aumentar test coverage (objetivo: 60%+)
- [ ] Revisar y optimizar rendimiento del canvas (especialmente con muchos paths)

---

### FASE 1 — Quick Wins (3-4 semanas)

Features de alto ratio que reutilizan infraestructura existente. Bajo riesgo, impacto inmediato.

- [ ] **#11 Más categorías de plantillas** — solo content delivery (vehículos, dinosaurios, comida, espacio, cuentos). Cero código cliente.
- [ ] **#10 Colores recientes** — fila de los últimos 8 colores usados sobre el selector actual.
- [ ] **#1 Modo Lienzo Libre** — añadir entry point desde dashboard que abre canvas sin SVG inicial.
- [ ] **#9 Sonidos de feedback** — trazo, selección de color, guardado. Asset audio + integración con `EditorEvent`.
- [ ] **#17 Modo Sin Distracciones** — activar DnD durante el canvas (`NotificationManager.setInterruptionFilter`).
- [ ] **#13 Favoritos en galería** — campo `isFavorite` en Room + UI de corazón.
- [ ] **#14 Mascota reactiva** — usar `astronauta.json` / `fantasma.json` en triggers (primer launch, save, inactividad).
- [ ] **#B Onboarding Lottie sin texto** — primer launch animado para niños no lectores.

**Métricas a observar tras la fase**: tiempo de sesión promedio, retención D1, número de dibujos guardados por usuario.

---

### FASE 2 — Engagement Core (6-8 semanas)

Las features que **mueven la aguja** en retención y engagement. Reutilizan la infraestructura de SVG remoto y notificaciones.

- [ ] **#2 Bucket Fill** — flood fill sobre bitmap del canvas. Tolerancia de color para SVG con anti-aliasing.
- [ ] **#3 Sellos / Stickers** — biblioteca remota (animales, comida, vehículos, espacio, dinosaurios). Reutiliza pipeline SVG.
- [ ] **#7 Fondos / Escenas** — selector pre-canvas (cielo nocturno, océano, selva, espacio). Mismo pipeline SVG.
- [ ] **#6 Reto visual diario** — notificación + animación Lottie + plantilla del día. Sin texto, sin ranking.
- [ ] **#12 Insignias visuales (local)** — primer dibujo, todos los colores, X dibujos guardados. Sin comparación social, refuerzo positivo puro.
- [ ] **#15 Marco decorativo al guardar** — selector de marco antes del save (estrellas, flores, arcoíris).
- [ ] **#H Shape stamps** — círculo, cuadrado, estrella, corazón. Para los más pequeños.

**Métricas a observar**: DAU/MAU, retención D7 y D30, número de notificaciones de reto aceptadas, distribución de uso de herramientas.

---

### FASE 3 — Parent Zone & Monetización (5-7 semanas)

La fase estratégica. **Parent Zone es el multiplicador de recomendaciones**: los padres son quienes instalan y recomiendan apps infantiles. Sin Parent Zone, el techo de adopción es bajo.

- [ ] **#5 Parent Zone (PIN gate)**
  - [ ] Acceso protegido por PIN visual (no texto)
  - [ ] Exportar dibujo a galería del dispositivo
  - [ ] Compartir creación (Share sheet nativo)
  - [ ] **#C Print intent**
  - [ ] Estadísticas de tiempo de uso
  - [ ] Configurar límite de tiempo de pantalla
  - [ ] Activar/desactivar notificaciones por categoría
- [ ] **Google Play Billing** integración base
- [ ] **Paywall freemium no intrusivo**:
  - GRATIS: 5 paletas, plantillas básicas, lienzo libre, save local
  - PREMIUM ($2.99/mes o $19.99/año): paletas ilimitadas, sellos, cloud sync, sin watermark, insignias exclusivas
- [ ] **Cloud sync** (requisito Level Up)
- [ ] Restore purchases
- [ ] Analytics de conversión

**Métricas a observar**: tasa de activación de Parent Zone, conversión free→premium, ARPU, churn.

---

### FASE 4 — Diferenciación y Riqueza Creativa (8-10 semanas)

Features que distinguen a Crayon de competidores. Inversión más alta, payoff a largo plazo.

- [ ] **#4 Estilos de pincel** — crayón texturizado, marcador, acuarela, spray. Requiere cambios en rendering pipeline.
- [ ] **#D Color mixing** — arrastrar un color sobre otro los mezcla. Diferenciador educativo único.
- [ ] **#E Simetría / espejo** — espejo del trazo en eje configurable.
- [ ] **#F Time-lapse del dibujo** — almacenar stroke history como animación replay. Compartible.
- [ ] **#16 Widget de Android** — Glance API + último dibujo en home screen.
- [ ] **#18 Temas estacionales** — el home cambia con la época del año.
- [ ] **#8 Modo guiado** — instrucciones paso a paso animadas. Content-heavy: cada tutorial necesita assets dedicados.
- [ ] **#G Multi-perfil familiar** — varios niños en una sola tablet.

---

### FASE 5 — Level Up Integration (6-8 semanas)

Migrar el sistema de logros local al de Play Games Services para calificar al programa Level Up.

- [ ] Integrar Play Games Services SDK
- [ ] Migrar insignias locales a Achievements API
- [ ] Implementar Cloud Save con Play Games (encima de cloud sync de Fase 3)
- [ ] Sign-in con cuenta de Google Play Games
- [ ] Sidekick overlay integration
- [ ] Seamless restore (deadline noviembre 2026)

#### Requisitos del Programa Level Up

| Requisito | Deadline | Cubierto en |
|-----------|----------|-------------|
| Play Games sign-in | Julio 2026 | Fase 5 |
| Cloud Save | Julio 2026 | Fase 3 + 5 |
| Achievements API | Julio 2026 | Fase 5 (migración de Fase 2) |
| Sidekick overlay | Julio 2026 | Fase 5 |
| Seamless restore | Noviembre 2026 | Fase 5 |

#### Beneficios de Level Up
- Acceso a la pestaña "You" en Play Store
- Mayor probabilidad de featured placement
- Reportes avanzados de rendimiento
- Visibilidad editorial mejorada

> **Nota**: Level Up está diseñado para juegos. Crayon puede posicionarse como **"creative game"** combinando insignias + retos diarios + mascota reactiva.

---

## Modelo de Monetización (Ampliado)

### Modelos Evaluados

| Modelo | Pros | Contras | Recomendación |
|--------|------|---------|---------------|
| **Freemium** | No intrusivo, kid-friendly | Menor conversión | **Recomendado** |
| **Subscripción familiar** | Ingresos recurrentes | Complejo | Considerar fase 6 |
| **Ads (rewarded)** | Fácil implementar | Hostil para audiencia infantil | **Evitar** |
| **One-time purchase** | Simple | Limita ingresos | Como fallback |

### Plan de Contenido Premium

```
GRATIS:
- Lienzo libre y plantillas básicas
- 5 paletas de colores
- Sellos básicos (cada categoría: 5 sellos)
- Fondos básicos (3)
- Sonidos de feedback
- Insignias core (7)
- Save local + 1GB cloud sync

PREMIUM ($2.99/mes o $19.99/año):
- Paletas ilimitadas
- Stickers premium (todas las colecciones, incluyendo estacionales)
- Fondos premium (todos)
- Estilos de pincel avanzados (acuarela, spray)
- Modo guiado completo
- Marco decorativo premium
- Cloud sync ilimitado
- Time-lapse en HD
- Sin watermark al compartir
- Insignias exclusivas
- Acceso anticipado a temas estacionales
```

---

## Métricas de Éxito

### Engagement
- DAU/MAU ratio > 20%
- Sesión promedio > 5 minutos
- Retención D7 > 30%
- Retención D30 > 15%

### Monetización
- Conversión free→premium > 3%
- ARPU > $0.50
- Churn mensual < 10%

### Adquisición
- Organic installs growth > 10% mensual
- Rating > 4.5 estrellas
- Reviews positivas > 80%

### Mental Health (audiencia infantil)
- Sesiones < 60min (límite saludable de uso)
- Activación de Modo Sin Distracciones > 30% de las sesiones largas
- Tasa de aceptación de Reto Diario sin presión > 25%

---

## Principios de Diseño Transversales

Estos principios deben respetarse en TODA feature implementada:

1. **Sin texto innecesario** — la audiencia puede no leer. Iconos, animaciones, sonidos.
2. **Sin ranking ni comparación social** — refuerzo positivo, nunca presión.
3. **Sin gamification tóxico** — no streaks que castigan al fallar, no FOMO.
4. **Parental control real, no teatro** — el PIN debe funcionar, los límites de tiempo deben respetarse.
5. **Visual feedback siempre** — cada acción del niño debe tener una respuesta animada/sonora inmediata.
6. **Mental health first** — la app es un refugio creativo, no un canal de ingresos a costa del bienestar del niño.

---

## Recursos Útiles

- [Play Games Services Documentation](https://developers.google.com/games/services)
- [Google Play Billing](https://developer.android.com/google/play/billing)
- [Level Up Program](https://play.google.com/console/about/levelup/)
- [Designing for Children](https://developer.android.com/docs/quality-guidelines/build-for-billions/device-capacity)
- [Glance API (Widgets)](https://developer.android.com/jetpack/androidx/releases/glance)

---

## Historial de Cambios

| Fecha | Cambio |
|-------|--------|
| Enero 2026 | Documento inicial creado |
| Abril 2026 | Integración de 18 funcionalidades propuestas + 8 sugerencias adicionales. Reorganización en 6 fases (0-5) con priorización por ratio valor/esfuerzo. Añadida sección de principios de diseño transversales. |
