package com.proyecto.libros.service;

import com.proyecto.libros.dto.PlantillaRequest;
import com.proyecto.libros.dto.PlantillaResponse;
import com.proyecto.libros.dto.SeccionRequest;
import com.proyecto.libros.dto.SeccionResponse;
import com.proyecto.libros.entity.Plantilla;
import com.proyecto.libros.entity.SeccionPlantilla;
import com.proyecto.libros.exception.ConflictoException;
import com.proyecto.libros.exception.RecursoNoEncontradoException;
import com.proyecto.libros.repository.LibroRepository;
import com.proyecto.libros.repository.PlantillaRepository;
import com.proyecto.libros.repository.SeccionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Plantillas y sus secciones (una sección no existe sin su plantilla).
@Service
public class PlantillaService {

    private final PlantillaRepository plantillas;
    private final SeccionRepository secciones;
    private final LibroRepository libros;

    public PlantillaService(PlantillaRepository plantillas, SeccionRepository secciones,
                            LibroRepository libros) {
        this.plantillas = plantillas;
        this.secciones = secciones;
        this.libros = libros;
    }

    // ---------- Plantillas ----------

    @Transactional(readOnly = true)
    public List<PlantillaResponse> listar() {
        return plantillas.findAllByOrderByIdAsc().stream().map(PlantillaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public PlantillaResponse obtener(Long id) {
        return PlantillaResponse.de(buscar(id));
    }

    @Transactional
    public PlantillaResponse crear(PlantillaRequest req) {
        if (plantillas.existsByNombreIgnoreCase(req.nombre().trim())) {
            throw new ConflictoException("Ya existe una plantilla llamada " + req.nombre());
        }
        Plantilla nueva = new Plantilla(req.nombre().trim(), req.genero().trim(), req.descripcion());
        return PlantillaResponse.de(plantillas.save(nueva));
    }

    @Transactional
    public PlantillaResponse actualizar(Long id, PlantillaRequest req) {
        Plantilla plantilla = buscar(id);
        if (plantillas.existsByNombreIgnoreCaseAndIdNot(req.nombre().trim(), id)) {
            throw new ConflictoException("Ya existe una plantilla llamada " + req.nombre());
        }
        plantilla.setNombre(req.nombre().trim());
        plantilla.setGenero(req.genero().trim());
        plantilla.setDescripcion(req.descripcion());
        return PlantillaResponse.de(plantilla);
    }

    @Transactional
    public void eliminar(Long id) {
        Plantilla plantilla = buscar(id);
        if (libros.existsByPlantillaId(id)) {
            throw new ConflictoException("No se puede eliminar la plantilla: hay libros que la usan");
        }
        plantillas.delete(plantilla);   // sus secciones se borran en cascada
    }

    // ---------- Secciones ----------

    @Transactional(readOnly = true)
    public List<SeccionResponse> listarSecciones(Long plantillaId) {
        return buscar(plantillaId).getSecciones().stream().map(SeccionResponse::de).toList();
    }

    @Transactional
    public SeccionResponse agregarSeccion(Long plantillaId, SeccionRequest req) {
        Plantilla plantilla = buscar(plantillaId);
        if (secciones.existsByPlantillaIdAndOrden(plantillaId, req.orden())) {
            throw new ConflictoException("La plantilla ya tiene una sección con orden " + req.orden());
        }
        SeccionPlantilla seccion = new SeccionPlantilla(req.orden(), req.titulo().trim(), req.guia().trim());
        plantilla.agregarSeccion(seccion);
        return SeccionResponse.de(secciones.save(seccion));
    }

    @Transactional
    public SeccionResponse actualizarSeccion(Long id, SeccionRequest req) {
        SeccionPlantilla seccion = buscarSeccion(id);
        Long plantillaId = seccion.getPlantilla().getId();
        if (secciones.existsByPlantillaIdAndOrdenAndIdNot(plantillaId, req.orden(), id)) {
            throw new ConflictoException("La plantilla ya tiene una sección con orden " + req.orden());
        }
        seccion.setOrden(req.orden());
        seccion.setTitulo(req.titulo().trim());
        seccion.setGuia(req.guia().trim());
        return SeccionResponse.de(seccion);
    }

    @Transactional
    public void eliminarSeccion(Long id) {
        SeccionPlantilla seccion = buscarSeccion(id);
        seccion.getPlantilla().getSecciones().remove(seccion);   // orphanRemoval la borra
    }

    // ---------- Auxiliares ----------

    private Plantilla buscar(Long id) {
        return plantillas.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Plantilla", id));
    }

    private SeccionPlantilla buscarSeccion(Long id) {
        return secciones.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Sección", id));
    }
}
