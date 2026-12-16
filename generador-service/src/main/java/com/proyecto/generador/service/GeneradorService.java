package com.proyecto.generador.service;

import com.proyecto.generador.dto.CapituloDto;
import com.proyecto.generador.dto.GeneracionRequest;
import com.proyecto.generador.dto.SeccionDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// Arma un capítulo por cada sección de la plantilla: toma la guía, le agrega una escena
// y un desarrollo según el tono, y reemplaza los marcadores con los datos del formulario.
// En el MVP no se usa un modelo de lenguaje externo: los textos están en Narrativa.
@Service
public class GeneradorService {

    private static final String PARRAFO = "\n\n";

    public List<CapituloDto> generar(GeneracionRequest req) {
        // Las secciones se usan en su orden. Si la plantilla tiene menos secciones
        // que los capítulos pedidos, el libro tendrá tantos capítulos como secciones.
        List<SeccionDto> secciones = req.secciones().stream()
                .sorted(Comparator.comparingInt(SeccionDto::orden))
                .limit(req.numCapitulos())
                .toList();

        int total = secciones.size();
        List<String> escenas = elegirTextos(Narrativa.ESCENAS, total);
        Narrativa.Textos delTono = Narrativa.POR_TONO.get(req.tono());
        List<String> desarrollos = delTono == null ? List.of() : elegirTextos(delTono, total);

        List<CapituloDto> capitulos = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            SeccionDto seccion = secciones.get(i);
            String contenido = seccion.guia() + PARRAFO + escenas.get(i);
            if (!desarrollos.isEmpty()) {
                contenido += PARRAFO + desarrollos.get(i);
            }
            capitulos.add(new CapituloDto(i + 1, seccion.titulo(), reemplazar(contenido, req)));
        }
        return capitulos;
    }

    // Un texto por capítulo, sin repetir: uno de inicio, los intermedios mezclados al azar
    // (para que dos libros no salgan iguales) y uno de final.
    private List<String> elegirTextos(Narrativa.Textos textos, int total) {
        List<String> elegidos = new ArrayList<>();
        elegidos.add(mezclar(textos.inicio()).get(0));
        List<String> medio = mezclar(textos.medio());
        for (int i = 0; i < total - 2; i++) {
            elegidos.add(medio.get(i % medio.size()));
        }
        elegidos.add(mezclar(textos.fin()).get(0));
        return elegidos;
    }

    private List<String> mezclar(List<String> textos) {
        List<String> copia = new ArrayList<>(textos);
        Collections.shuffle(copia);
        return copia;
    }

    private String reemplazar(String texto, GeneracionRequest req) {
        return texto
                .replace("{protagonista}", req.protagonista())
                .replace("{tema}", req.tema())
                .replace("{tono}", req.tono());
    }
}
