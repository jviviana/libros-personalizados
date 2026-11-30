package com.proyecto.libros.repository;

import com.proyecto.libros.entity.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    // Los libros de un usuario, del más reciente al más antiguo.
    List<Libro> findByUsuarioIdOrderByIdDesc(Long usuarioId);

    // Para no borrar una plantilla o un estilo que algún libro está usando.
    boolean existsByPlantillaId(Long plantillaId);

    boolean existsByEstiloId(Long estiloId);
}
