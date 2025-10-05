package com.ecomerce.order.client;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.util.Optional;

@Configuration
public class ProductServiceClientConfig {
    //we need bean


    @Bean
    public ProductServiceClient restProductClientInterface(RestClient.Builder restClientBuilder){
        //this is the eureka server url
        RestClient client =  restClientBuilder.
                baseUrl("http://product-service").
        defaultStatusHandler(HttpStatusCode::is4xxClientError,(((request, response) -> Optional.empty().isEmpty()))).
                build();
        RestClientAdapter adapter = RestClientAdapter.create(client);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();
        ProductServiceClient productServiceClient = factory.createClient(ProductServiceClient.class);
        return productServiceClient;
    }

}
