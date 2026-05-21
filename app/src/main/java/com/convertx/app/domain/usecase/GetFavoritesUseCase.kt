package com.convertx.app.domain.usecase

import com.convertx.app.domain.model.FavoriteItem
import com.convertx.app.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFavoritesUseCase @Inject constructor(
    private val repository: FavoriteRepository
) {
    operator fun invoke(): Flow<List<FavoriteItem>> =
        repository.getAllFavorites()
}