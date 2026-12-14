package io.github.quirosluis.vigia.backend.alertas;

@FunctionalInterface
public interface Notificador {
    void enviar(String titulo, String mensaje);
}
