package com.project.smart_wallet.testDataBuilder.dto.response;

import static com.project.smart_wallet.domain.AssetType.CRYPTO_CURRENCY;

import com.project.smart_wallet.domain.AssetType;
import com.project.smart_wallet.dto.response.AssetSummaryResponse;

public class AssetSummaryResponseBuilder {

    private Long id = 1L;
    private String name = "bitcoin";
    private String symbol = "BTC";
    private AssetType assetType = CRYPTO_CURRENCY;
    private String logoUrl = "https://example.com/btc.png";

    private AssetSummaryResponseBuilder() {}

    public static AssetSummaryResponseBuilder anAssetSummaryResponse() {
        return new AssetSummaryResponseBuilder();
    }

    public AssetSummaryResponseBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public AssetSummaryResponseBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public AssetSummaryResponseBuilder withSymbol(String symbol) {
        this.symbol = symbol;
        return this;
    }

    public AssetSummaryResponseBuilder withAssetType(AssetType assetType) {
        this.assetType = assetType;
        return this;
    }

    public AssetSummaryResponseBuilder withLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
        return this;
    }

    public AssetSummaryResponse build() {
        return new AssetSummaryResponse(id, name, symbol, assetType, logoUrl);
    }
}
