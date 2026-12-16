package com.proyecto.generador;

import com.proyecto.generador.dto.CapituloDto;
import com.proyecto.generador.dto.GeneracionRequest;
import com.proyecto.generador.dto.SeccionDto;
import com.proyecto.generador.service.GeneradorService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class GeneradorServiceTest {

    private final GeneradorService service = new GeneradorService();

    private final List<SeccionDto> secciones = List.of(
            new SeccionDto(2, "La llamada", "{protagonista} decide enfrentar lo que ocurre con {tema}."),
            new SeccionDto(1, "El comienzo", "{protagonista} vivía tranquilo hasta que apareció {tema}."),
            new SeccionDto(3, "El camino", "Con un tono {tono}, {protagonista} sigue adelante."),
            new SeccionDto(4, "El regreso", "{protagonista} vuelve a casa."));

    @Test
    void reemplazaLosMarcadoresConLosDatosDelFormulario() {
        var req = new GeneracionRequest("Tomás", "los dinosaurios", "aventurero", 3, secciones);

        List<CapituloDto> capitulos = service.generar(req);

        assertThat(capitulos.get(0).contenido())
                .startsWith("Tomás vivía tranquilo hasta que apareció los dinosaurios.")
                .doesNotContain("{");
        assertThat(capitulos.get(2).contenido()).contains("Con un tono aventurero");
    }

    @Test
    void ordenaLasSeccionesYNumeraLosCapitulos() {
        var req = new GeneracionRequest("Tomás", "los dinosaurios", "divertido", 3, secciones);

        List<CapituloDto> capitulos = service.generar(req);

        assertThat(capitulos).extracting(CapituloDto::numero).containsExactly(1, 2, 3);
        assertThat(capitulos).extracting(CapituloDto::titulo)
                .containsExactly("El comienzo", "La llamada", "El camino");
    }

    // El libro más largo (12 capítulos) es el caso con más riesgo de repetir textos.
    @ParameterizedTest
    @ValueSource(strings = {"divertido", "emotivo", "aventurero", "educativo"})
    void noRepiteParrafosEnUnMismoLibro(String tono) {
        List<SeccionDto> doce = IntStream.rangeClosed(1, 12)
                .mapToObj(i -> new SeccionDto(i, "Sección " + i, "Guía " + i + " de {protagonista}."))
                .toList();
        var req = new GeneracionRequest("Jessica", "el mar", tono, 12, doce);

        List<String> parrafos = service.generar(req).stream()
                .flatMap(c -> Arrays.stream(c.contenido().split("\n\n")))
                .toList();

        assertThat(parrafos).hasSize(36).doesNotHaveDuplicates();   // guía + escena + desarrollo
        assertThat(parrafos).noneMatch(p -> p.contains("{"));
    }

    @Test
    void nuncaGeneraMasCapitulosQueSecciones() {
        // La plantilla de prueba tiene 4 secciones
        var pideMenos = new GeneracionRequest("Tomás", "los dinosaurios", "emotivo", 3, secciones);
        var pideMas = new GeneracionRequest("Tomás", "los dinosaurios", "emotivo", 6, secciones);

        assertThat(service.generar(pideMenos)).hasSize(3);
        assertThat(service.generar(pideMas)).hasSize(4);
    }
}
