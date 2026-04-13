package produitservice.produitservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Web Configuration
 * Enables CORS for Angular frontend communication
 */
@Configuration
public class WebConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                // CORS is handled at the API Gateway level to avoid duplicate headers
            }

            @Override
            public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
                // Ensure Jackson converter is first to avoid SimpleMessageConverter being used
                converters.removeIf(converter -> converter.getClass().getName().contains("SimpleMessageConverter"));
            }
        };
    }
}
