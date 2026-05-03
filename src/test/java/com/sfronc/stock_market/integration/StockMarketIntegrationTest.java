package com.sfronc.stock_market.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class StockMarketIntegrationTest {
    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17-alpine");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.execute("TRUNCATE TABLE audit_log, wallet_stock, wallet, bank_stock RESTART IDENTITY CASCADE");
    }

    @Test
    void shouldSetBankBuySellAndReturnExpectedState() throws Exception {
        ResponseEntity<String> setBankResponse = postJson("/stocks", """
                {"stocks":[{"name":"stock1","quantity":2},{"name":"stock2","quantity":1}]}
                """);
        assertThat(setBankResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<String> buyResponse = postJson("/wallets/wallet1/stocks/stock1", """
                {"type":"buy"}
                """);
        assertThat(buyResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        JsonNode bankAfterBuy = getJson("/stocks");
        assertStockQuantity(bankAfterBuy.get("stocks"), "stock1", 1);

        JsonNode walletAfterBuy = getJson("/wallets/wallet1");
        assertThat(walletAfterBuy.get("id").asText()).isEqualTo("wallet1");
        assertStockQuantity(walletAfterBuy.get("stocks"), "stock1", 1);

        ResponseEntity<String> walletStockQuantity = restTemplate.getForEntity("/wallets/wallet1/stocks/stock1", String.class);
        assertThat(walletStockQuantity.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(walletStockQuantity.getBody()).isEqualTo("1");

        ResponseEntity<String> sellResponse = postJson("/wallets/wallet1/stocks/stock1", """
                {"type":"sell"}
                """);
        assertThat(sellResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        JsonNode bankAfterSell = getJson("/stocks");
        assertStockQuantity(bankAfterSell.get("stocks"), "stock1", 2);

        JsonNode walletAfterSell = getJson("/wallets/wallet1");
        assertThat(walletAfterSell.get("stocks").size()).isZero();

        JsonNode log = getJson("/log").get("log");
        assertThat(log.size()).isEqualTo(2);
        assertThat(log.get(0).get("type").asText()).isEqualTo("buy");
        assertThat(log.get(1).get("type").asText()).isEqualTo("sell");
    }

    @Test
    void shouldReturn404ForUnknownStockAndNotAudit() throws Exception {
        postJson("/stocks", """
                {"stocks":[]}
                """);

        ResponseEntity<String> response = postJson("/wallets/wallet1/stocks/missing", """
                {"type":"buy"}
                """);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(getJson("/log").get("log").size()).isZero();
    }

    @Test
    void shouldReturn400WhenBuyingUnavailableStockAndNotAudit() throws Exception {
        postJson("/stocks", """
                {"stocks":[{"name":"stock1","quantity":0}]}
                """);

        ResponseEntity<String> response = postJson("/wallets/wallet1/stocks/stock1", """
                {"type":"buy"}
                """);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(getJson("/log").get("log").size()).isZero();
    }

    @Test
    void shouldReturn400WhenSellingStockMissingInWalletAndNotAudit() throws Exception {
        postJson("/stocks", """
                {"stocks":[{"name":"stock1","quantity":5}]}
                """);

        ResponseEntity<String> response = postJson("/wallets/wallet1/stocks/stock1", """
                {"type":"sell"}
                """);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(getJson("/log").get("log").size()).isZero();
        assertThat(restTemplate.getForEntity("/wallets/wallet1", String.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldKeepConsistentStateUnderConcurrentBuys() throws Exception {
        postJson("/stocks", """
                {"stocks":[{"name":"stock1","quantity":10}]}
                """);

        ExecutorService executorService = Executors.newFixedThreadPool(20);
        List<Future<Integer>> futures = IntStream.range(0, 20)
                .mapToObj(index -> executorService.submit(() -> postJson(
                        "/wallets/concurrent-" + index + "/stocks/stock1",
                        """
                        {"type":"buy"}
                        """
                ).getStatusCode().value()))
                .toList();

        executorService.shutdown();
        assertThat(executorService.awaitTermination(15, TimeUnit.SECONDS)).isTrue();

        List<Integer> statuses = futures.stream()
                .map(future -> {
                    try {
                        return future.get();
                    } catch (Exception exception) {
                        throw new AssertionError(exception);
                    }
                })
                .toList();

        assertThat(statuses.stream().filter(status -> status == 200).count()).isEqualTo(10);
        assertThat(statuses.stream().filter(status -> status == 400).count()).isEqualTo(10);
        assertStockQuantity(getJson("/stocks").get("stocks"), "stock1", 0);
        assertThat(getJson("/log").get("log").size()).isEqualTo(10);
    }

    @Test
    void shouldKeepOnlyLast1000AuditEntriesInOccurrenceOrder() throws Exception {
        postJson("/stocks", """
                {"stocks":[{"name":"stock1","quantity":1005}]}
                """);

        for (int i = 0; i < 1005; i++) {
            ResponseEntity<String> response = postJson("/wallets/wallet-" + i + "/stocks/stock1", """
                    {"type":"buy"}
                    """);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        }

        JsonNode log = getJson("/log").get("log");
        assertThat(log.size()).isEqualTo(1000);
        assertThat(log.get(0).get("wallet_id").asText()).isEqualTo("wallet-5");
        assertThat(log.get(999).get("wallet_id").asText()).isEqualTo("wallet-1004");
    }

    @Test
    void shouldRejectDuplicatedStocksInBankStateRequest() {
        ResponseEntity<String> response = postJson("/stocks", """
                {"stocks":[{"name":"stock1","quantity":1},{"name":"stock1","quantity":2}]}
                """);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private ResponseEntity<String> postJson(String path, String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.exchange(path, HttpMethod.POST, new HttpEntity<>(json, headers), String.class);
    }

    private JsonNode getJson(String path) throws Exception {
        ResponseEntity<String> response = restTemplate.getForEntity(path, String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return objectMapper.readTree(response.getBody());
    }

    private void assertStockQuantity(JsonNode stocks, String stockName, long expectedQuantity) {
        for (JsonNode stock : stocks) {
            if (stock.get("name").asText().equals(stockName)) {
                assertThat(stock.get("quantity").asLong()).isEqualTo(expectedQuantity);
                return;
            }
        }
        throw new AssertionError("Stock not found in response: " + stockName);
    }
}
