package com.ecomerce.order.client;

import com.ecomerce.order.dto.UserDtoResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface UserServiceClient {
    @GetExchange("/api/user/{id}")
    UserDtoResponse getUserDetails(@PathVariable String id);

}
