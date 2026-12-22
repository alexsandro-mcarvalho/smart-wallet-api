package com.project.smart_wallet.client;

import static com.project.smart_wallet.client.mapper.BrapiStockMapper.toAssetResponse;

import com.project.smart_wallet.client.dto.AssetPriceLookUp;
import com.project.smart_wallet.client.dto.brapi.BrapiStockResponse;
import com.project.smart_wallet.domain.AssetType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BrapiStockClient implements AssetPriceProvider {

    private final RestClient restClient;

    public BrapiStockClient(@Qualifier("brapiRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public int getQuantityPerRequest() {
        return 1;
    }

    @Override
    public AssetType getAssetType() {
        return AssetType.STOCK;
    }

    @Override
    public Map<String, BigDecimal> getPricePerAsset(List<AssetPriceLookUp> assets) {

        String symbols = assets.stream().map(AssetPriceLookUp::assetSymbol).collect(Collectors.joining(","));

        BrapiStockResponse response = restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/stocks/quote")
                        .queryParam("symbols", symbols)
                        .build())
                .retrieve()
                .body(BrapiStockResponse.class);

        return toAssetResponse(response);
    }
}
