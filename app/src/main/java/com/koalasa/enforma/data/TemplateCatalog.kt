package com.koalasa.enforma.data

fun defaultRoutineTemplates(): List<RoutineTemplate> = routineCatalog.map { routine ->
    val equipmentTags = buildList {
        if (routine.exercises.all { it.exerciseId in setOf("sentadilla", "flexion_inclinada", "plancha") }) {
            add("Sin material")
        }
        add(routine.level.label())
        add(if (routine.durationMinutes <= 10) "Express" else if (routine.durationMinutes >= 20) "Completa" else "Media")
    }
    RoutineTemplate(
        id = "template-${routine.id}",
        name = routine.name,
        description = routine.description,
        category = routine.category,
        level = routine.level,
        durationMinutes = routine.durationMinutes,
        exercises = routine.exercises,
        tags = equipmentTags.distinct(),
        isCustom = false,
    )
}

val templateCatalog: List<RoutineTemplate> = defaultRoutineTemplates()

fun allTemplates(custom: List<RoutineTemplate> = emptyList()): List<RoutineTemplate> = custom + templateCatalog

fun templateById(id: String, custom: List<RoutineTemplate> = emptyList()): RoutineTemplate? =
    allTemplates(custom).find { it.id == id }
