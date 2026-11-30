package com.proyecto.libros.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Tabla capitulos, con llave foránea libro_id -> libros.
@Entity
@Table(name = "capitulos",
        uniqueConstraints = @UniqueConstraint(columnNames = {"libro_id", "numero"}))
@Getter
@Setter
@NoArgsConstructor
public class Capitulo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "libro_id")
    private Libro libro;

    @Column(nullable = false)
    private int numero;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenido;

    public Capitulo(int numero, String titulo, String contenido) {
        this.numero = numero;
        this.titulo = titulo;
        this.contenido = contenido;
    }
}
