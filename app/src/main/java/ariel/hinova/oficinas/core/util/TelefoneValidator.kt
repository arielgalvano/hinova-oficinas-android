package ariel.hinova.oficinas.core.util


object TelefoneValidator {
    fun format(raw: String): String {
        val digits = raw.filter { it.isDigit() }.take(11)
        val result = StringBuilder()

        for ((i, char) in digits.withIndex()) {
            when {
                i == 0                                    -> result.append('(')
                i == 2                                    -> result.append(") ")
                i == 7 && digits.length <= 10             -> result.append('-')
                i == 7 && digits.length == 11             -> result.append(' ')
                i == 11                                   -> result.append('-')
            }
            result.append(char)
        }
        return result.toString()
    }

    fun validate(tel: String): Boolean {
        val digits = tel.filter { it.isDigit() }
        return when (digits.length) {
            10   -> true
            11   -> digits[2] == '9'
            else -> false
        }
    }
}