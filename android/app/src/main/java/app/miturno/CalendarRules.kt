package app.miturno

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Literal translation of the supplied web calendar. Holidays are NOT extrapolated. */
object CalendarRules {
    val holidays =
        setOf(
            "2026-02-02",
            "2026-03-16",
            "2026-05-01",
            "2026-05-05",
            "2026-09-16",
            "2026-11-02",
            "2026-11-16",
            "2026-12-25",
        )
    private val day = "CCBBDDDAACCBBBDDAACCCBBDDAAA"
    private val night = "DDAACCCBBDDAAACCBBDDDAACCBBB"
    private val guard = "AACCBBBDDAACCCBBDDAAACCBBDDD"
    private val pattern = intArrayOf(1, 1, 0, 0, 1, 1, 1, 0, 0, 1, 1, 0, 0, 0)

    fun status(date: LocalDate, team: String): String {
        val i = Math.floorMod(ChronoUnit.DAYS.between(LocalDate.of(2025, 12, 16), date), 28).toInt()
        return when (team.first()) {
            day[i] -> "dia"
            night[i] -> "noche"
            guard[i] -> "guardia"
            else -> "descanso"
        }
    }

    fun delta223(date: LocalDate) = ChronoUnit.DAYS.between(LocalDate.of(2026, 1, 5), date)

    // Fuente única para la rotación 2027 y las coincidencias del Calendario 1.
    // 1 = A/B trabaja, por tanto C/D descansa. Las demás fechas conservan el cálculo original.
    private val patternAB2027 = intArrayOf(1, 0, 0, 1, 1, 0, 0, 0, 1, 1, 0, 0, 1, 1)

    fun restCD(date: LocalDate): Boolean {
        if (date.year == 2027) {
            val days = ChronoUnit.DAYS.between(LocalDate.of(2027, 1, 1), date)
            return patternAB2027[Math.floorMod(days, 14L).toInt()] == 1
        }
        return pattern[Math.floorMod(delta223(date), 14).toInt()] == 1
    }

    // Los turnos A/B y C/D y los marcadores leen el mismo resultado en cada fecha.
    fun work223(date: LocalDate, group: String) =
        if (group == "AB") restCD(date) else !restCD(date)

    fun change223(date: LocalDate): Boolean {
        if (date.year == 2027) {
            val days = ChronoUnit.DAYS.between(LocalDate.of(2027, 2, 1), date)
            return days >= 0 && (days % 56L == 0L || days % 56L == 2L)
        }
        return delta223(date) % 56L == 0L
    }

    fun holiday(date: LocalDate) = date.toString() in holidays

    fun label(type: String) =
        when (type) {
            "dia" -> "Turno día"
            "noche" -> "Turno noche"
            "guardia" -> "Guardia"
            "vacaciones" -> "Vacaciones"
            "trabajo" -> "Trabajo"
            else -> "Descanso"
        }

    fun hours(type: String) =
        when (type) {
            "dia" -> "08:00 – 20:00"
            "noche" -> "20:00 – 08:00"
            "guardia" -> "Disponible todo el día"
            "vacaciones" -> "Día no laborable"
            else -> "Día libre"
        }

    fun extraTotal(guards: Map<String, String>, fractions: Map<String, Double>) =
        guards.values.count { it == "trabaja_dia" || it == "trabaja_noche" } * 12.0 +
            fractions.values.sum()
}
