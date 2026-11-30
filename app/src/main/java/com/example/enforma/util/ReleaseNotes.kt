package com.example.enforma.util

const val CURRENT_APP_VERSION = "3.4"

data class ReleaseNote(
    val version: String,
    val title: String,
    val changes: List<String>,
)

val releaseNotes: List<ReleaseNote> = listOf(
    ReleaseNote(
        version = "3.4",
        title = "Novedades de EnForma 3.4",
        changes = listOf(
            "Dibujo propio para cada tipo de material: silla, pesas, esterilla, pelotas y mucho más.",
            "Las opciones y el material seleccionado muestran su dibujo en Inicio, onboarding y generador.",
            "Los dibujos se generan en el móvil y siguen funcionando sin conexión.",
        ),
    ),
    ReleaseNote(
        version = "3.3",
        title = "Novedades de EnForma 3.3",
        changes = listOf(
            "Más de 50 objetos del hogar disponibles como material, con búsqueda y categorías.",
            "Esterilla, silla y botellas siempre activos como básicos obligatorios.",
            "El generador y las recomendaciones aprovechan los objetos que tienes en casa.",
        ),
    ),
    ReleaseNote(
        version = "3.2",
        title = "Novedades de EnForma 3.2",
        changes = listOf(
            "Gestos de deslizamiento en onboarding y tutorial para avanzar o volver.",
            "Desliza el calendario para cambiar de mes o semana.",
            "Los gestos se desactivan automáticamente si activas «Reducir movimiento».",
        ),
    ),
    ReleaseNote(
        version = "3.1",
        title = "Novedades de EnForma 3.1",
        changes = listOf(
            "Colores de rutinas, plantillas y ejercicios unificados con el tema Cyber HUD.",
            "Rutinas, plantillas, ejercicios e historial siempre ordenados de forma consistente.",
            "Iconos y paneles de novedades simplificados para una interfaz más limpia.",
        ),
    ),
    ReleaseNote(
        version = "3.0",
        title = "Novedades de EnForma 3.0",
        changes = listOf(
            "Generador de 1000 entrenamientos con filtros por material y duración.",
            "Guarda cualquier protocolo generado como rutina editable desde Inicio.",
        ),
    ),
    ReleaseNote(
        version = "2.0",
        title = "Novedades de EnForma 2.0",
        changes = listOf(
            "Nuevo estilo Cyber HUD inspirado en NeoPulse: cyan, magenta y paneles de telemetría.",
            "Selecciona «Cyber» en Ajustes o disfrútalo por defecto en nuevas instalaciones.",
        ),
    ),
    ReleaseNote(
        version = "1.9",
        title = "Novedades de EnForma 1.9",
        changes = listOf(
            "Guía visual antes de tu primer entrenamiento, con consejos para empezar.",
        ),
    ),
    ReleaseNote(
        version = "1.8",
        title = "Novedades de EnForma 1.8",
        changes = listOf(
            "Estados vacíos e historial con imágenes del tipo de actividad que vas a empezar.",
        ),
    ),
    ReleaseNote(
        version = "1.7",
        title = "Novedades de EnForma 1.7",
        changes = listOf(
            "Tutorial y primer arranque con imágenes y diseño guiado más claro.",
            "Tarjeta visual al completar tu entrenamiento.",
        ),
    ),
    ReleaseNote(
        version = "1.6",
        title = "Novedades de EnForma 1.6",
        changes = listOf(
            "Comparte el resumen del entrenamiento con esfuerzo, estado de ánimo y nota.",
        ),
    ),
    ReleaseNote(
        version = "1.5",
        title = "Novedades de EnForma 1.5",
        changes = listOf(
            "Ilustraciones locales en Inicio, selector de ejercicios, rutinas y plantillas.",
            "Miniaturas por grupo muscular y categoría; sigue funcionando sin conexión.",
        ),
    ),
    ReleaseNote(
        version = "1.4",
        title = "Novedades de EnForma 1.4",
        changes = listOf(
            "El primer arranque pregunta qué material tienes en casa.",
            "Añade automáticamente ejercicios compatibles a favoritos y crea una rutina «En casa».",
        ),
    ),
    ReleaseNote(
        version = "1.3",
        title = "Novedades de EnForma 1.3",
        changes = listOf(
            "Sobrecarga progresiva local basada en tu RPE en la ficha de cada ejercicio.",
            "Gráfico de volumen semanal por músculo en Mapa corporal.",
            "Selector de peso, cintura, cadera y pecho en el gráfico de medidas.",
        ),
    ),
    ReleaseNote(
        version = "1.2",
        title = "Novedades de EnForma 1.2",
        changes = listOf(
            "Comparador antes/después de fotos de progreso.",
            "Curva de evolución por ejercicio con peso, repeticiones o duración de los últimos 180 días.",
        ),
    ),
    ReleaseNote(
        version = "1.1",
        title = "Novedades de EnForma 1.1",
        changes = listOf(
            "Ranking por ejercicio con nivel, XP y rango calculado con tus series.",
            "Plan personal generado en el móvil según objetivo, nivel y material disponible.",
            "Mapa corporal con zonas fuertes y zonas que necesitan más trabajo.",
            "Fotos de progreso guardadas solo en este dispositivo.",
            "Aviso de nuevos récords al completar una serie.",
            "Importación de datos de prueba de un año desde la página de descarga.",
            "Spotify: búsquedas y enlaces reales, con compatibilidad con Android 11 o superior.",
        ),
    ),
    ReleaseNote(
        version = "1.0",
        title = "EnForma 1.0",
        changes = listOf(
            "Entrenamientos guiados, calendario, progreso, ajustes y copias de seguridad.",
        ),
    ),
)

fun unseenReleaseNotes(lastSeenVersion: String): List<ReleaseNote> {
    val index = releaseNotes.indexOfFirst { it.version == lastSeenVersion }
    return if (index < 0) {
        releaseNotes.filter { it.version != "1.0" }.take(3)
    } else {
        releaseNotes.take(index).take(3)
    }
}
