package com.northfield.smokecurve.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.smokecurve.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ProProduct(
    val productId: String,
    val productType: String,
    val fallbackPrice: String,
) {
    MONTHLY(
        productId = "smokecurve_pro_monthly",
        productType = BillingClient.ProductType.SUBS,
        fallbackPrice = "$3.99/mo",
    ),
    YEARLY(
        productId = "smokecurve_pro_yearly",
        productType = BillingClient.ProductType.SUBS,
        fallbackPrice = "$24.99/yr",
    ),
    LIFETIME(
        productId = "smokecurve_pro_lifetime",
        productType = BillingClient.ProductType.INAPP,
        fallbackPrice = "$49.99",
    ),
}

data class BillingState(
    val isConnected: Boolean = false,
    val hasActiveSub: Boolean = false,
    val hasLifetime: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val debugPreviewEnabled: Boolean = false,
    val productPrices: Map<String, String> = ProProduct.entries.associate {
        it.productId to it.fallbackPrice
    },
    val statusMessage: String? = null,
) {
    val isProUnlocked: Boolean
        get() = hasActiveSub || hasLifetime || (BuildConfig.DEBUG && debugPreviewEnabled)
}

class BillingRepository(context: Context) : PurchasesUpdatedListener {

    private val _billingState = MutableStateFlow(BillingState())
    val billingState: StateFlow<BillingState> = _billingState.asStateFlow()

    private val productDetailsCache = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            queryCatalogAndPurchases()
            return
        }
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    val ok = result.responseCode == BillingClient.BillingResponseCode.OK
                    _billingState.update { it.copy(isConnected = ok) }
                    if (ok) {
                        queryCatalogAndPurchases()
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _billingState.update { it.copy(isConnected = false) }
                }
            },
        )
    }

    fun reconcileOnResume() {
        if (billingClient.isReady) {
            queryActivePurchases()
        } else {
            startConnection()
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            startConnection()
            _billingState.update {
                it.copy(statusMessage = "Connecting to Google Play to restore purchases...")
            }
            return
        }
        queryActivePurchases(userInitiated = true)
    }

    fun setDebugPreviewEnabled(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        _billingState.update { it.copy(debugPreviewEnabled = enabled) }
    }

    fun launchPurchase(activity: Activity, product: ProProduct) {
        if (!billingClient.isReady) {
            startConnection()
            _billingState.update {
                it.copy(statusMessage = "Play Store unavailable offline. Retry when connected.")
            }
            return
        }
        val details = productDetailsCache[product.productId]
        if (details == null) {
            queryCatalogAndPurchases()
            _billingState.update {
                it.copy(statusMessage = "Fetching Play Store offer details for ${product.productId}...")
            }
            return
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (product.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productParamsBuilder.setOfferToken(offerToken)
            }
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        val launchResult = billingClient.launchBillingFlow(activity, flowParams)
        if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
            _billingState.update {
                it.copy(statusMessage = "Purchase canceled or unavailable (${launchResult.responseCode}).")
            }
        }
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    handlePurchases(purchases, isSub = false, updateBoth = true)
                    queryActivePurchases()
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _billingState.update { it.copy(statusMessage = "Purchase canceled.") }
            }
            else -> {
                _billingState.update {
                    it.copy(statusMessage = "Play Billing status: ${billingResult.debugMessage}")
                }
            }
        }
    }

    private fun queryCatalogAndPurchases() {
        queryCatalogForType(
            BillingClient.ProductType.SUBS,
            listOf(ProProduct.MONTHLY.productId, ProProduct.YEARLY.productId),
        )
        queryCatalogForType(
            BillingClient.ProductType.INAPP,
            listOf(ProProduct.LIFETIME.productId),
        )
        queryActivePurchases()
    }

    private fun queryCatalogForType(productType: String, ids: List<String>) {
        val products = ids.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()

        billingClient.queryProductDetailsAsync(params) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val updatedPrices = _billingState.value.productPrices.toMutableMap()
                detailsResult.productDetailsList.forEach { details ->
                    productDetailsCache[details.productId] = details
                    val price = if (productType == BillingClient.ProductType.SUBS) {
                        details.subscriptionOfferDetails
                            ?.firstOrNull()
                            ?.pricingPhases
                            ?.pricingPhaseList
                            ?.firstOrNull()
                            ?.formattedPrice
                    } else {
                        details.oneTimePurchaseOfferDetails?.formattedPrice
                    }
                    if (!price.isNullOrBlank()) {
                        updatedPrices[details.productId] = price
                    }
                }
                _billingState.update { it.copy(productPrices = updatedPrices) }
            }
        }
    }

    private fun queryActivePurchases(userInitiated: Boolean = false) {
        val pendingQueries = java.util.concurrent.atomic.AtomicInteger(2)
        val finishUserQuery = {
            if (userInitiated && pendingQueries.decrementAndGet() == 0) {
                val unlocked = _billingState.value.isProUnlocked
                _billingState.update {
                    it.copy(
                        statusMessage = if (unlocked) {
                            "Pro entitlement restored."
                        } else {
                            "No active Play purchases found for this account."
                        },
                    )
                }
            }
        }

        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        billingClient.queryPurchasesAsync(subsParams) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                handlePurchases(purchases, isSub = true, updateBoth = false)
            }
            finishUserQuery()
        }

        val inappParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        billingClient.queryPurchasesAsync(inappParams) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                handlePurchases(purchases, isSub = false, updateBoth = false)
            }
            finishUserQuery()
        }
    }

    private data class ParsedPurchaseSummary(
        val foundPurchased: Boolean,
        val foundPending: Boolean,
        val foundSub: Boolean,
        val foundLifetime: Boolean,
    )

    private fun handlePurchases(
        purchases: List<Purchase>,
        isSub: Boolean,
        updateBoth: Boolean,
    ) {
        val summary = summarizePurchases(purchases)
        _billingState.update { current ->
            when {
                updateBoth -> current.copy(
                    hasActiveSub = current.hasActiveSub || summary.foundSub,
                    hasLifetime = current.hasLifetime || summary.foundLifetime,
                    hasPendingPurchase = summary.foundPending,
                )
                isSub -> current.copy(
                    hasActiveSub = summary.foundSub && summary.foundPurchased,
                    hasPendingPurchase = current.hasPendingPurchase || summary.foundPending,
                )
                else -> current.copy(
                    hasLifetime = summary.foundLifetime && summary.foundPurchased,
                    hasPendingPurchase = current.hasPendingPurchase || summary.foundPending,
                )
            }
        }
    }

    private fun summarizePurchases(purchases: List<Purchase>): ParsedPurchaseSummary {
        var foundPurchased = false
        var foundPending = false
        var foundSub = false
        var foundLifetime = false

        purchases.forEach { purchase ->
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                foundPurchased = true
                if (isSubscriptionPurchase(purchase)) foundSub = true
                if (purchase.products.contains(ProProduct.LIFETIME.productId)) foundLifetime = true
                acknowledgeIfNeeded(purchase)
            } else if (purchase.purchaseState == Purchase.PurchaseState.PENDING) {
                foundPending = true
            }
        }
        return ParsedPurchaseSummary(foundPurchased, foundPending, foundSub, foundLifetime)
    }

    private fun isSubscriptionPurchase(purchase: Purchase): Boolean {
        return purchase.products.any {
            it == ProProduct.MONTHLY.productId || it == ProProduct.YEARLY.productId
        }
    }

    private fun acknowledgeIfNeeded(purchase: Purchase) {
        if (purchase.isAcknowledged) return
        val ack = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient.acknowledgePurchase(ack) { }
    }
}
