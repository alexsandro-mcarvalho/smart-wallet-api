package com.project.smart_wallet.dto.response;

import java.math.BigDecimal;

public record HoldingResponse(
        AssetSummaryResponse asset,
        BigDecimal quantity,
        BigDecimal averagePrice,
        BigDecimal currentPrice
) {
}
