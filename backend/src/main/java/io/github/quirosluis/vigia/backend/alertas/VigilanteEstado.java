package io.github.quirosluis.vigia.backend.alertas;

import io.github.quirosluis.vigia.backend.diagnostico.EstadoSonda;
import io.github.quirosluis.vigia.backend.diagnostico.EstadoSondaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class VigilanteEstado {
    private static final Logger log = LoggerFactory.getLogger(VigilanteEstado.class);

    private final EstadoSondaService consulta;
    private final AvisadorEstado avisador;
    private final String sitio;
    private final String sonda;

    public VigilanteEstado(EstadoSondaService consulta,
                           AvisadorEstado avisador,
                           @Value("${vigia.sitio}") String sitio,
                           @Value("${vigia.sonda}") String sonda) {
        this.consulta = consulta;
        this.avisador = avisador;
        this.sitio = sitio;
        this.sonda = sonda;
    }

    @Scheduled(fixedDelay = 60_000)
    public void revisar() {
        try {
            EstadoSonda estado = consulta.estado(sitio, sonda);
            log.info("Revisión {}/{}: {}", sitio, sonda, estado.diagnostico().causa());
            avisador.observar(estado.diagnostico());
        } catch (Exception e) {
            log.error("Fallo revisando {}/{}", sitio, sonda, e);
        }
    }
}