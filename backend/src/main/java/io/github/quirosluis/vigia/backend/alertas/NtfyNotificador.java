package io.github.quirosluis.vigia.backend.alertas;

import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.util.Map;

public class NtfyNotificador implements Notificador{
    private final RestClient cliente;
    private final String topic;

    public NtfyNotificador(RestClient.Builder builder, String urlBase, String topic) {
        this.cliente = builder.baseUrl(urlBase).build();
        this.topic = topic;
    }

    @Override
    public void enviar(String titulo, String mensaje) {
        cliente.post()
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("topic", topic, "title", titulo, "message", mensaje))
                .retrieve()
                .toBodilessEntity();
    }
}