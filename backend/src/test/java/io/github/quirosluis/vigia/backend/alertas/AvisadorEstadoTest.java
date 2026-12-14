package io.github.quirosluis.vigia.backend.alertas;

import io.github.quirosluis.vigia.backend.diagnostico.Causa;
import io.github.quirosluis.vigia.backend.diagnostico.Diagnostico;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class AvisadorEstadoTest {
    private final List<String> avisos = new ArrayList<>();
    private final AvisadorEstado avisador =
            new AvisadorEstado((titulo, mensaje) -> avisos.add(titulo + " | " + mensaje));

    private static Diagnostico normal() { return new Diagnostico(Causa.SIN_PROBLEMAS, "todo en orden"); }
    private static Diagnostico fallaProveedor(String d) { return new Diagnostico(Causa.PROVEEDOR_INTERNET, d); }
    private static Diagnostico fallaSitioIncomunicado(String d) { return new Diagnostico(Causa.SITIO_INCOMUNICADO, d); }
    private static Diagnostico fallaCorteElectrico(String d) { return new Diagnostico(Causa.CORTE_ELECTRICO, d); }
    private static Diagnostico fallaSondaSinDatos(String d) { return new Diagnostico(Causa.SONDA_SIN_DATOS, d); }
    private static Diagnostico indeterminado(String d) { return new Diagnostico(Causa.INDETERMINADO, d); }

    private void observar(int veces, Diagnostico d) {
        for (int i = 0; i < veces; i++) avisador.observar(d);
    }

    @Test
    void unaSolaObservacionDeProblemaNoAvisa() {
        observar(1, fallaProveedor("falla ping a proveedor"));
        assertThat(avisos).isEmpty();
    }

    @Test
    void avisaUnaVezAlConfirmarElProblema() {
        observar(2, fallaProveedor("falla ping a proveedor"));
        assertThat(avisos).containsExactly(
                "Diagnostico: PROVEEDOR_INTERNET | falla ping a proveedor");
    }

    @Test
    void noRepiteAunqueElDetalleCambie() {
        observar(2, fallaProveedor("hace 6 min"));
        observar(1, fallaProveedor("hace 7 min"));
        observar(1, fallaProveedor("hace 8 min"));
        assertThat(avisos).containsExactly(
                "Diagnostico: PROVEEDOR_INTERNET | hace 6 min");
    }

    @Test
    void avisaDeLaNormalizacion() {
        observar(2, fallaProveedor("falla ping al proveedor"));
        observar(2, normal());
        assertThat(avisos).containsExactly(
                "Diagnostico: PROVEEDOR_INTERNET | falla ping al proveedor",
                "Vigía: recuperado | Vuelve a SIN_PROBLEMAS. todo en orden");
    }

    @Test
    void arrancarEnNormalNoAvisaDeNada() {
        observar(3, normal());
        assertThat(avisos).isEmpty();
    }

    @Test
    void unFalloPuntualTrasEstarNormalNoAvisa() {
        observar(2, normal());                       // avisado = SIN_PROBLEMAS, sin mensaje
        avisador.observar(fallaProveedor("a"));
        avisador.observar(normal());
        avisador.observar(fallaProveedor("b"));
        avisador.observar(normal());
        assertThat(avisos).isEmpty();
    }

    @Test
    void avisaDelNuevoProblemaCuandoCambia() {
        observar(2, fallaProveedor("falla ping al proveedor"));
        observar(2, fallaCorteElectrico("corte electrico"));
        assertThat(avisos).containsExactly(
                "Diagnostico: PROVEEDOR_INTERNET | falla ping al proveedor",
                "Diagnostico: CORTE_ELECTRICO | corte electrico");
    }

    @Test
    void volverAlMismoProblemaTrasUnaNormalizacionBreveNoRepite() {
        observar(2, fallaProveedor("falla ping al proveedor"));
        observar(1, normal());
        observar(2, fallaProveedor("falla ping al proveedor"));
        assertThat(avisos).containsExactly(
                "Diagnostico: PROVEEDOR_INTERNET | falla ping al proveedor");
    }

    @Test
    void avisaSiLaSondaSeQuedaSinDatos() {
        observar(2, fallaSondaSinDatos("ningún ciclo completo en los datos recibidos"));
        assertThat(avisos).containsExactly(
                "Diagnostico: SONDA_SIN_DATOS | ningún ciclo completo en los datos recibidos");
    }
}
