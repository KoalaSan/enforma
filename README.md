# EnForma

Aplicación de Android para entrenar en casa, escrita en Kotlin con Jetpack Compose (Material 3).
No necesita gimnasio ni apenas material: incluye un catálogo de ejercicios con peso corporal,
rutinas guiadas, plantillas, calendario, tutorial interactivo, temporizador de intervalos,
seguimiento de progreso y muchos ajustes.

## Descargar e instalar

- **APK 3.4**: [`apk/enforma-3.4.apk`](apk/enforma-3.4.apk) (18,8 MB, Android 8.0 o superior).
  Está firmado con la clave de depuración: se instala y actualiza sin problema en el mismo
  dispositivo, pero no vale para publicar en Play Store.
- Para hacer tu propia versión firmada y seguir programando, mira
  [`docs/BUILD.md`](docs/BUILD.md).

## Funciones

### Navegación principal
- Barra inferior de cinco apartados: **Inicio, Entrenar, Calendario, Estadísticas y Perfil**.
- **Inicio** muestra tu material disponible en casa y tu peso actual, ambos editables desde la
  propia tarjeta; las rutinas recomendadas se filtran por ese material.
- `Entrenar` reúne sesiones rápidas, intervalos, sesión en curso, plan del día, rutinas, plantillas,
  biblioteca de ejercicios e historial sin eliminar las pantallas anteriores.
- `Estadísticas` reutiliza el resumen de progreso real con un título propio.
- `Perfil` permite editar datos corporales, objetivo, nivel, días y minutos semanales, y acceder a
  ajustes, calendario, tutorial y estadísticas.

### Entrenamiento
- **10 rutinas preconstruidas**: full body, core, HIIT, piernas y glúteos, tren superior,
  cardio sin salto, movilidad matutina, express de 5 minutos, espalda y postura, desafío de 20 minutos.
- **Reproductor guiado** con cuenta atrás inicial, series y repeticiones, ejercicios cronometrados,
  descansos automáticos, pausa, salto y navegación entre series. Si sales antes de terminar,
  se guarda el progreso parcial de la sesión.
- **Temporizador de intervalos** con presets (Tabata 20/10, HIIT 40/20, 30/30, express 15/5),
  calentamiento y vuelta a la calma configurables, y creación de presets propios.
- **Avisos multisesoriales**: pitidos, vibración y (opcionalmente) indicaciones de voz en español al
  cambiar de fase. Mantiene la pantalla encendida y puede usar modo pantalla completa.
- **Cálculo de calorías** según MET del ejercicio, peso corporal y duración real de la sesión.
- **Registro real de series**: cada serie completada guarda repeticiones, peso, duración (ejercicios
  cronometrados), RPE opcional y resultado. El reproductor sugiere el siguiente peso usando las
  últimas 4 semanas: +2,5 kg si el RPE fue ≤8, o mantiene el peso si fue ≥9.
- **Nuevos récords automáticos**: al completar una serie se comparan peso, repeticiones o segundos
  con los récords guardados y se actualizan si hay mejora, con aviso en el reproductor.
- **Ranking por ejercicio**: cada ejercicio tiene nivel, XP y rango local calculados con las series
  reales registradas; se muestra en su ficha y en el hub Entrenar.
- **Plan personal local**: genera una rutina editable según objetivo, nivel, material disponible en
  casa y zonas menos trabajadas, sin IA externa ni servicios de pago.
- **Descansos avanzados**: descanso largo cada N series, ampliar/acortar 15 s y saltar descanso;
  el historial registra el tiempo planeado y el tiempo real.
- **Valoración final** de esfuerzo (1–10), ánimo (1–5) y nota libre al terminar.

### Puntos, niveles y compartir
- Cada ejercicio completado otorga puntos: los ejercicios del catálogo puntúan según MET,
  dificultad y tipo (cronometrado o con repeticiones), y los personalizados pueden definir sus
  propios puntos (0 = cálculo automático).
- **Niveles de 500 puntos**: tarjeta de nivel en Inicio y Progreso con barra de avance, puntos
  restantes para el siguiente nivel y últimos premios obtenidos.
- **Sonido de logro** al completar una sesión y sonidos de descanso/cuenta atrás configurables.
- **Compartir progreso tipo historia**: genera una imagen 720×1280 con nivel, puntos, sesiones,
  minutos y racha; se comparte con WhatsApp, Instagram, etc. mediante el selector del sistema.
- **Compartir sesión**: al terminar, el resumen permite compartir una tarjeta con duración, calorías,
  ejercicios, series, esfuerzo, ánimo y la nota escrita.

### Tutorial, calendario y plantillas
- **Tutorial interactivo** de 8 pasos que explica Inicio, Rutinas, Ejercicios, Reproductor,
  Descansos, Calendario, Progreso y Ajustes. Se puede volver a abrir desde Ajustes y permite
  avanzar o volver deslizando.
- **Gestos de deslizamiento** también en el onboarding y en el calendario, donde permiten cambiar
  de mes o semana. Se desactivan si se activa «Reducir movimiento».
- **Guía visual en el primer arranque**: imágenes locales en onboarding, tutorial, novedades y
  resumen del entrenamiento completado, con progreso y tarjetas más claras. Los estados vacíos de
  rutinas, plantillas, ejercicios, historial, fotos y medidas también muestran una imagen guía.
  Antes del primer entrenamiento aparece una guía visual con consejos para empezar.
- **Calendario mensual/semanal** con planes por día, días de descanso, sesiones realizadas,
  notas, rachas y atención inmediata a la rutina planeada.
- **Plantillas de rutinas**: catálogo inicial, creación/edición, duplicado, etiquetas y
  generación de una rutina editable a partir de cualquier plantilla.
- **Generador 1000**: crea 1000 protocolos de entrenamiento a partir del catálogo local, filtrando
  por material y duración; cada protocolo se puede guardar como rutina editable.
- **Listados ordenados**: rutinas, plantillas, ejercicios e historial mantienen un orden estable
  (favoritos, elementos propios y nombre o fecha) para encontrar antes lo que se usa más.
- **Plan semanal y plan diario sincronizados**: cambiar el plan en una vista se refleja en la otra.

### Ejercicios y rutinas
- Catálogo de **40 ejercicios** con grupo muscular, material, nivel, descripción, pasos numerados,
  consejos y una **animación vectorial** de la ejecución dibujada con Canvas.
- Búsqueda, filtros por grupo muscular/material/nivel y favoritos.
- **Ilustraciones locales**: miniaturas por ejercicio, grupo muscular y categoría de rutina en Inicio,
  selectores, listados y detalles; se dibujan en el dispositivo y no requieren internet.
- **Primer arranque con material en casa**: elegir entre más de 50 objetos del hogar (esterilla, silla,
  botellas, banda, barra/mancuernas, cojines, toallas, libros, recipientes, escalera, pelotas, etc.)
  añade automáticamente ejercicios compatibles a favoritos y crea una rutina editable «En casa».
- **Básicos obligatorios**: esterilla, silla y botellas siempre están activos; el selector permite
  buscar y filtrar el resto por categorías, y el generador usa equivalencias de material para ampliar
  las opciones compatibles.
- **Dibujos de material**: cada opción (silla, pesas, bandas, pelotas, electrodomésticos de ejercicio,
  etc.) tiene un dibujo vectorial propio en el selector y en el resumen; se genera en el dispositivo
  y no necesita imágenes externas ni conexión.
- **Ejercicios personalizados**: crea tus propios ejercicios con nombre, pasos, grupo muscular,
  material, nivel, intensidad y tipo de animación; edítalos o bórralos desde su detalle.
- **Editor de rutinas**: crear y editar rutinas con selección de ejercicios, series, repeticiones,
  segundos, descanso y reordenación; estimación automática de duración.
- Añadir ejercicios a rutinas propias y asignar rutinas a días concretos de la semana.

### Progreso
- Historial de sesiones con filtros, detalle y borrado.
- Gráfico de barras de los últimos 7 días, racha actual y mejor racha, cuadrícula de 28 días.
- Registro de peso, cintura, cadera y pecho con gráfico de evolución del peso.
- Objetivo semanal de sesiones, plan semanal y recordatorios diarios con notificación.
- **Metas medibles** de sesiones, minutos o calorías por semana/mes con barra de avance real.
- **Objetivo semanal de minutos** con indicador de progreso y comparativa semana anterior.
- **Hábitos** con marca diaria en una tira de 7 días y racha actual.
- **Récords personales** por ejercicio y registro de descansos con tiempo planeado/real.
- **Analítica local de series**: modelo `SetLog`, volumen por ejercicio y músculo, RPE medio y
  detección de estancamiento de peso en las últimas 4 semanas.
- **Nutrición offline**: comidas por día y tipo (desayuno, comida, cena o snack) con calorías y
  macronutrientes, objetivo calórico diario configurable y progreso real del día.
- **Retos offline**: retos de sesiones, minutos o calorías con fecha de inicio/fin y avance calculado
  a partir de las sesiones guardadas.
- **Logros locales**: pestaña específica con diez hitos calculados con datos reales de sesiones,
  rachas, puntos, series, mediciones, hábitos, nutrición y retos; sin servidores ni dependencias
  externas.
- **Mapa corporal**: pestaña de Estadísticas que muestra volumen y series por grupo muscular, zonas
  fuertes y zonas a desarrollar a partir de tus series guardadas.
- **Volumen semanal por músculo**: curva de las últimas 12 semanas para detectar qué zonas estás
  entrenando más o menos.
- **Sobrecarga progresiva local**: la ficha del ejercicio calcula el siguiente objetivo de peso,
  repeticiones o tiempo usando tus últimas series y el RPE; el reproductor reutiliza esa sugerencia.
- **Medidas corporales**: gráfico seleccionable de peso, cintura, cadera y pecho.
- **Fotos de progreso locales**: pestaña Fotos en Estadísticas con cámara o galería, vista
  (frente/perfil/espalda), nota opcional y comparador antes/después de dos imágenes.
- **Evolución por ejercicio**: curva de los últimos 180 días con el mejor valor diario de peso,
  repeticiones o duración según el ejercicio.
- Edición de nota, ánimo y esfuerzo desde el historial de sesiones.

### Ajustes
- Tema claro/oscuro/sistema, colores dinámicos de Android 12+ y 7 colores de acento.
- Estilo **Cyber HUD** (cyan/magenta/lila) basado en el sistema NeoPulse CyberFit, activo por
  defecto en nuevas instalaciones y seleccionable desde Ajustes. Los colores de tarjetas,
  ilustraciones y categorías se derivan del tema activo en lugar de usar tonos fijos.
- Descanso por defecto, cuenta atrás, inicio automático de la siguiente serie.
- Sonido, vibración y voz con botón de prueba; pantalla encendida y modo inmersivo.
- Perfil con peso, altura, edad, sexo y unidades métricas/imperiales.
- Recordatorios con hora, días de la semana, notificación de prueba y acceso a notificaciones del sistema.
- Acceso rápido en Inicio a la última rutina entrenada.
- **Exportar/importar copia de seguridad JSON** y borrado completo de datos.
- **Onboarding inicial de 6 pasos**: objetivo, nivel, peso/altura/edad, días y minutos semanales,
  color de acento, pantalla de inicio, tutorial, avisos de próximamente y resumen final.
- **Perfiles de sonido** suave/normal/intenso y estilos clásico/natural/electrónico.
- **Compatibilidad con Spotify**: activa la integración, escribe una búsqueda, un URI `spotify:` o
  un enlace de `open.spotify.com`, abre Spotify al empezar una sesión y prueba la conexión desde
  Ajustes.
- **Novedades de la aplicación**: aviso automático tras actualizar y acceso manual desde Ajustes al
  historial de cambios de la versión.
- **Recordatorio de hidratación** configurable en minutos con aviso de prueba.
- **Accesibilidad efectiva**: escala de fuente, alto contraste, botones grandes, una mano y
  reducción de movimiento; las animaciones y transiciones respetan estos ajustes.
- **Papelera y archivo**: restaura rutinas, plantillas y ejercicios borrados; archiva y restaura rutinas.
- **Notas personales por ejercicio** y etiquetas reutilizables en plantillas.
- Pantalla de **novedades** al actualizar y reprogramación de avisos tras conceder permisos.

## Requisitos

- JDK 17.
- Android SDK Platform 35 y Build-Tools 35.0.0.
- Gradle 8.9 (incluido el wrapper) o Android Studio.

## Compilar e instalar

```sh
export JAVA_HOME=/ruta/al/jdk-17
./gradlew :app:assembleDebug
```

El APK se genera en:

```
app/build/outputs/apk/debug/app-debug.apk
```

Instalación con adb:

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

También se puede abrir el proyecto en Android Studio y pulsar Run.

## Estructura

```
app/src/main/java/com/example/enforma/
├── MainActivity.kt                 # Activity + Application
├── EnFormaApp.kt                   # Navegación Compose y barra inferior
├── MainViewModel.kt                # Estado global y operaciones de datos
├── data/
│   ├── Models.kt                   # Modelos serializables y enums
│   ├── ExerciseCatalog.kt          # Catálogo de ejercicios
│   ├── RoutineCatalog.kt           # Rutinas predefinidas
│   ├── TemplateCatalog.kt          # Plantillas de rutinas
│   └── WorkoutRepository.kt        # Persistencia con DataStore Preferences
├── ui/
│   ├── theme/                      # Paletas, accesibilidad y tema Material 3
│   ├── components/                 # Tarjetas, diálogos, anillos, gestos, LevelCard, MuscleMap y figura animada
│   ├── home/                       # Pantalla de inicio
│   ├── train/                      # Hub de entrenamiento
│   ├── profile/                    # Perfil y datos corporales
│   ├── tutorial/                   # Tutorial interactivo
│   ├── calendar/                   # Calendario mensual/semanal y detalle de día
│   ├── routines/                   # Rutinas, plantillas y editores
│   ├── exercises/                  # Lista y detalle de ejercicios
│   ├── generator/                  # Generador local de protocolos de entrenamiento
│   ├── player/                     # ViewModels y pantallas de entrenamiento e intervalos
│   ├── progress/                   # Resumen, gráficos, historial y medidas
│   └── settings/                   # Ajustes, onboarding y novedades
└── util/                           # Formato, estadísticas, TrainingAnalytics, SymmetryFeatures, WorkoutGenerator, Achievements, ReleaseNotes, sonido, ShareManager, SpotifyManager y notificaciones
```

## Decisiones técnicas

- **Persistencia**: un único objeto `AppData` serializado con `kotlinx.serialization` dentro de
  DataStore Preferences. Facilita exportar/importar todo el estado como JSON (versión 6, con saneado
  de ajustes, importaciones de versiones anteriores y límite de tamaño de listas).
- **Temporizadores**: ViewModels con un bucle de 1 segundo en `viewModelScope`; el estado es
  `StateFlow`, por lo que sobrevive a cambios de configuración.
- **Sin dependencias gráficas externas**: la animación de los ejercicios se dibuja con `Canvas`
  y los gráficos con `Canvas` + composables.
- **Recordatorios**: `AlarmManager` + `BroadcastReceiver`, reprogramados al reiniciar el dispositivo.
- **Calorías**: fórmula MET × peso × horas × 1,05; valores orientativos, no diagnósticos.

## Limitaciones

- Las indicaciones de voz dependen de que el dispositivo tenga instalados datos de TTS en español.
- Las calorías son una estimación basada en tablas MET genéricas.
- La animación de los ejercicios es esquemática (figura de palitos), no una demostración real.
- El modo «Inicio automático» omite la cuenta atrás entre ejercicios; el descanso entre series
  se puede ampliar, acortar o saltar manualmente.
- Los avisos de hidratación usan alarmas inexactas: Android puede agrupar o retrasar intervalos
  inferiores a 15 minutos.
- Spotify abre la app y la búsqueda o enlace indicado; EnForma no garantiza la reproducción de una
  lista concreta ni controla Spotify sin el SDK oficial.
- Las fotos de progreso se guardan como archivos locales. La copia JSON incluye sus metadatos, pero
  no los archivos, por lo que no aparecen al restaurar la copia en otro dispositivo.
- Los puntos se otorgan al completar todos los grupos de un ejercicio; un mismo ejercicio solo
  puntúa una vez por sesión.
- La sugerencia de peso es una regla local simple (+2,5 kg o mantener según RPE), no un plan
  periodizado ni un sustituto de un entrenador.
- La nutrición es un registro manual: EnForma no consulta bases de datos de alimentos ni calcula
  calorías automáticamente a partir de códigos de barras o fotos.
- Los retos y logros se calculan solo con datos locales; no hay sincronización entre dispositivos.
