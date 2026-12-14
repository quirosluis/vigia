package io.github.quirosluis.vigia.backend.alertas;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class ConfiguracionVigilancia {
    private static final Logger log = LoggerFactory.getLogger(ConfiguracionVigilancia.class);

    @Bean
    Notificador canal() {
        return (titulo, mensaje) -> log.info("avisaría: {} | {}", titulo, mensaje);
    }

    @Bean
    AvisadorEstado avisadorEstado(Notificador canal) {
        return new AvisadorEstado(canal);
    }
}