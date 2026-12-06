package io.github.quirosluis.vigia.backend.api;

import io.github.quirosluis.vigia.backend.diagnostico.Causa;
import io.github.quirosluis.vigia.backend.diagnostico.Diagnostico;
import io.github.quirosluis.vigia.backend.diagnostico.EstadoSonda;
import io.github.quirosluis.vigia.backend.diagnostico.EstadoSondaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@WebMvcTest(EstadoController.class)
class EstadoControllerTest {

    @Autowired
    MockMvcTester mvc;
    @MockitoBean
    EstadoSondaService servicio;

    @Test
    void devuelveCausaEvidenciaYUltimaMedicion() {
        when(servicio.estado("casa", "movil-oneplus")).thenReturn(new EstadoSonda(
                new Diagnostico(Causa.SIN_PROBLEMAS, "4 ciclos completos en ok"),
                Instant.parse("2026-12-03T18:00:00Z")));

        var respuesta = assertThat(mvc.get().uri("/api/status").param("sitio", "casa").param("sonda", "movil-oneplus"))
                .hasStatusOk()
                .bodyJson();
        respuesta.extractingPath("$.causa").isEqualTo("SIN_PROBLEMAS");
        respuesta.extractingPath("$.ultimaMedicion").isEqualTo("2026-12-03T18:00:00Z");
    }

    @Test
    void sinDatosLaUltimaMedicionEsNula() {
        when(servicio.estado("casa", "movil-oneplus")).thenReturn(new EstadoSonda(
                new Diagnostico(Causa.SONDA_SIN_DATOS, "ningún ciclo completo en los datos recibidos"), null));

        assertThat(mvc.get().uri("/api/status").param("sitio", "casa").param("sonda", "movil-oneplus"))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.ultimaMedicion").isNull();
    }

    @Test
    void sinParametrosEs400() {
        assertThat(mvc.get().uri("/api/status")).hasStatus(HttpStatus.BAD_REQUEST);
    }
}
