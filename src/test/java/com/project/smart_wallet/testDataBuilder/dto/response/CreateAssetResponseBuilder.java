package com.project.smart_wallet.testDataBuilder.dto.response;

import static com.project.smart_wallet.domain.AssetType.CRYPTO_CURRENCY;

import com.project.smart_wallet.domain.AssetType;
import com.project.smart_wallet.domain.InterestRatePeriod;
import com.project.smart_wallet.dto.response.CreateAssetResponse;
import java.math.BigDecimal;
import java.time.Instant;

public class CreateAssetResponseBuilder {

    private Long id = 1L;
    private String name = "bitcoin";
    private AssetType assetType = CRYPTO_CURRENCY;
    private String symbol = "BTC";
    private String logoUrl = "https://example.com/btc.png";
    private BigDecimal interestRate = null;
    private InterestRatePeriod interestRatePeriod = null;
    private Instant createdAt = Instant.parse("2026-07-12T22:40:00Z");

    private CreateAssetResponseBuilder() {}

    public static CreateAssetResponseBuilder aCreateAssetResponse() {
        return new CreateAssetResponseBuilder();
    }

    public CreateAssetResponseBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public CreateAssetResponseBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public CreateAssetResponseBuilder withAssetType(AssetType assetType) {
        this.assetType = assetType;
        return this;
    }

    public CreateAssetResponseBuilder withSymbol(String symbol) {
        this.symbol = symbol;
        return this;
    }

    public CreateAssetResponseBuilder withLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
        return this;
    }

    public CreateAssetResponseBuilder withInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
        return this;
    }

    public CreateAssetResponseBuilder withInterestRatePeriod(InterestRatePeriod interestRatePeriod) {
        this.interestRatePeriod = interestRatePeriod;
        return this;
    }

    public CreateAssetResponseBuilder withCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public CreateAssetResponse build() {
        return new CreateAssetResponse(
                id, name, assetType, symbol, logoUrl, interestRate, interestRatePeriod, createdAt);
    }
}
