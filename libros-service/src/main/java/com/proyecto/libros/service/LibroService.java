package com.proyecto.libros.service;

import com.proyecto.libros.client.GeneradorClient;
import com.proyecto.libros.dto.CapituloDto;
import com.proyecto.libros.dto.GeneracionRequest;
import com.proyecto.libros.dto.LibroRequest;
import com.proyecto.libros.dto.LibroResponse;
import com.proyecto.libros.dto.SeccionGeneracionDto;
import com.proyecto.libros.entity.Capitulo;
import com.proyecto.libros.entity.EstadoLibro;
import com.proyecto.libros.entity.EstiloIlustracion;
import com.proyecto.libros.entity.Libro;
import com.proyecto.libros.entity.Plantilla;
import com.proyecto.libros.exception.AccesoDenegadoException;
import com.proyecto.libros.exception.ConflictoException;
import com.proyecto.libros.exception.RecursoNoEncontradoException;
import com.proyecto.libros.exception.ReglaNegocioException;
import com.proyecto.libros.repository.EstiloRepository;
import com.proyecto.libros.repository.LibroRepository;
import com.proyecto.libros.repository.PlantillaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Todas las operaciones siguen el mismo patrón:
// buscar -> validar que el libro es del usuario -> operar -> devolver el DTO.
@Service
public class LibroService {

    private static final Logger log = LoggerFactory.getLogger(LibroService.class);

    private final LibroRepository libros;
    private final PlantillaRepository plantillas;
    private final EstiloRepository estilos;
    private final GeneradorClient generador;

    public LibroService(LibroRepository libros, PlantillaRepository plantillas, EstiloRepository estilos,
                        GeneradorClient generador) {
        this.libros = libros;
        this.plantillas = plantillas;
        this.estilos = estilos;
        this.generador = generador;
    }

    @Transactional(readOnly = true)
    public List<LibroResponse> listarPorUsuario(Long usuarioId) {
        return libros.findByUsuarioIdOrderByIdDesc(usuarioId).stream().map(LibroResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public LibroResponse obtener(Long id, Long usuarioId) {
        return LibroResponse.de(buscarDelUsuario(id, usuarioId));
    }

    @Transactional
    public LibroResponse crear(Long usuarioId, LibroRequest req) {
        Plantilla plantilla = buscarPlantilla(req.plantillaId());
        EstiloIlustracion estilo = buscarEstilo(req.estiloId());
        validarCapitulos(plantilla, req.numCapitulos());

        Libro libro = new Libro(usuarioId, plantilla, estilo);
        copiarFicha(req, libro);
        libro = libros.save(libro);     // queda en estado PENDIENTE
        generarCapitulos(libro);        // pasa a GENERADO o a ERROR_GENERACION
        return LibroResponse.de(libro);
    }

    // Solo se puede reintentar un libro que todavía no tiene sus capítulos.
    @Transactional
    public LibroResponse reintentar(Long id, Long usuarioId) {
        Libro libro = buscarDelUsuario(id, usuarioId);
        if (libro.getEstado() == EstadoLibro.GENERADO) {
            throw new ConflictoException("El libro ya está generado; no hace falta reintentar");
        }
        generarCapitulos(libro);
        return LibroResponse.de(libro);
    }

    @Transactional
    public LibroResponse actualizar(Long id, Long usuarioId, LibroRequest req) {
        Libro libro = buscarDelUsuario(id, usuarioId);
        Plantilla plantilla = buscarPlantilla(req.plantillaId());
        validarCapitulos(plantilla, req.numCapitulos());
        libro.setPlantilla(plantilla);
        libro.setEstilo(buscarEstilo(req.estiloId()));
        copiarFicha(req, libro);
        return LibroResponse.de(libro);
    }

    @Transactional
    public void eliminar(Long id, Long usuarioId) {
        libros.delete(buscarDelUsuario(id, usuarioId));   // sus capítulos se borran en cascada
    }

    // ---------- Auxiliares ----------

    // Le pide los capítulos a generador-service. Si falla (apagado, lento o Circuit Breaker
    // abierto), el libro se guarda igual con ERROR_GENERACION para poder reintentar.
    private void generarCapitulos(Libro libro) {
        List<SeccionGeneracionDto> secciones = libro.getPlantilla().getSecciones().stream()
                .map(s -> new SeccionGeneracionDto(s.getOrden(), s.getTitulo(), s.getGuia()))
                .toList();
        GeneracionRequest req = new GeneracionRequest(libro.getProtagonista(), libro.getTema(),
                libro.getTono(), libro.getNumCapitulos(), secciones);
        try {
            List<CapituloDto> capitulos = generador.generar(req);
            capitulos.forEach(c -> libro.agregarCapitulo(new Capitulo(c.numero(), c.titulo(), c.contenido())));
            libro.setEstado(EstadoLibro.GENERADO);
        } catch (RuntimeException e) {
            log.warn("No se pudo generar el libro {}: {}", libro.getId(), e.getMessage());
            libro.setEstado(EstadoLibro.ERROR_GENERACION);
        }
    }

    private Libro buscarDelUsuario(Long id, Long usuarioId) {
        Libro libro = libros.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Libro", id));
        if (!libro.getUsuarioId().equals(usuarioId)) {
            throw new AccesoDenegadoException("Este libro pertenece a otro usuario");
        }
        return libro;
    }

    private Plantilla buscarPlantilla(Long id) {
        return plantillas.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Plantilla", id));
    }

    private EstiloIlustracion buscarEstilo(Long id) {
        return estilos.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Estilo", id));
    }

    // Cada capítulo sale de una sección de la plantilla: no se pueden pedir más capítulos que secciones.
    private void validarCapitulos(Plantilla plantilla, int numCapitulos) {
        int disponibles = plantilla.getSecciones().size();
        if (numCapitulos > disponibles) {
            throw new ReglaNegocioException("La plantilla '" + plantilla.getNombre() + "' solo tiene "
                    + disponibles + " secciones; pide como máximo " + disponibles + " capítulos");
        }
    }

    private void copiarFicha(LibroRequest req, Libro libro) {
        libro.setTitulo(req.titulo().trim());
        libro.setProtagonista(req.protagonista().trim());
        libro.setEdadLector(req.edadLector());
        libro.setTema(req.tema().trim());
        libro.setTono(req.tono());
        libro.setNumCapitulos(req.numCapitulos());
        libro.setDedicatoria(req.dedicatoria() == null || req.dedicatoria().isBlank()
                ? null : req.dedicatoria().trim());
    }
}
