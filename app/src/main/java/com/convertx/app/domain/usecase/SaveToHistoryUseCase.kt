package com.convertx.app.domain.usecase

import com.convertx.app.domain.model.HistoryItem
import com.convertx.app.domain.model.UnitItem
import com.convertx.app.domain.repository.HistoryRepository
import javax.inject.Inject

class SaveToHistoryUseCase @Inject constructor(
    private val repository: HistoryRepository
) {
    suspend operator fun invoke(
        fromValue: Double,
        fromUnit: UnitItem,
        toValue: Double,
        toUnit: UnitItem
    ) {
        val item = HistoryItem(
            fromValue = fromValue,
            fromUnit = fromUnit.id,
            fromUnitName = fromUnit.name,
            fromUnitSymbol = fromUnit.symbol,
            toValue = toValue,
            toUnit = toUnit.id,
            toUnitName = toUnit.name,
            toUnitSymbol = toUnit.symbol,
            category = fromUnit.category
        )
        repository.saveToHistory(item)
    }
}