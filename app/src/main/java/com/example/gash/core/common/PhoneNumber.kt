package com.example.gash.core.common


fun String.toNormalizedPhoneNumber(): String = buildString {
    for (ch in this@toNormalizedPhoneNumber.trim()) {
        when (ch) {
            in '\u0660'..'\u0669' -> append('0' + (ch - '\u0660'))
            in '\u06F0'..'\u06F9' -> append('0' + (ch - '\u06F0'))
            in '0'..'9' -> append(ch)
            '+' -> if (isEmpty()) append(ch)
            else -> Unit
        }
    }
}

fun String.isValidPhoneNumber(): Boolean = PHONE_REGEX.matches(this)

fun String.toAsciiDigits(): String = buildString {
    for (ch in this@toAsciiDigits) {
        when (ch) {
            in '\u0660'..'\u0669' -> append('0' + (ch - '\u0660'))
            in '\u06F0'..'\u06F9' -> append('0' + (ch - '\u06F0'))
            in '0'..'9' -> append(ch)
            else -> Unit
        }
    }
}

private val PHONE_REGEX = Regex("^\\+?[0-9]{10,15}$")