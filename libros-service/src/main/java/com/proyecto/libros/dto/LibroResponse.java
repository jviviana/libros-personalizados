package com.proyecto.libros.dto;

import com.proyecto.libros.entity.Libro;

import java.time.LocalDateTime;
import java.util.List;

// Libro completo con sus capítulos. Incluye el nombre de la plantilla y del estilo
// para que el front-end pueda mostrarlos en el listado sin hacer otra petición.
public record LibroResponse(Long id, String titulo,
                            Long plantillaId, String plantilla,
                            Long estiloId, String estilo,
                            String protagonista, int edadLector, String tema, String tono,
                            int numCapitulos, String dedicatoria, String estado,
                            LocalDateTime creadoEn, List<CapituloDto> capitulos) {

    public static LibroResponse de(Libro l) {
        return new LibroResponse(l.getId(), l.getTitulo(),
                l.getPlantilla().getId(), l.getPlantilla().getNombre(),
                l.getEstilo().getId(), l.getEstilo().getNombre(),
                l.getProtagonista(), l.getEdadLector(), l.getTema(), l.getTono(),
                l.getNumCapitulos(), l.getDedicatoria(), l.getEstado().name(),
                l.getCreadoEn(), l.getCapitulos().stream().map(CapituloDto::de).toList());
    }
}
