package apigateway.apigateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutesConfig {

	@Bean
	RouteLocator productServiceRoutes(RouteLocatorBuilder builder) {
		return builder.routes()
				.route("product-service",
						r -> r.path("/products", "/products/", "/products/**").uri("lb://PRODUCT-SERVICE"))
				.route("stock-service",
						r -> r.path("/api/stocks", "/api/stocks/**").uri("lb://STOCK-SERVICE"))
				.route("user-service",
						r -> r.path("/api/users/**").uri("lb://USER-SERVICE"))
				.build();
	}
}
