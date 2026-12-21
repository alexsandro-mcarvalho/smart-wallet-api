package com.project.smart_wallet.client;

import com.project.smart_wallet.client.dto.AssetPriceLookUp;
import com.project.smart_wallet.domain.AssetType;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.project.smart_wallet.client.mapper.CoingeckoMapper.toAssetResponse;

@Component
public class CoingeckoCryptoClient implements AssetPriceProvider {

    private static final String CURRENCY = "brl";

    private final RestClient restClient;

    public CoingeckoCryptoClient(@Qualifier("coingeckoRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public int getQuantityPerRequest() {
        return 10;
    }

    @Override
    public AssetType getAssetType() {
        return AssetType.CRYPTO_CURRENCY;
    }

    @Override
    public Map<String, BigDecimal> getPricePerAsset(List<AssetPriceLookUp> assets) {

        String ids = assets.stream().map(AssetPriceLookUp::assetName).collect(Collectors.joining(","));

        Map<String, Map<String, BigDecimal>> response = restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/simple/price")
                        .queryParam("ids", ids)
                        .queryParam("vs_currencies", CURRENCY)
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        return toAssetResponse(response, CURRENCY);
    }
}
