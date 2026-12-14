package io.github.quirosluis.vigia.backend.alertas;

import io.github.quirosluis.vigia.backend.diagnostico.Causa;
import io.github.quirosluis.vigia.backend.diagnostico.Diagnostico;

import java.util.Objects;

public class AvisadorEstado {

    static final int CONFIRMACIONES = 2;

    private final Notificador notificador;
    private Causa causaNotificada;     // la última causa de la que se notificó (null = nunca)
    private Causa candidato;   // la causa vista
    private int vecesSeguidas;

    public AvisadorEstado(Notificador notificador) {
        this.notificador = Objects.requireNonNull(notificador);
    }

    public void observar(Diagnostico diagnostico) {
        Causa causa = diagnostico.causa();

        if (causa == candidato) {
            vecesSeguidas++;
        } else {
            candidato = causa;
            vecesSeguidas = 1;
        }

        if (vecesSeguidas < CONFIRMACIONES || causa == causaNotificada) {
            return;
        }

        Causa anterior = causaNotificada;
        causaNotificada = causa;

        if (causa == Causa.SIN_PROBLEMAS) {
            if (anterior != null) {
                notificador.enviar("Vigía: recuperado",
                        "Vuelve a SIN_PROBLEMAS. " + diagnostico.evidencia());
            }
            return;
        }
        notificador.enviar("Diagnostico: " + causa, diagnostico.evidencia());
    }
}