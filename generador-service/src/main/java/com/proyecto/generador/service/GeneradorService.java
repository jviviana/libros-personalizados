package com.proyecto.generador.service;

import com.proyecto.generador.dto.CapituloDto;
import com.proyecto.generador.dto.GeneracionRequest;
import com.proyecto.generador.dto.SeccionDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

// Arma un capítulo por cada sección de la plantilla: toma la guía, reemplaza
// los marcadores con los datos del formulario y agrega un cierre según el tono.
// En el MVP no se usa un modelo de lenguaje externo.
@Service
public class GeneradorService {

    // Frase final de cada capítulo según el tono elegido en el formulario.
    private static final Map<String, String> CIERRES = Map.of(
            "divertido", "Y como siempre, {protagonista} no pudo aguantar la risa.",
            "emotivo", "{protagonista} sintió que ese momento lo acompañaría para siempre.",
            "aventurero", "{protagonista} respiró hondo: la aventura apenas comenzaba.",
            "educativo", "Ese día, {protagonista} aprendió algo nuevo sobre {tema}.");

    public List<CapituloDto> generar(GeneracionRequest req) {
        // Las secciones se usan en su orden. Si la plantilla tiene menos secciones
        // que los capítulos pedidos, el libro tendrá tantos capítulos como secciones.
        List<SeccionDto> secciones = req.secciones().stream()
                .sorted(Comparator.comparingInt(SeccionDto::orden))
                .limit(req.numCapitulos())
                .toList();

        List<CapituloDto> capitulos = new ArrayList<>();
        int numero = 1;
        for (SeccionDto seccion : secciones) {
            String contenido = reemplazar(seccion.guia(), req);
            String cierre = CIERRES.get(req.tono());
            if (cierre != null) {
                contenido = contenido + " " + reemplazar(cierre, req);
            }
            capitulos.add(new CapituloDto(numero++, seccion.titulo(), contenido));
        }
        return capitulos;
    }

    private String reemplazar(String texto, GeneracionRequest req) {
        return texto
                .replace("{protagonista}", req.protagonista())
                .replace("{tema}", req.tema())
                .replace("{tono}", req.tono());
    }
}
