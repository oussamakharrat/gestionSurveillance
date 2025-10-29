package org.fsegs.server.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.hibernate6.Hibernate6Module;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

@Configuration
public class JacksonConfig {

    @Bean
    @Primary
    public ObjectMapper objectMapper(Jackson2ObjectMapperBuilder builder) {
        ObjectMapper mapper = builder.createXmlMapper(false).build();
        Hibernate6Module hibernateModule = new Hibernate6Module();
        // Disable features that might cause issues
        hibernateModule.disable(Hibernate6Module.Feature.USE_TRANSIENT_ANNOTATION);
        // Configure to wrap lazy loaded collections to avoid ConcurrentModificationException
        hibernateModule.configure(Hibernate6Module.Feature.WRITE_MISSING_ENTITIES_AS_NULL, false);
        mapper.registerModule(hibernateModule);
        return mapper;
    }
}


