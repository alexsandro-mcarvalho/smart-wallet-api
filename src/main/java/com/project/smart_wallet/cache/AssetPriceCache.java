package com.project.smart_wallet.cache;

import com.project.smart_wallet.cache.dto.AssetPriceCacheEntry;
import com.project.smart_wallet.domain.Holding;

import java.util.List;
import java.util.Map;

public interface AssetPriceCache {

    void saveAll(Map<String, AssetPriceCacheEntry> assets);

    AssetPriceCacheEntry get(String asset);

    List<AssetPriceCacheEntry> getAll(List<String> assets);
}
