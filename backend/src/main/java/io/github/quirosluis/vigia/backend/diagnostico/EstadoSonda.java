package io.github.quirosluis.vigia.backend.diagnostico;

import java.time.Instant;

public record EstadoSonda(Diagnostico diagnostico, Instant ultimaMedicion) { }