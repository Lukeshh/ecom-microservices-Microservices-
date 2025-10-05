package com.ecommerce.gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {
    @Bean
    public RouteLocator customRouterLocator(RouteLocatorBuilder builder) {
        return builder.routes().
                route("product-service",
                      //  api requst is send as product/create or something earlier we use to send api/product can check the controller mapping
                        //  what we did is we use the filters  which check the request and and append it Done for only products. Now we use the filter

                        r -> r.path("/api/product/**").
                                filters(filter -> filter.rewritePath("/product(?<segment>/?>.*)","api/product${segment}"))
                                .uri("lb://PRODUCT-SERVICE"))
                .route("user-service",
                        r -> r.path("/api/user/**")
                                .uri("http://localhost:8080"))
                .route("order-service",
                        orderroute ->
                                orderroute.path("/api/cart/**", "/api/order/**")
                                        .uri("http://localhost:8083"))
                .route("eureka-server", eureka -> eureka.path("/eureka/main").uri("http://localhost:8761"))


                .build();
    }
}
