package com.project.smart_wallet.service;

import com.project.smart_wallet.cache.AssetPriceCache;
import com.project.smart_wallet.domain.Asset;
import com.project.smart_wallet.domain.Holding;
import com.project.smart_wallet.domain.User;
import com.project.smart_wallet.dto.AssetPosition;
import com.project.smart_wallet.cache.dto.AssetPriceCacheEntry;
import com.project.smart_wallet.dto.response.BalanceResponse;
import com.project.smart_wallet.dto.response.HoldingResponse;
import com.project.smart_wallet.dto.response.PaginatedResponse;
import com.project.smart_wallet.mapper.HoldingMapper;
import com.project.smart_wallet.repository.TransactionRepository;
import com.project.smart_wallet.repository.HoldingRepository;
import com.project.smart_wallet.mapper.PageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.project.smart_wallet.cache.key.AssetPriceCacheKey.buildKey;

@Service
@RequiredArgsConstructor
public class WalletService {

    private static final int MONEY_SCALE = 2;

    private static final RoundingMode MONEY_ROUNDING = RoundingMode.HALF_EVEN;

    private final HoldingRepository holdingRepository;

    private final UserService userService;

    private final AssetPriceCache assetPriceCache;

    public BalanceResponse getBalance() {
        User user = userService.getAuthenticatedUser();

        List<Holding> holdings = holdingRepository.findAllByUserId(user.getId());
        Map<String, AssetPriceCacheEntry> assetPriceCacheEntries = getAssetPriceCacheEntry(holdings);

        BigDecimal totalCurrentValue = BigDecimal.ZERO;
        BigDecimal totalInvested = BigDecimal.ZERO;

        for (Holding holding : holdings) {

            AssetPriceCacheEntry assetPriceCacheEntry = assetPriceCacheEntries.get(getExternalId(holding.getAsset()));

            BigDecimal invested = holding.getQuantity().multiply(holding.getAveragePrice());
            totalInvested = totalInvested.add(invested);

            if (assetPriceCacheEntry != null) {
                BigDecimal currentValue = holding.getQuantity().multiply(assetPriceCacheEntry.price());
                totalCurrentValue = totalCurrentValue.add(currentValue);
            } else {
                // provisioriamente adiciona com fallback o valor investido no ativo
                totalCurrentValue = totalCurrentValue.add(invested);
            }
        }

        return new BalanceResponse(
                totalCurrentValue.setScale(MONEY_SCALE, MONEY_ROUNDING),
                totalInvested.setScale(MONEY_SCALE, MONEY_ROUNDING),
                totalCurrentValue.subtract(totalInvested).setScale(MONEY_SCALE, MONEY_ROUNDING)
        );
    }

    public PaginatedResponse<HoldingResponse> getHoldings(Pageable pageable, String query) {
        User user = userService.getAuthenticatedUser();

        Page<Holding> holdings = holdingRepository.searchByUserAndAsset(user, pageable, query);

        Map<String, AssetPriceCacheEntry> assetsCurrentPrice = getAssetPriceCacheEntry(holdings.getContent());

        Page<HoldingResponse> holdingResponse = holdings.map(holding -> {
            String externalId = getExternalId(holding.getAsset());
            AssetPriceCacheEntry assetPriceCacheEntry = assetsCurrentPrice.get(externalId);

            if (assetPriceCacheEntry == null) {
                return HoldingMapper.toResponse(holding);
            }

            return HoldingMapper.toResponse(
                    holding,
                    assetPriceCacheEntry,
                    holding.calculateProfit(assetPriceCacheEntry.price())
            );
        });

        return PageMapper.toResponse(holdingResponse);
    }

    private Map<String, AssetPriceCacheEntry> getAssetPriceCacheEntry(List<Holding> holdings) {
        List<String> cacheKeys = buildCacheKeys(holdings);

        return assetPriceCache.getAll(cacheKeys).stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(
                        AssetPriceCacheEntry::externalId,
                        Function.identity()
                ));
    }

    private static List<String> buildCacheKeys(List<Holding> holdings) {
        return holdings.stream()
                .map(holding -> buildKey(getExternalId(holding.getAsset()), holding.getAsset().getAssetType()))
                .toList();
    }

    private static String getExternalId(Asset asset) {
        return switch (asset.getAssetType()) {
            case CRYPTO_CURRENCY -> asset.getName().toLowerCase();
            case STOCK -> asset.getSymbol();
        };
    }
}
