package com.project.smart_wallet.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record HoldingResponse(
        AssetSummaryResponse asset,
        BigDecimal quantity,
        BigDecimal averagePrice,
        BigDecimal currentPrice,
        BigDecimal profit,
        Instant updatedAt

) {
}
