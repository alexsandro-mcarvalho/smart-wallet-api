package com.project.smart_wallet.controller;

import static com.project.smart_wallet.testDataBuilder.dto.response.AssetSummaryResponseBuilder.anAssetSummaryResponse;
import static com.project.smart_wallet.testDataBuilder.dto.response.CreateAssetResponseBuilder.aCreateAssetResponse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.project.smart_wallet.config.WithWebMvcMocks;
import com.project.smart_wallet.dto.request.CreateAssetRequest;
import com.project.smart_wallet.dto.response.AssetSummaryResponse;
import com.project.smart_wallet.dto.response.CreateAssetResponse;
import com.project.smart_wallet.dto.response.PaginatedResponse;
import com.project.smart_wallet.service.AssetService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AssetController.class)
@WithMockUser
@WithWebMvcMocks
class AssetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AssetService assetService;

    @Test
    @DisplayName("createAsset should return 201 Created with the asset when the request is valid")
    void shouldReturnCreatedWithAssetWhenCreateAssetRequestIsValid() throws Exception {
        CreateAssetResponse response = aCreateAssetResponse().build();
        when(assetService.createAsset(any(CreateAssetRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/assets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "bitcoin",
                                    "assetType": "CRYPTO_CURRENCY",
                                    "symbol": "BTC",
                                    "logoUrl": "https://example.com/btc.png"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(response.id()))
                .andExpect(jsonPath("$.name").value(response.name()))
                .andExpect(jsonPath("$.assetType").value(response.assetType().name()))
                .andExpect(jsonPath("$.symbol").value(response.symbol()))
                .andExpect(jsonPath("$.logoUrl").value(response.logoUrl()))
                .andExpect(jsonPath("$.interestRate").value(response.interestRate()))
                .andExpect(jsonPath("$.interestRatePeriod").value(response.interestRatePeriod()))
                .andExpect(jsonPath("$.createdAt").value(response.createdAt().toString()));
    }

    @Test
    @DisplayName("createAsset should return 400 Bad Request when the request is invalid")
    void shouldReturnBadRequestWhenCreateAssetRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/assets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(assetService);
    }

    @Test
    @DisplayName("listAssets should return 200 OK with paginated assets when the query parameter is provided")
    void shouldReturnOkWithPaginatedAssetsWhenListAssetsQueryIsProvided() throws Exception {
        PageRequest pageable = PageRequest.of(0, 10, Sort.by("name"));
        AssetSummaryResponse asset = anAssetSummaryResponse().build();
        PaginatedResponse<AssetSummaryResponse> response =
                new PaginatedResponse<>(List.of(asset), 0, 10, 1L, 1, false, false);
        when(assetService.listTransactions(pageable, "bitcoin")).thenReturn(response);

        mockMvc.perform(get("/api/v1/assets").queryParam("query", "bitcoin"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                            "data": [
                                {
                                    "id": 1,
                                    "name": "bitcoin",
                                    "symbol": "BTC",
                                    "assetType": "CRYPTO_CURRENCY",
                                    "logoUrl": "https://example.com/btc.png"
                                }
                            ],
                            "currentPage": 0,
                            "pageSize": 10,
                            "totalItems": 1,
                            "totalPages": 1,
                            "hasNext": false,
                            "hasPrevious": false
                        }
                        """));
        verify(assetService).listTransactions(pageable, "bitcoin");
    }

    @Test
    @DisplayName("listAssets should return 200 OK with paginated assets when the query parameter is omitted")
    void shouldReturnOkWithPaginatedAssetsWhenListAssetsQueryIsOmitted() throws Exception {
        PageRequest pageable = PageRequest.of(0, 10, Sort.by("name"));
        List<AssetSummaryResponse> assets = List.of(anAssetSummaryResponse()
                .withId(1L)
                .withName("ethereum")
                .withSymbol("ETH")
                .withLogoUrl("https://example.com/eth.png")
                .build());
        PaginatedResponse<AssetSummaryResponse> response = new PaginatedResponse<>(assets, 0, 10, 2L, 1, false, false);
        when(assetService.listTransactions(pageable, "")).thenReturn(response);

        mockMvc.perform(get("/api/v1/assets"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                            "data": [
                                {
                                    "id": 1,
                                    "name": "ethereum",
                                    "symbol": "ETH",
                                    "assetType": "CRYPTO_CURRENCY",
                                    "logoUrl": "https://example.com/eth.png"
                                }
                            ],
                            "currentPage": 0,
                            "pageSize": 10,
                            "totalItems": 2,
                            "totalPages": 1,
                            "hasNext": false,
                            "hasPrevious": false
                        }
                        """));

        verify(assetService).listTransactions(pageable, "");
    }
}
