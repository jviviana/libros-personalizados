package com.proyecto.libros.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

// TABLA A (principal): plantillas. Una plantilla tiene muchas secciones y muchos libros.
@Entity
@Table(name = "plantillas")
@Getter
@Setter
@NoArgsConstructor
public class Plantilla {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(nullable = false, length = 50)
    private String genero;

    @Column(length = 300)
    private String descripcion;

    // Lado "uno" de la relación con secciones_plantilla. Si se borra la plantilla,
    // JPA borra también sus secciones (cascade + orphanRemoval).
    @OneToMany(mappedBy = "plantilla", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden")
    private List<SeccionPlantilla> secciones = new ArrayList<>();

    public Plantilla(String nombre, String genero, String descripcion) {
        this.nombre = nombre;
        this.genero = genero;
        this.descripcion = descripcion;
    }

    public void agregarSeccion(SeccionPlantilla s) {
        s.setPlantilla(this);
        secciones.add(s);
    }
}
