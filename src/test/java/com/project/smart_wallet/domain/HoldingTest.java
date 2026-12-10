package com.project.smart_wallet.domain;

import static com.project.smart_wallet.testDataBuilder.domain.HoldingBuilder.aHolding;
import static com.project.smart_wallet.testDataBuilder.domain.TransactionBuilder.aBuy;
import static com.project.smart_wallet.testDataBuilder.domain.TransactionBuilder.aSell;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.project.smart_wallet.exception.BusinessException;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HoldingTest {

    @DisplayName("Should throw BusinessException when initializing a holding with a sell transaction")
    @Test
    void shouldThrowWhenHoldingInitializedWithSellTransaction() {
        Transaction transaction = aSell().build();

        BusinessException exception = assertThrows(BusinessException.class, () -> new Holding(transaction));

        assertEquals("Saldo de ativo insuficiente", exception.getMessage());
    }

    @DisplayName("Should create a holding when initialized with a buy transaction")
    @Test
    void shouldCreateHoldingWhenInitializedWithBuyTransaction() {
        Transaction transaction = aBuy().withQuantity(new BigDecimal("4"))
                .withPrice(new BigDecimal("100"))
                .build();

        Holding holding = new Holding(transaction);

        assertEquals(transaction.getUser(), holding.getUser());
        assertEquals(transaction.getAsset(), holding.getAsset());
        assertEquals(new BigDecimal("4"), holding.getQuantity());
        assertEquals(new BigDecimal("25.00000000"), holding.getAveragePrice());
    }

    @DisplayName("Should round the initial average price to the nearest even digit at a midpoint")
    @ParameterizedTest(name = "Total price {0} should result in average price {1}")
    @CsvSource({"2.00000001, 1.00000000", "2.00000003, 1.00000002"})
    void shouldRoundInitialAveragePriceUsingHalfEven(BigDecimal price, BigDecimal expectedAveragePrice) {
        Transaction transaction =
                aBuy().withQuantity(new BigDecimal("2")).withPrice(price).build();

        Holding holding = new Holding(transaction);

        assertEquals(expectedAveragePrice, holding.getAveragePrice());
    }

    @DisplayName("Should throw a BusinessException when selling more assets than owned")
    @Test
    void shouldThrowWhenSellingMoreAssetsThanOwned() {
        Holding holding = aHolding()
                .withQuantity(new BigDecimal("10"))
                .withPrice(new BigDecimal("100"))
                .build();
        Transaction transaction = aSell().withQuantity(new BigDecimal("15")).build();

        BusinessException exception =
                assertThrows(BusinessException.class, () -> holding.applyTransaction(transaction));

        assertEquals("Saldo de ativo insuficiente", exception.getMessage());
        assertEquals(new BigDecimal("10"), holding.getQuantity());
        assertEquals(new BigDecimal("10.00000000"), holding.getAveragePrice());
    }

    @DisplayName("Should decrease quantity and preserve average price when selling part of a holding")
    @Test
    void shouldUpdateHoldingQuantityWhenSellingAsset() {
        Holding holding = aHolding()
                .withQuantity(new BigDecimal("15"))
                .withPrice(new BigDecimal("150"))
                .build();
        Transaction transaction = aSell().withQuantity(new BigDecimal("5"))
                .withPrice(new BigDecimal("100"))
                .build();

        holding.applyTransaction(transaction);

        assertEquals(new BigDecimal("10"), holding.getQuantity());
        assertEquals(new BigDecimal("10.00000000"), holding.getAveragePrice());
    }

    @DisplayName("Should update holding quantity and average price when buying an asset")
    @Test
    void shouldUpdateHoldingWhenBuyingAsset() {
        Holding holding = aHolding()
                .withPrice(new BigDecimal("10000"))
                .withQuantity(new BigDecimal("10"))
                .build();

        Transaction transaction = aBuy().withPrice(new BigDecimal("12500"))
                .withQuantity(new BigDecimal("5"))
                .build();

        holding.applyTransaction(transaction);

        assertEquals(new BigDecimal("15"), holding.getQuantity());
        assertEquals(new BigDecimal("1500.00000000"), holding.getAveragePrice());
    }

    @DisplayName("Should set quantity and average price to zero when selling all assets")
    @Test
    void shouldSetAveragePriceToZeroWhenSellingAllAssets() {
        Holding holding = aHolding().withQuantity(new BigDecimal("5")).build();
        Transaction transaction = aSell().withQuantity(new BigDecimal("5.00")).build();

        holding.applyTransaction(transaction);

        assertEquals(BigDecimal.ZERO, holding.getAveragePrice());
        assertEquals(0, BigDecimal.ZERO.compareTo(holding.getQuantity()));
    }

    @DisplayName("Should round the weighted average price to eight decimal places when buying assets")
    @Test
    void shouldRoundWeightedAveragePriceWhenBuyingAssets() {
        Holding holding = aHolding()
                .withQuantity(new BigDecimal("1"))
                .withPrice(new BigDecimal("1"))
                .build();
        Transaction transaction = aBuy().withQuantity(new BigDecimal("5"))
                .withPrice(new BigDecimal("1"))
                .build();

        holding.applyTransaction(transaction);

        assertEquals(new BigDecimal("6"), holding.getQuantity());
        assertEquals(new BigDecimal("0.33333333"), holding.getAveragePrice());
    }

    @DisplayName("Should round the updated average price to the nearest even digit at a midpoint")
    @ParameterizedTest(name = "Purchase price {0} should result in average price {1}")
    @CsvSource({"1.00000001, 1.00000000", "1.00000003, 1.00000002"})
    void shouldRoundUpdatedAveragePriceUsingHalfEven(BigDecimal price, BigDecimal expectedAveragePrice) {
        Holding holding = aHolding()
                .withQuantity(BigDecimal.ONE)
                .withPrice(BigDecimal.ONE)
                .build();
        Transaction transaction =
                aBuy().withQuantity(BigDecimal.ONE).withPrice(price).build();

        holding.applyTransaction(transaction);

        assertEquals(expectedAveragePrice, holding.getAveragePrice());
    }

    @DisplayName("Should calculate a new average price when buying after selling all assets")
    @Test
    void shouldCalculateNewAveragePriceWhenBuyingAfterSellingAllAssets() {
        Holding holding = aHolding().withQuantity(new BigDecimal("5")).build();
        holding.applyTransaction(aSell().withQuantity(new BigDecimal("5")).build());
        Transaction transaction = aBuy().withQuantity(new BigDecimal("2.5"))
                .withPrice(new BigDecimal("100"))
                .build();

        holding.applyTransaction(transaction);

        assertEquals(new BigDecimal("2.5"), holding.getQuantity());
        assertEquals(new BigDecimal("40.00000000"), holding.getAveragePrice());
    }

    @DisplayName("Should calculate profit based on the current unit price")
    @ParameterizedTest(name = "Current price {0} should result in profit {1}")
    @CsvSource({"50, 25", "30, -25", "40, 0"})
    void shouldCalculateProfitWhenCurrentPriceVaries(BigDecimal currentPrice, BigDecimal expectedProfit) {
        Holding holding = aHolding()
                .withQuantity(new BigDecimal("2.5"))
                .withPrice(new BigDecimal("100"))
                .build();

        BigDecimal profit = holding.calculateProfit(currentPrice);

        assertEquals(0, expectedProfit.compareTo(profit));
    }

    @DisplayName("Should return zero profit when all assets have been sold")
    @Test
    void shouldReturnZeroProfitWhenAllAssetsHaveBeenSold() {
        Holding holding = aHolding().withQuantity(new BigDecimal("5")).build();
        holding.applyTransaction(aSell().withQuantity(new BigDecimal("5")).build());
        BigDecimal currentPrice = new BigDecimal("100");

        BigDecimal profit = holding.calculateProfit(currentPrice);

        assertEquals(0, BigDecimal.ZERO.compareTo(profit));
    }
}
