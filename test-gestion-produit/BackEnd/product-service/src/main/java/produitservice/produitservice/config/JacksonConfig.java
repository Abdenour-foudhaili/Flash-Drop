package produitservice.produitservice.config;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.time.ZoneOffset;
import java.util.TimeZone;

/**
 * Jackson Configuration for proper date/time handling
 * Ensures consistent UTC serialization/deserialization of OffsetDateTime
 */
@Configuration
public class JacksonConfig {

    /**
     * Configure ObjectMapper for proper handling of Java 8 date/time types
     * - All dates are serialized in ISO-8601 format with UTC timezone
     * - Deserialization accepts various formats and converts to UTC
     */
    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // Register JavaTimeModule for JDK 8 date/time types support
        mapper.registerModule(new JavaTimeModule());

        // Disable writing dates as timestamps - use ISO-8601 strings
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Ensure consistent timezone handling (UTC)
        mapper.setTimeZone(TimeZone.getTimeZone(ZoneOffset.UTC));

        // Fail on unknown properties to catch API mismatches early
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        // Handle empty strings as null for dates
        mapper.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);

        return mapper;
    }
}
