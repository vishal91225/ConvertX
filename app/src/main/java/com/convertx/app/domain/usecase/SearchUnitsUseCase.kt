package com.convertx.app.domain.usecase

import com.convertx.app.data.local.UnitRepository
import com.convertx.app.domain.model.UnitItem
import javax.inject.Inject

class SearchUnitsUseCase @Inject constructor(
    private val unitRepository: UnitRepository
) {
    operator fun invoke(query: String): List<UnitItem> =
        unitRepository.searchUnits(query)
}