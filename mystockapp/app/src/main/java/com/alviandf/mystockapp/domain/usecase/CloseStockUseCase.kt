package com.alviandf.mystockapp.domain.usecase

import com.alviandf.mystockapp.domain.repository.StockRepository

class CloseStockUseCase(private val repo: StockRepository) {
    operator fun invoke() = repo.close()
}