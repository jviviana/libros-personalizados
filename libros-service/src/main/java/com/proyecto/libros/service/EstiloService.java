package com.proyecto.libros.service;

import com.proyecto.libros.dto.EstiloRequest;
import com.proyecto.libros.dto.EstiloResponse;
import com.proyecto.libros.entity.EstiloIlustracion;
import com.proyecto.libros.exception.ConflictoException;
import com.proyecto.libros.exception.RecursoNoEncontradoException;
import com.proyecto.libros.repository.EstiloRepository;
import com.proyecto.libros.repository.LibroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EstiloService {

    private final EstiloRepository estilos;
    private final LibroRepository libros;

    public EstiloService(EstiloRepository estilos, LibroRepository libros) {
        this.estilos = estilos;
        this.libros = libros;
    }

    @Transactional(readOnly = true)
    public List<EstiloResponse> listar() {
        return estilos.findAllByOrderByIdAsc().stream().map(EstiloResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public EstiloResponse obtener(Long id) {
        return EstiloResponse.de(buscar(id));
    }

    @Transactional
    public EstiloResponse crear(EstiloRequest req) {
        if (estilos.existsByNombreIgnoreCase(req.nombre().trim())) {
            throw new ConflictoException("Ya existe un estilo llamado " + req.nombre());
        }
        return EstiloResponse.de(estilos.save(new EstiloIlustracion(req.nombre().trim(), req.descripcion())));
    }

    @Transactional
    public EstiloResponse actualizar(Long id, EstiloRequest req) {
        EstiloIlustracion estilo = buscar(id);
        if (estilos.existsByNombreIgnoreCaseAndIdNot(req.nombre().trim(), id)) {
            throw new ConflictoException("Ya existe un estilo llamado " + req.nombre());
        }
        estilo.setNombre(req.nombre().trim());
        estilo.setDescripcion(req.descripcion());
        return EstiloResponse.de(estilo);
    }

    @Transactional
    public void eliminar(Long id) {
        EstiloIlustracion estilo = buscar(id);
        if (libros.existsByEstiloId(id)) {
            throw new ConflictoException("No se puede eliminar el estilo: hay libros que lo usan");
        }
        estilos.delete(estilo);
    }

    private EstiloIlustracion buscar(Long id) {
        return estilos.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Estilo", id));
    }
}
