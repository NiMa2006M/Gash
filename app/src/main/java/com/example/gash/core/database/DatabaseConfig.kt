package com.example.gash.core.database

const val DATABASE_NAME = "gash.db"

const val DATABASE_VERSION = 12

const val DATABASE_BASELINE_VERSION = 9

val LEGACY_DEV_VERSIONS: IntArray = IntArray(DATABASE_BASELINE_VERSION - 1) { it + 1 }