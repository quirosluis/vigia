package io.github.quirosluis.vigia.backend.api;

import io.github.quirosluis.vigia.backend.diagnostico.EstadoSondaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/status")
public class EstadoController {

    private final EstadoSondaService servicio;

    public EstadoController(EstadoSondaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public EstadoResponse estado(@RequestParam String sitio, @RequestParam String sonda) {
        return EstadoResponse.de(servicio.estado(sitio, sonda));
    }
}
