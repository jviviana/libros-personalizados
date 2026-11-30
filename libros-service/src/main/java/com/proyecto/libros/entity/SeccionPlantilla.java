package com.proyecto.libros.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// TABLA D: secciones_plantilla, con llave foránea plantilla_id -> plantillas.
// Cada sección es el "esqueleto" de un capítulo. La guía lleva marcadores
// {protagonista}, {tema} y {tono} que el generador reemplaza.
@Entity
@Table(name = "secciones_plantilla",
        uniqueConstraints = @UniqueConstraint(columnNames = {"plantilla_id", "orden"}))
@Getter
@Setter
@NoArgsConstructor
public class SeccionPlantilla {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "plantilla_id")
    private Plantilla plantilla;

    @Column(nullable = false)
    private int orden;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false, length = 500)
    private String guia;

    public SeccionPlantilla(int orden, String titulo, String guia) {
        this.orden = orden;
        this.titulo = titulo;
        this.guia = guia;
    }
}
