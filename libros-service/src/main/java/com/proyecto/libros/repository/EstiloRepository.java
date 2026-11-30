package com.proyecto.libros.repository;

import com.proyecto.libros.entity.EstiloIlustracion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EstiloRepository extends JpaRepository<EstiloIlustracion, Long> {

    List<EstiloIlustracion> findAllByOrderByIdAsc();

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
