package com.convertx.app.presentation.screens.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.convertx.app.domain.model.HistoryItem
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

object CsvExporter {

    fun exportHistory(context: Context, history: List<HistoryItem>): Boolean {
        return try {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val fileName = "convertx_history_${System.currentTimeMillis()}.csv"
            val file = File(context.cacheDir, fileName)

            FileWriter(file).use { writer ->
                // Header
                writer.append("Date,Category,From Value,From Unit,To Value,To Unit\n")

                // Rows
                history.forEach { item ->
                    writer.append(
                        "${dateFormat.format(Date(item.timestamp))}," +
                                "${item.category.displayName}," +
                                "${item.fromValue}," +
                                "${item.fromUnitName} (${item.fromUnitSymbol})," +
                                "${item.toValue}," +
                                "${item.toUnitName} (${item.toUnitSymbol})\n"
                    )
                }
            }

            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "ConvertX History Export")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Export History"))
            true
        } catch (e: Exception) {
            false
        }
    }
}