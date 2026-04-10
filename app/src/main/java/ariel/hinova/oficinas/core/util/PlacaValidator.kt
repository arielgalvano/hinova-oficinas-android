package ariel.hinova.oficinas.core.util

object PlacaValidator {
    fun format(raw: String): String {
        val clean = raw
            .uppercase()
            .filter { it.isLetter() || it.isDigit() }
            .take(7)

        val result = StringBuilder()
        for ((i, char) in clean.withIndex()) {
            if (i == 3) result.append('-')
            result.append(char)
        }
        return result.toString()
    }

    fun validate(placa: String): Boolean {
        val p = placa.uppercase()
        val old = Regex("""^[A-Z]{3}-\d{4}$""")
        val new = Regex("""^[A-Z]{3}-\d[A-Z]\d{2}$""")
        return old.matches(p) || new.matches(p)
    }
}