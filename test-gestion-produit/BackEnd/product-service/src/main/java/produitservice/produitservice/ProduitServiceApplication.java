package produitservice.produitservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * FlashDrop Product Service Application
 * Microservice for managing products and flash sales
 */
@SpringBootApplication
@EnableFeignClients(basePackages = "produitservice.produitservice.client")
@EnableScheduling
public class ProduitServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProduitServiceApplication.class, args);
	}

}
