# Testing guidelines
When creating or modifying tests, follow these rules:

- Use JUnit 6 and Mockito 5.
- Test one unit of behavior per test, with independent execution and deterministic results.
- Isolate external dependencies with Mockito.
- Organize each test in the **Arrange, Act, Assert** sequence, separating the stages with blank lines:
  - **Arrange:** prepare the data, the class under test, and the mock behavior required for the scenario.
  - **Act:** execute the operation under test.
  - **Assert:** verify the results, exceptions, or interactions relevant to the expected behavior.
- Do not write comments in tests, including comments labeling Arrange, Act, and Assert. Express intent through names and code organization.
- Annotate each test method with `@Test` and `@DisplayName` with a descriptive name.
- Use JUnit assertions to verify values and state.
- Use Mockito's `verify` just when an interaction with a dependency it is relevant to the test.
- Cover success scenarios, error conditions, and relevant business rule boundaries.
- Avoid tests that merely repeat the implementation without validating observable behavior.
- When arrange data objects like DTOs or entities, use the builder pattern if the builder does not exist yet create it in testDataBuilder folder
follow the pattern classNameBuilder example CreateAssetRequestBuilder, avoiding direct instantiation with constructors.
- When use Builder pattern, declare de properties relevant to the test even if they are the default values, to make the test more readable and explicit.

## Key Annotations

- @WithWebMvcMocks — Use to configure the test context for Spring MVC controllers

## Examples

### Unit Testing Pattern
Test business logic with mocked dependencies
```java
    @Test
    @DisplayName("Should create an asset when the assetRequest is valid")
    void shouldCreateAssetWhenAssetRequestIsValid() {

        CreateAssetRequest request = aCreateAssetRequest().withSymbol("btc").build();

        when(assetRepository.existsByNameAndSymbolAllIgnoringCase(anyString(), anyString()))
                .thenReturn(false);

        CreateAssetResponse response = assetService.createAsset(request);

        verify(assetRepository).save(any(Asset.class));

        assertEquals("BTC", response.symbol());
    }
```
### Controller Testing Pattern
Test controller endpoints with mocked service dependencies
```java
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
```
