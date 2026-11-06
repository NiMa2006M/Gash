package com.example.gash.core.rfid

object GaashCommands {
    const val END_CENSUS = "FPS;\n"

    const val SEND_FILE = "FEF;\n"

    const val DELETE_FILE = "FHS;\n"

    fun startCensus(asciiName: String): String =
        "FSS,${asciiName.filter { it.code in 32..126 && it != ';' }};\n"
}
