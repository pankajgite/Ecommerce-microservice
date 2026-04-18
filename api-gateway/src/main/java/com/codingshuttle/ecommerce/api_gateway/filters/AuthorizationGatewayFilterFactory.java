package com.codingshuttle.ecommerce.api_gateway.filters;

import com.codingshuttle.ecommerce.api_gateway.service.JwtService;
import lombok.Data;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AuthorizationGatewayFilterFactory extends AbstractGatewayFilterFactory<AuthorizationGatewayFilterFactory.Config> {
    private final JwtService jwtService;

    public AuthorizationGatewayFilterFactory(JwtService jwtService) {
        super(Config.class);
        this.jwtService = jwtService;
    }


    @Override
    public GatewayFilter apply(AuthorizationGatewayFilterFactory.Config config) {
        return ((exchange, chain) -> {
            if (!config.isEnabled) return chain.filter(exchange);
            String authorizationHeaders = exchange.getRequest().getHeaders().getFirst("Authorization");
            if (authorizationHeaders == null){
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            String token = authorizationHeaders.split("Bearer ")[1];


            try {
                String userRoles = jwtService.getUserRoleFromToken(token);
                if(config.getAllowedRoles() != null && !config.allowedRoles.contains(userRoles)){
                    exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                    return exchange.getResponse().setComplete();

                }
            } catch (Exception e) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            return  chain.filter(exchange);

        });
    }

    @Data
    public static class Config{
        private boolean isEnabled;
        private  List<String> allowedRoles;
    }
}
