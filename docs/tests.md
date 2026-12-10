# Testing guidelines
Follow this specification when writing tests.

## Unit tests

When creating or modifying unit tests, follow these rules:

- Use JUnit 6 and Mockito 5.
- Place tests in `src/test/java/com/project/smart_wallet/`, mirroring the package of the class under test, and name each test class with the `Test` suffix.
- Test one unit of behavior per test, with independent execution and deterministic results.
- Isolate external dependencies with Mockito. Do not initialize the Spring context or depend on databases, Redis, network access, or other external services.
- When using mocks, integrate Mockito with JUnit through `@ExtendWith(MockitoExtension.class)` and use `@Mock` for dependencies. Instantiate the class under test using `@InjectMocks`.
- Organize each test in the **Arrange, Act, Assert** sequence, separating the stages with blank lines:
  - **Arrange:** prepare the data, the class under test, and the mock behavior required for the scenario.
  - **Act:** execute the operation under test.
  - **Assert:** verify the results, exceptions, or interactions relevant to the expected behavior.
- Do not write comments in tests, including comments labeling Arrange, Act, and Assert. Express intent through names and code organization.
- Use descriptive method names in `lowerCamelCase` that indicate the expected behavior and the condition under test, such as `shouldRejectWithdrawalWhenBalanceIsInsufficient`.
- Annotate each test method with `@Test` and `@DisplayName`. The `@DisplayName` must clearly describe the scenario and expected outcome in natural language, such as `@DisplayName("Should reject the withdrawal when the balance is insufficient")`.
- Use JUnit assertions to verify values and state. For exceptions, use `assertThrows` and validate the relevant details of the returned exception.
- Use Mockito's `verify` when an interaction with a dependency is part of the expected behavior. Avoid verifying internal details that are irrelevant to the scenario.
- Cover success scenarios, error conditions, and relevant business rule boundaries. Avoid tests that merely repeat the implementation without validating observable behavior.
