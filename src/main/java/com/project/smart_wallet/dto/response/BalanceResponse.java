package com.project.smart_wallet.dto.response;

import java.math.BigDecimal;

public record BalanceResponse(
        BigDecimal totalCurrentValue,
        BigDecimal totalInvested,
        BigDecimal profit
) {
}
