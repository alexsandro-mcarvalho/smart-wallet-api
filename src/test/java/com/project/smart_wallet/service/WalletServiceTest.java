package com.project.smart_wallet.service;

import static com.project.smart_wallet.testDataBuilder.cache.AssetPriceCacheEntryBuilder.anAssetPriceCacheEntry;
import static com.project.smart_wallet.testDataBuilder.domain.AssetBuilder.anAsset;
import static com.project.smart_wallet.testDataBuilder.domain.HoldingBuilder.aHolding;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.project.smart_wallet.cache.AssetPriceCache;
import com.project.smart_wallet.cache.dto.AssetPriceCacheEntry;
import com.project.smart_wallet.domain.Asset;
import com.project.smart_wallet.domain.AssetType;
import com.project.smart_wallet.domain.Holding;
import com.project.smart_wallet.dto.response.BalanceResponse;
import com.project.smart_wallet.repository.HoldingRepository;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock
    private HoldingRepository holdingRepository;

    @Mock
    private UserService userService;

    @Mock
    private AssetPriceCache assetPriceCache;

    @InjectMocks
    private WalletService walletService;

    @Test
    @DisplayName("Should sum current values, invested amounts and profit when all asset prices are available")
    void shouldCalculateBalanceWhenAllAssetPricesAreAvailable() {
        Asset bitcoin = anAsset()
                .withName("Bitcoin")
                .withSymbol("BTC")
                .withAssetType(AssetType.CRYPTO_CURRENCY)
                .build();
        Asset stock = anAsset()
                .withName("Petrobras")
                .withSymbol("PETR4")
                .withAssetType(AssetType.STOCK)
                .build();
        Holding bitcoinHolding = aHolding()
                .withAsset(bitcoin)
                .withQuantity(new BigDecimal("1.50"))
                .withPrice(new BigDecimal("150.00"))
                .build();
        Holding stockHolding = aHolding()
                .withAsset(stock)
                .withQuantity(new BigDecimal("4"))
                .withPrice(new BigDecimal("80.00"))
                .build();
        AssetPriceCacheEntry bitcoinPrice = anAssetPriceCacheEntry()
                .withExternalId("bitcoin")
                .withPrice(new BigDecimal("120.00"))
                .build();
        AssetPriceCacheEntry stockPrice = anAssetPriceCacheEntry()
                .withExternalId("PETR4")
                .withPrice(new BigDecimal("15.00"))
                .build();
        when(userService.getAuthenticatedUserId()).thenReturn(42L);
        when(holdingRepository.findAllByUserId(42L)).thenReturn(List.of(bitcoinHolding, stockHolding));
        when(assetPriceCache.getAll(List.of("asset-price:CRYPTO_CURRENCY:bitcoin", "asset-price:STOCK:petr4")))
                .thenReturn(List.of(stockPrice, bitcoinPrice));

        BalanceResponse response = walletService.getBalance();

        assertEquals(new BigDecimal("240.00"), response.totalCurrentValue());
        assertEquals(new BigDecimal("230.00"), response.totalInvested());
        assertEquals(new BigDecimal("10.00"), response.profit());
    }

    @Test
    @DisplayName("Should use the invested amount for assets whose current prices are missing")
    void shouldUseInvestedAmountWhenSomeAssetPricesAreMissing() {
        Holding bitcoinHolding = aHolding()
                .withQuantity(new BigDecimal("2"))
                .withPrice(new BigDecimal("200.00"))
                .build();
        Holding ethereumHolding = aHolding()
                .withAsset(anAsset().withName("ethereum").withSymbol("ETH").build())
                .withQuantity(new BigDecimal("3"))
                .withPrice(new BigDecimal("150.00"))
                .build();
        AssetPriceCacheEntry bitcoinPrice =
                anAssetPriceCacheEntry().withPrice(new BigDecimal("120.00")).build();
        when(userService.getAuthenticatedUserId()).thenReturn(42L);
        when(holdingRepository.findAllByUserId(42L)).thenReturn(List.of(bitcoinHolding, ethereumHolding));
        when(assetPriceCache.getAll(
                        List.of("asset-price:CRYPTO_CURRENCY:bitcoin", "asset-price:CRYPTO_CURRENCY:ethereum")))
                .thenReturn(Arrays.asList(bitcoinPrice, null));

        BalanceResponse response = walletService.getBalance();

        assertEquals(new BigDecimal("390.00"), response.totalCurrentValue());
        assertEquals(new BigDecimal("350.00"), response.totalInvested());
        assertEquals(new BigDecimal("40.00"), response.profit());
    }

    @Test
    @DisplayName("Should return zero balance when the user has no holdings")
    void shouldReturnZeroBalanceWhenUserHasNoHoldings() {
        when(userService.getAuthenticatedUserId()).thenReturn(42L);
        when(holdingRepository.findAllByUserId(42L)).thenReturn(List.of());
        when(assetPriceCache.getAll(List.of())).thenReturn(List.of());

        BalanceResponse response = walletService.getBalance();

        assertEquals(new BigDecimal("0.00"), response.totalCurrentValue());
        assertEquals(new BigDecimal("0.00"), response.totalInvested());
        assertEquals(new BigDecimal("0.00"), response.profit());
    }

    @Test
    @DisplayName("Should round totals and negative profit only after summing all holdings")
    void shouldRoundTotalsAndNegativeProfitAfterSummingAllHoldings() {
        Holding bitcoinHolding = aHolding()
                .withQuantity(BigDecimal.ONE)
                .withPrice(new BigDecimal("10.0035"))
                .build();
        Holding ethereumHolding = aHolding()
                .withAsset(anAsset().withName("ethereum").withSymbol("ETH").build())
                .withQuantity(BigDecimal.ONE)
                .withPrice(new BigDecimal("10.0035"))
                .build();
        AssetPriceCacheEntry bitcoinPrice =
                anAssetPriceCacheEntry().withPrice(new BigDecimal("9.9965")).build();
        AssetPriceCacheEntry ethereumPrice = anAssetPriceCacheEntry()
                .withExternalId("ethereum")
                .withPrice(new BigDecimal("9.9965"))
                .build();
        when(userService.getAuthenticatedUserId()).thenReturn(42L);
        when(holdingRepository.findAllByUserId(42L)).thenReturn(List.of(bitcoinHolding, ethereumHolding));
        when(assetPriceCache.getAll(
                        List.of("asset-price:CRYPTO_CURRENCY:bitcoin", "asset-price:CRYPTO_CURRENCY:ethereum")))
                .thenReturn(List.of(bitcoinPrice, ethereumPrice));

        BalanceResponse response = walletService.getBalance();

        assertEquals(new BigDecimal("19.99"), response.totalCurrentValue());
        assertEquals(new BigDecimal("20.01"), response.totalInvested());
        assertEquals(new BigDecimal("-0.01"), response.profit());
    }
}
