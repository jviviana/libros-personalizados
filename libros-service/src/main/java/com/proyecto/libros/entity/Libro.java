package com.proyecto.libros.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// TABLA C (relación): libros, con llaves foráneas a plantillas (A) y estilos_ilustracion (B).
@Entity
@Table(name = "libros")
@Getter
@Setter
@NoArgsConstructor
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Referencia LÓGICA al usuario: no es llave foránea porque la tabla usuarios
    // vive en otra base de datos (usuarios_db), que es de otro microservicio.
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "plantilla_id")
    private Plantilla plantilla;                       // FK a plantillas (A)

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "estilo_id")
    private EstiloIlustracion estilo;                  // FK a estilos_ilustracion (B)

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 80)
    private String protagonista;

    // @Min/@Max hacen que Hibernate cree el CHECK (edad_lector BETWEEN 1 AND 99)
    @Min(1) @Max(99)
    @Column(name = "edad_lector", nullable = false)
    private int edadLector;

    @Column(nullable = false, length = 300)
    private String tema;

    @Column(nullable = false, length = 30)
    private String tono;

    @Min(3) @Max(12)
    @Column(name = "num_capitulos", nullable = false)
    private int numCapitulos;

    @Column(length = 300)
    private String dedicatoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private EstadoLibro estado = EstadoLibro.PENDIENTE;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    // Un libro tiene muchos capítulos; al borrar el libro se borran sus capítulos.
    @OneToMany(mappedBy = "libro", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("numero")
    private List<Capitulo> capitulos = new ArrayList<>();

    public Libro(Long usuarioId, Plantilla plantilla, EstiloIlustracion estilo) {
        this.usuarioId = usuarioId;
        this.plantilla = plantilla;
        this.estilo = estilo;
    }

    public void agregarCapitulo(Capitulo c) {
        c.setLibro(this);
        capitulos.add(c);
    }
}
