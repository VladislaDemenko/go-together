package com.gotogether.filter;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class UserIdHeaderFilterTest {

    private final UserIdHeaderFilter filter = new UserIdHeaderFilter();

    @Test
    void filter_passesUserIdHeader() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/trips")
                .header("X-User-Id", "11111111-1111-1111-1111-111111111111")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();
        GatewayFilterChain chain = ex -> {
            captured.set(ex);
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();

        assertNotNull(captured.get());
        assertEquals("11111111-1111-1111-1111-111111111111",
                captured.get().getRequest().getHeaders().getFirst("X-User-Id"));
    }

    @Test
    void filter_doesNothingWhenNoHeader() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/trips").build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();
        GatewayFilterChain chain = ex -> {
            captured.set(ex);
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();

        assertNotNull(captured.get());
        assertNull(captured.get().getRequest().getHeaders().getFirst("X-User-Id"));
    }
}