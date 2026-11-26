package com.project.smart_wallet.mapper;

import com.project.smart_wallet.domain.Holding;
import com.project.smart_wallet.cache.dto.AssetPriceCacheEntry;
import com.project.smart_wallet.dto.response.HoldingResponse;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HoldingMapper {

    public static HoldingResponse toResponse(Holding entity, AssetPriceCacheEntry assetPrice, BigDecimal profit) {
        return new HoldingResponse(
                AssetSummaryMapper.toResponse(entity.getAsset()),
                entity.getQuantity(),
                entity.getAveragePrice().setScale(2, RoundingMode.HALF_EVEN),
                assetPrice.price().setScale(2, RoundingMode.HALF_EVEN),
                profit.setScale(2, RoundingMode.HALF_EVEN),
                assetPrice.updatedAt()
        );
    }

    public static HoldingResponse toResponse(Holding entity) {
        return new HoldingResponse(
                AssetSummaryMapper.toResponse(entity.getAsset()),
                entity.getQuantity(),
                entity.getAveragePrice().setScale(2, RoundingMode.HALF_EVEN),
                null,
                null,
                null
        );
    }
}
