package com.project.smart_wallet.testDataBuilder.cache;

import com.project.smart_wallet.cache.dto.AssetPriceCacheEntry;
import java.math.BigDecimal;
import java.time.Instant;

public class AssetPriceCacheEntryBuilder {

    private String externalId = "bitcoin";
    private BigDecimal price = new BigDecimal("100.00");
    private Instant updatedAt = Instant.parse("2026-07-12T22:40:00Z");

    private AssetPriceCacheEntryBuilder() {}

    public static AssetPriceCacheEntryBuilder anAssetPriceCacheEntry() {
        return new AssetPriceCacheEntryBuilder();
    }

    public AssetPriceCacheEntryBuilder withExternalId(String externalId) {
        this.externalId = externalId;
        return this;
    }

    public AssetPriceCacheEntryBuilder withPrice(BigDecimal price) {
        this.price = price;
        return this;
    }

    public AssetPriceCacheEntryBuilder withUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public AssetPriceCacheEntry build() {
        return new AssetPriceCacheEntry(externalId, price, updatedAt);
    }
}
