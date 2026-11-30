package com.proyecto.libros.repository;

import com.proyecto.libros.entity.SeccionPlantilla;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeccionRepository extends JpaRepository<SeccionPlantilla, Long> {

    boolean existsByPlantillaIdAndOrden(Long plantillaId, int orden);

    boolean existsByPlantillaIdAndOrdenAndIdNot(Long plantillaId, int orden, Long id);
}
