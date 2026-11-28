package com.example.gash.domain.repository

import com.example.gash.domain.model.ParsedWeighingSheet

interface WeighingImportFileReader {
    suspend fun read(uri: String): ParsedWeighingSheet
}
