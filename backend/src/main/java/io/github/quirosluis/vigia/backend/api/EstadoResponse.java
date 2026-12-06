package io.github.quirosluis.vigia.backend.api;

import io.github.quirosluis.vigia.backend.diagnostico.EstadoSonda;

public record EstadoResponse(String causa, String evidencia, String ultimaMedicion) {

    static EstadoResponse de(EstadoSonda e) {
        return new EstadoResponse(
                e.diagnostico().causa().name(),
                e.diagnostico().evidencia(),
                e.ultimaMedicion() == null ? null : e.ultimaMedicion().toString());
    }
}
