package com.shashank.example.tasksphere.apigateway.config;



import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.cloud.gateway.server.mvc.predicate.GatewayRequestPredicates.path;

//@Configuration
public class GatewayRoutesConfig {

    @Bean
    RouterFunction<ServerResponse> authRoute() {
        return route("auth-route")
                .route(path("/auth/**"), http())
                .before(uri("http://localhost:8081"))
                .build();
    }

    @Bean
    RouterFunction<ServerResponse> usersRoute() {
        return route("users-route")
                .route(path("/api/users/**"), http())
                .before(uri("http://localhost:8081"))
                .build();
    }

    @Bean
    RouterFunction<ServerResponse> tasksRoute() {
        return route("tasks-route")
                .route(path("/api/tasks/**"), http())
                .before(uri("http://localhost:8082"))
                .build();
    }
}
