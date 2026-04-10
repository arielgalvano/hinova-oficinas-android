package ariel.hinova.oficinas.core.util


object CpfValidator {

    fun isValid(cpf: String): Boolean {
        val digits = cpf.filter { it.isDigit() }

        if (digits.length != 11) return false

        if (digits.all { it == digits[0] }) return false

        return checkDigit(digits, 9) && checkDigit(digits, 10)
    }

    private fun checkDigit(digits: String, position: Int): Boolean {
        val sum = (0 until position).sumOf { i ->
            digits[i].digitToInt() * (position + 1 - i)
        }
        val remainder = (sum * 10) % 11
        val expected = if (remainder == 10) 0 else remainder
        return digits[position].digitToInt() == expected
    }

    fun format(input: String): String {
        val digits = input.filter { it.isDigit() }.take(11)
        return buildString {
            digits.forEachIndexed { i, c ->
                if (i == 3 || i == 6) append('.')
                if (i == 9) append('-')
                append(c)
            }
        }
    }
}