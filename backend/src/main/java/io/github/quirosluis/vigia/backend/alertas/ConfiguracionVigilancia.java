package io.github.quirosluis.vigia.backend.alertas;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestClient;

@Configuration
@EnableScheduling
public class ConfiguracionVigilancia {
    private static final Logger log = LoggerFactory.getLogger(ConfiguracionVigilancia.class);

    @Bean
    Notificador canal(RestClient.Builder builder,
                @Value("${vigia.ntfy.url}") String url,
                @Value("${vigia.ntfy.topic}") String bandeja) {
        if (bandeja.isBlank()) {
            log.warn("Sin bandeja configurada: los avisos solo se escribirán en el log");
            return (titulo, mensaje) -> log.info("avisaría: {} | {}", titulo, mensaje);
        }
        return new NtfyNotificador(builder, url, bandeja);
    }


    @Bean
    AvisadorEstado avisadorEstado(Notificador canal) {
        return new AvisadorEstado(canal);
    }
}