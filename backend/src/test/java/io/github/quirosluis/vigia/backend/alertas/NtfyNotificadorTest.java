package io.github.quirosluis.vigia.backend.alertas;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

public class NtfyNotificadorTest {
    @Test
    void publicaTituloMensajeYBandejaEnJson() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(builder).build();
        servidor.expect(requestTo("https://ntfy.sh"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.topic").value("bandeja-secreta"))
                .andExpect(jsonPath("$.title").value("Expediente bloqueado"))
                .andExpect(jsonPath("$.message").value("falta firma"))
                .andRespond(withSuccess());

        new NtfyNotificador(builder, "https://ntfy.sh", "bandeja-secreta")
                .enviar("Expediente bloqueado", "falta firma");

        servidor.verify();
    }

    @Test
    void siElServicioRechazaLanzaExcepcion() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(builder).build();
        servidor.expect(anything()).andRespond(withStatus(HttpStatus.NOT_FOUND));

        NtfyNotificador notificador = new NtfyNotificador(builder, "https://ntfy.sh", "x");

        assertThatThrownBy(() -> notificador.enviar("t", "m"))
                .isInstanceOf(RestClientResponseException.class);
    }
}
