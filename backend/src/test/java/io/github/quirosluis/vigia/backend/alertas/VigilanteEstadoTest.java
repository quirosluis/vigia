package io.github.quirosluis.vigia.backend.alertas;

import io.github.quirosluis.vigia.backend.diagnostico.Causa;
import io.github.quirosluis.vigia.backend.diagnostico.Diagnostico;
import io.github.quirosluis.vigia.backend.diagnostico.EstadoSonda;
import io.github.quirosluis.vigia.backend.diagnostico.EstadoSondaService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class VigilanteEstadoTest {
    private final EstadoSondaService consulta = mock(EstadoSondaService.class);
    private final List<String> avisos = new ArrayList<>();
    private final VigilanteEstado vigilante = new VigilanteEstado(
            consulta,
            new AvisadorEstado((titulo, mensaje) -> avisos.add(titulo)),
            "casa", "movil-oneplus");

    @Test
    void tresRevisionesConElMismoProblemaAvisanUnaVez() {
        when(consulta.estado("casa", "movil-oneplus")).thenReturn(new EstadoSonda(
                new Diagnostico(Causa.SONDA_SIN_DATOS, "sin datos hace 8 min"),
                Instant.parse("2026-12-14T17:00:00Z")));

        vigilante.revisar();
        vigilante.revisar();
        vigilante.revisar();

        assertThat(avisos).hasSize(1);
    }

    @Test
    void unFalloAlConsultarNoSaleDelVigilante() {
        when(consulta.estado("casa", "movil-oneplus"))
                .thenThrow(new IllegalStateException("base caída"));

        assertThatCode(vigilante::revisar).doesNotThrowAnyException();
    }
}