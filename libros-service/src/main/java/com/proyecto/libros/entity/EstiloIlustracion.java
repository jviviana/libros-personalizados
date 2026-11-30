package com.proyecto.libros.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// TABLA B (principal): estilos_ilustracion. Un estilo tiene muchos libros.
@Entity
@Table(name = "estilos_ilustracion")
@Getter
@Setter
@NoArgsConstructor
public class EstiloIlustracion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String nombre;

    @Column(length = 300)
    private String descripcion;

    public EstiloIlustracion(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }
}
