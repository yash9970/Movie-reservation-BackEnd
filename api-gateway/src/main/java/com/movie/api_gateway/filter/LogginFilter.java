package com.movie.api_gateway.filter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;


@Slf4j
@Component
public class LogginFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        log.info(" Request: {} {}",
                exchange.getRequest().getMethod(),
                exchange.getRequest().getURI().getPath());

        return chain.filter(exchange)
                .doOnSuccess(aVoid -> {
                    log.info("Response: {} - Status: {}",
                            exchange.getRequest().getURI().getPath(),
                            exchange.getResponse().getStatusCode());
                })
                .doOnError(error -> {
                    log.error("Gateway Error on {} {}",
                            exchange.getRequest().getMethod(),
                            exchange.getRequest().getURI().getPath(),
                            error);
                });
    }

    @Override
    public int getOrder() {
        return -1; // runs early
    }
}
