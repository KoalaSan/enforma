package com.example.enforma.data

val REQUIRED_HOME_EQUIPMENT: List<Equipment> = listOf(
    Equipment.ESTERILLA,
    Equipment.SILLA,
    Equipment.BOTELLAS,
)

fun normalizeHomeEquipment(equipment: Collection<Equipment>): List<Equipment> =
    (REQUIRED_HOME_EQUIPMENT + equipment.filterNot { it == Equipment.NINGUNO }).distinct()

fun toggleHomeEquipment(current: Collection<Equipment>, item: Equipment): List<Equipment> {
    if (item == Equipment.NINGUNO) return REQUIRED_HOME_EQUIPMENT
    if (item.isRequired) return normalizeHomeEquipment(current)
    val selected = current.filterNot { it == Equipment.NINGUNO }.toSet()
    return normalizeHomeEquipment(if (item in selected) selected - item else selected + item)
}

private val equipmentAliases: Map<Equipment, Set<Equipment>> = mapOf(
    Equipment.NINGUNO to setOf(Equipment.NINGUNO),
    Equipment.ESTERILLA to setOf(Equipment.ESTERILLA),
    Equipment.SILLA to setOf(Equipment.SILLA),
    Equipment.BOTELLAS to setOf(Equipment.BOTELLAS, Equipment.BARRA),
    Equipment.BANDA to setOf(Equipment.BANDA),
    Equipment.BARRA to setOf(Equipment.BARRA, Equipment.BOTELLAS),
    Equipment.COJIN to setOf(Equipment.ESTERILLA),
    Equipment.ALMOHADA to setOf(Equipment.ESTERILLA),
    Equipment.TOALLA to setOf(Equipment.ESTERILLA),
    Equipment.SABANA to setOf(Equipment.ESTERILLA),
    Equipment.MOCHILA to setOf(Equipment.BOTELLAS),
    Equipment.LIBROS to setOf(Equipment.BOTELLAS),
    Equipment.BIDON to setOf(Equipment.BOTELLAS, Equipment.BARRA),
    Equipment.GARRAFA to setOf(Equipment.BOTELLAS, Equipment.BARRA),
    Equipment.CUBO to setOf(Equipment.BOTELLAS),
    Equipment.BALDE to setOf(Equipment.BOTELLAS),
    Equipment.BOLSA to setOf(Equipment.BOTELLAS),
    Equipment.MALETIN to setOf(Equipment.BOTELLAS),
    Equipment.ALFOMBRA to setOf(Equipment.ESTERILLA),
    Equipment.SILLON to setOf(Equipment.SILLA),
    Equipment.TABURETE to setOf(Equipment.SILLA),
    Equipment.BANCO to setOf(Equipment.SILLA),
    Equipment.MESA to setOf(Equipment.SILLA),
    Equipment.SOFA to setOf(Equipment.SILLA),
    Equipment.ESCALERA to setOf(Equipment.SILLA),
    Equipment.STEP to setOf(Equipment.SILLA),
    Equipment.BARANDILLA to setOf(Equipment.SILLA),
    Equipment.PUERTA to setOf(Equipment.BANDA),
    Equipment.PARED to setOf(Equipment.NINGUNO),
    Equipment.CINCHA to setOf(Equipment.BANDA),
    Equipment.CUERDA to setOf(Equipment.NINGUNO),
    Equipment.CORDEL to setOf(Equipment.BANDA),
    Equipment.GOMA to setOf(Equipment.BANDA),
    Equipment.BANDA_CIRCULAR to setOf(Equipment.BANDA),
    Equipment.RESISTENCIA_TUBO to setOf(Equipment.BANDA),
    Equipment.EXPANDER to setOf(Equipment.BANDA),
    Equipment.CINCHA_TOBILLO to setOf(Equipment.BANDA),
    Equipment.PESAS_TOBILLO to setOf(Equipment.BARRA),
    Equipment.PESAS_MUNECA to setOf(Equipment.BARRA),
    Equipment.CHALECO_PESAS to setOf(Equipment.BARRA, Equipment.BOTELLAS),
    Equipment.CINTURON_PESAS to setOf(Equipment.BARRA, Equipment.BOTELLAS),
    Equipment.MANCUERNA to setOf(Equipment.BARRA, Equipment.BOTELLAS),
    Equipment.PESA_RUSA to setOf(Equipment.BARRA, Equipment.BOTELLAS),
    Equipment.KETTLEBELL to setOf(Equipment.BARRA, Equipment.BOTELLAS),
    Equipment.DISCO to setOf(Equipment.BARRA, Equipment.BOTELLAS),
    Equipment.BARRA_PARED to setOf(Equipment.BANDA),
    Equipment.SACO_ARENA to setOf(Equipment.BOTELLAS),
    Equipment.LADRILLOS to setOf(Equipment.BOTELLAS),
    Equipment.PIEDRAS to setOf(Equipment.BOTELLAS),
    Equipment.PELOTA to setOf(Equipment.ESTERILLA),
    Equipment.BALON to setOf(Equipment.ESTERILLA),
    Equipment.PELOTA_TENIS to setOf(Equipment.ESTERILLA),
    Equipment.PELOTA_PILATES to setOf(Equipment.ESTERILLA),
    Equipment.RODILLO to setOf(Equipment.ESTERILLA),
    Equipment.FOAM_ROLLER to setOf(Equipment.ESTERILLA),
    Equipment.BLOQUE_YOGA to setOf(Equipment.ESTERILLA),
    Equipment.BICICLETA to setOf(Equipment.NINGUNO),
    Equipment.CINTA_CORRER to setOf(Equipment.NINGUNO),
    Equipment.ELIPTICA to setOf(Equipment.NINGUNO),
    Equipment.REMO_MAQUINA to setOf(Equipment.BANDA),
    Equipment.MOVIL to setOf(Equipment.NINGUNO),
    Equipment.RELOJ to setOf(Equipment.NINGUNO),
    Equipment.TABLET to setOf(Equipment.NINGUNO),
    Equipment.BALANZA to setOf(Equipment.NINGUNO),
    Equipment.ALTAVOZ to setOf(Equipment.NINGUNO),
)

fun supportsExerciseEquipment(selected: Collection<Equipment>, required: Equipment): Boolean {
    if (required == Equipment.NINGUNO) return true
    return selected.any { item -> item == required || equipmentAliases[item].orEmpty().contains(required) }
}
