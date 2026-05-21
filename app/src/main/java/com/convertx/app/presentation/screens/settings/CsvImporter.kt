package com.convertx.app.presentation.screens.settings

import android.content.Context
import android.net.Uri
import com.convertx.app.data.local.dao.HistoryDao
import com.convertx.app.data.local.entity.HistoryEntity
import com.convertx.app.domain.model.Category
import java.io.BufferedReader
import java.io.InputStreamReader

object CsvImporter {

    data class ImportResult(
        val successCount: Int,
        val failCount: Int,
        val errors: List<String>
    )

    suspend fun importFromCsv(
        context: Context,
        uri: Uri
    ): Pair<List<HistoryEntity>, ImportResult> {
        var successCount = 0
        var failCount = 0
        val errors = mutableListOf<String>()
        val list = mutableListOf<HistoryEntity>()

        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BufferedReader(InputStreamReader(stream)).use { reader ->
                    // Skip header
                    reader.readLine()

                    var line = reader.readLine()
                    var lineNum = 2

                    while (line != null) {
                        try {
                            val cols = line.split(",")
                            if (cols.size >= 6) {
                                val category = try {
                                    Category.valueOf(
                                        cols[1].trim().uppercase().replace(" ", "_")
                                    )
                                } catch (e: Exception) {
                                    Category.LENGTH
                                }

                                val entity = HistoryEntity(
                                    fromValue = cols[2].trim().toDouble(),
                                    fromUnit = cols[3].trim(),
                                    fromUnitName = cols[3].trim(),
                                    fromUnitSymbol = "",
                                    toValue = cols[4].trim().toDouble(),
                                    toUnit = cols[5].trim(),
                                    toUnitName = cols[5].trim(),
                                    toUnitSymbol = "",
                                    category = category.name
                                )
                                list.add(entity)
                                successCount++
                            }
                        } catch (e: Exception) {
                            failCount++
                            errors.add("Line $lineNum: ${e.message}")
                        }
                        line = reader.readLine()
                        lineNum++
                    }
                }
            }
        } catch (e: Exception) {
            errors.add("File error: ${e.message}")
        }
        return Pair(list, ImportResult(successCount, failCount, errors))
    }
}