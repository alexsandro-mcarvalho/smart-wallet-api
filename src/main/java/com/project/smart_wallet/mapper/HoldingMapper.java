package com.project.smart_wallet.mapper;

import com.project.smart_wallet.cache.dto.AssetPriceCacheEntry;
import com.project.smart_wallet.domain.Holding;
import com.project.smart_wallet.dto.response.HoldingResponse;
import com.project.smart_wallet.utils.MoneyUtils;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HoldingMapper {

    public static HoldingResponse toResponse(Holding entity, AssetPriceCacheEntry assetPrice, BigDecimal profit) {
        return new HoldingResponse(
                AssetSummaryMapper.toResponse(entity.getAsset()),
                entity.getQuantity(),
                MoneyUtils.round(entity.getAveragePrice()),
                MoneyUtils.round(assetPrice.price()),
                MoneyUtils.round(profit),
                assetPrice.updatedAt()
        );
    }

    public static HoldingResponse toResponse(Holding entity) {
        return new HoldingResponse(
                AssetSummaryMapper.toResponse(entity.getAsset()),
                entity.getQuantity(),
                MoneyUtils.round(entity.getAveragePrice()),
                null,
                null,
                null
        );
    }
}
