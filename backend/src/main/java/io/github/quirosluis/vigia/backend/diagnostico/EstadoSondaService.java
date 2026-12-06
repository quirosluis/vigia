package io.github.quirosluis.vigia.backend.diagnostico;

import io.github.quirosluis.vigia.Medicion;
import io.github.quirosluis.vigia.backend.persistencia.MedicionEntity;
import io.github.quirosluis.vigia.backend.persistencia.MedicionRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Service
public class EstadoSondaService {

    static final Duration VENTANA_LECTURA = Duration.ofHours(1);

    private final MedicionRepository repositorio;
    private final Clock reloj;
    private final MotorDiagnostico motor;

    public EstadoSondaService(MedicionRepository repositorio, Clock reloj) {   // Spring inyecta los dos
        this.repositorio = repositorio;
        this.reloj = reloj;
        this.motor = MotorDiagnostico.estandar(reloj);                           // mismo reloj que las reglas
    }

    public EstadoSonda estado(String sitio, String sonda) {
        Instant desde = reloj.instant().minus(VENTANA_LECTURA);
        List<Medicion> mediciones = repositorio
                .findBySitioAndSondaAndTimestampUtcAfterOrderByTimestampUtcAsc(sitio,sonda, desde)
                .stream()
                .map(MedicionEntity::aMedicion)
                .toList();

        Instant ultimo = mediciones.stream()
                .map(Medicion::timestampUtc)
                .max(Comparator.naturalOrder())          // por marca, no por posición
                .orElse(null);                           // sin datos en la ventana

        return new EstadoSonda(motor.diagnosticar(mediciones), ultimo);
    }
}
