package com.srithanya.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    @Bean
    public RouterFunction<ServerResponse> gatewayRoutes() {
        return GatewayRouterFunctions.route("customer-service")
                .route(RequestPredicates.path("/customer/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("customer-service"))
                .build()
            .and(GatewayRouterFunctions.route("product-service")
                .route(RequestPredicates.path("/product/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("product-service"))
                .build())
            .and(GatewayRouterFunctions.route("order-service")
                .route(RequestPredicates.path("/order/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("order-service"))
                .build())
            .and(GatewayRouterFunctions.route("payment-service")
                .route(RequestPredicates.path("/payment/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("payment-service"))
                .build());
    }
}
