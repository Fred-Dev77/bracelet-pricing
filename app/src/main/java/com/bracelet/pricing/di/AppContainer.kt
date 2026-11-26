package com.bracelet.pricing.di

import android.content.Context
import com.bracelet.pricing.data.local.AppDatabase
import com.bracelet.pricing.data.repository.AppPreferencesRepository
import com.bracelet.pricing.data.repository.BraceletRepository
import com.bracelet.pricing.data.repository.SharedPreferencesKeyValueStore
import com.bracelet.pricing.data.repository.StockRepository
import com.bracelet.pricing.domain.usecase.CalculatePricingUseCase
import com.bracelet.pricing.domain.usecase.CalculateSizingUseCase
import com.bracelet.pricing.domain.usecase.GetHistoryUseCase
import com.bracelet.pricing.domain.usecase.SaveAndDeductStockUseCase
import com.bracelet.pricing.domain.usecase.StockUseCases
import com.bracelet.pricing.security.AppLockController
import com.bracelet.pricing.ui.motion.MotionFrequencyTracker

/**
 * Dependency Injection container interface declaring application-wide singletons and use cases.
 */
interface AppContainer {
    val stockRepository: StockRepository
    val braceletRepository: BraceletRepository
    val appPreferencesRepository: AppPreferencesRepository
    val appLockController: AppLockController
    val motionFrequencyTracker: MotionFrequencyTracker
    val calculatePricingUseCase: CalculatePricingUseCase
    val calculateSizingUseCase: CalculateSizingUseCase
    val saveAndDeductStockUseCase: SaveAndDeductStockUseCase
    val getHistoryUseCase: GetHistoryUseCase
    val stockUseCases: StockUseCases
}

/**
 * Production implementation of [AppContainer] initializing Room database instances,
 * theme/security preferences, and domain use cases lazily.
 */
class DefaultAppContainer(private val context: Context) : AppContainer {

    private val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context)
    }

    override val stockRepository: StockRepository by lazy {
        StockRepository(database.stockDao())
    }

    override val braceletRepository: BraceletRepository by lazy {
        BraceletRepository(database.braceletHistoryDao(), database.stockDao(), stockRepository)
    }

    override val appPreferencesRepository: AppPreferencesRepository by lazy {
        AppPreferencesRepository(SharedPreferencesKeyValueStore(context))
    }

    override val appLockController: AppLockController by lazy {
        AppLockController(appPreferencesRepository)
    }

    override val motionFrequencyTracker: MotionFrequencyTracker by lazy {
        MotionFrequencyTracker()
    }

    override val calculatePricingUseCase: CalculatePricingUseCase by lazy {
        CalculatePricingUseCase()
    }

    override val calculateSizingUseCase: CalculateSizingUseCase by lazy {
        CalculateSizingUseCase()
    }

    override val saveAndDeductStockUseCase: SaveAndDeductStockUseCase by lazy {
        SaveAndDeductStockUseCase(braceletRepository)
    }

    override val getHistoryUseCase: GetHistoryUseCase by lazy {
        GetHistoryUseCase(braceletRepository)
    }

    override val stockUseCases: StockUseCases by lazy {
        StockUseCases(stockRepository)
    }
}
