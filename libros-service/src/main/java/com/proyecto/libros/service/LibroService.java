package com.proyecto.libros.service;

import com.proyecto.libros.dto.LibroRequest;
import com.proyecto.libros.dto.LibroResponse;
import com.proyecto.libros.entity.EstiloIlustracion;
import com.proyecto.libros.entity.Libro;
import com.proyecto.libros.entity.Plantilla;
import com.proyecto.libros.exception.AccesoDenegadoException;
import com.proyecto.libros.exception.RecursoNoEncontradoException;
import com.proyecto.libros.exception.ReglaNegocioException;
import com.proyecto.libros.repository.EstiloRepository;
import com.proyecto.libros.repository.LibroRepository;
import com.proyecto.libros.repository.PlantillaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Todas las operaciones siguen el mismo patrón:
// buscar -> validar que el libro es del usuario -> operar -> devolver el DTO.
@Service
public class LibroService {

    private final LibroRepository libros;
    private final PlantillaRepository plantillas;
    private final EstiloRepository estilos;

    public LibroService(LibroRepository libros, PlantillaRepository plantillas, EstiloRepository estilos) {
        this.libros = libros;
        this.plantillas = plantillas;
        this.estilos = estilos;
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
        // Fase 3: aquí se llamará a generador-service (con Circuit Breaker) para crear los capítulos.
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
