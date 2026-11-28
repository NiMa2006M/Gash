package com.example.gash.core.importing

data class SheetCell(val text: String, val isNumber: Boolean)

data class SheetRow(val number: Int, val cells: List<SheetCell?>) {
    fun cell(index: Int): SheetCell? = cells.getOrNull(index)
}
