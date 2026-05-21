package com.convertx.app.domain.usecase

import com.convertx.app.domain.model.FavoriteItem
import com.convertx.app.domain.model.UnitItem
import com.convertx.app.domain.repository.FavoriteRepository
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: FavoriteRepository
) {
    suspend operator fun invoke(
        fromUnit: UnitItem,
        toUnit: UnitItem,
        fromValue: Double = 0.0,
        toValue: Double = 0.0
    ): Boolean {
        val id = "${fromUnit.id}_${toUnit.id}_${fromUnit.category.name}"
        return if (repository.isFavorite(id)) {
            repository.removeFavorite(id)
            false
        } else {
            repository.addFavorite(
                FavoriteItem(
                    id = id,
                    fromUnit = fromUnit.id,
                    toUnit = toUnit.id,
                    category = fromUnit.category,
                    lastFromValue = fromValue,
                    lastToValue = toValue
                )
            )
            true
        }
    }
}