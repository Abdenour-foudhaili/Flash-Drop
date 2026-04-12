package stockservice.stockservice.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import stockservice.stockservice.dto.ProductCatalogItemDTO;

/**
 * Appels HTTP directs vers le product-service ({@code product.service.url}).
 * Sans URL explicite, {@code lb://PRODUCT-SERVICE} exige Eureka + instance enregistrée,
 * ce qui fait échouer le chargement du catalogue si Eureka n'est pas disponible.
 */
@FeignClient(name = "productCatalogClient", url = "${product.service.url}", path = "/products")
public interface ProductServiceClient {

	@GetMapping
	List<ProductCatalogItemDTO> getAllProducts();

	@GetMapping("/{id}")
	ProductCatalogItemDTO getProductById(@PathVariable("id") Long id);
}
