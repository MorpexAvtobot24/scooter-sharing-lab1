package com.course.notification;

import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertySource;
import org.springframework.core.env.PropertySourcesPropertyResolver;
import org.springframework.core.io.ClassPathResource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RabbitMqConfigurationTest {

    @Test
    void rabbitHostDefaultsToLocalhost() throws Exception {
        PropertySource<?> applicationProperties = new YamlPropertySourceLoader()
                .load("application", new ClassPathResource("application.yml"))
                .get(0);
        MutablePropertySources sources = new MutablePropertySources();
        sources.addFirst(applicationProperties);

        assertEquals(
                "localhost",
                new PropertySourcesPropertyResolver(sources).getProperty("spring.rabbitmq.host"));
    }
}
