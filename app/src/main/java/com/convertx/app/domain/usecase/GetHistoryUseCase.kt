package com.convertx.app.domain.usecase

import com.convertx.app.domain.model.HistoryItem
import com.convertx.app.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetHistoryUseCase @Inject constructor(
    private val repository: HistoryRepository
) {
    operator fun invoke(isPro: Boolean): Flow<List<HistoryItem>> =
        if (isPro) repository.getAllHistory()
        else repository.getLimitedHistory(50)
}