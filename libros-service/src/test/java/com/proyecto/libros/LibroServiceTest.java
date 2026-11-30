package com.proyecto.libros;

import com.proyecto.libros.client.GeneradorClient;
import com.proyecto.libros.dto.CapituloDto;
import com.proyecto.libros.dto.LibroRequest;
import com.proyecto.libros.dto.LibroResponse;
import com.proyecto.libros.entity.EstadoLibro;
import com.proyecto.libros.entity.EstiloIlustracion;
import com.proyecto.libros.entity.Libro;
import com.proyecto.libros.entity.Plantilla;
import com.proyecto.libros.entity.SeccionPlantilla;
import com.proyecto.libros.exception.AccesoDenegadoException;
import com.proyecto.libros.exception.ConflictoException;
import com.proyecto.libros.exception.RecursoNoEncontradoException;
import com.proyecto.libros.exception.ReglaNegocioException;
import com.proyecto.libros.repository.EstiloRepository;
import com.proyecto.libros.repository.LibroRepository;
import com.proyecto.libros.repository.PlantillaRepository;
import com.proyecto.libros.service.LibroService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class LibroServiceTest {

    private LibroRepository libros;
    private PlantillaRepository plantillas;
    private EstiloRepository estilos;
    private GeneradorClient generador;
    private LibroService service;
    private Plantilla plantilla;
    private EstiloIlustracion estilo;

    @BeforeEach
    void preparar() {
        libros = mock(LibroRepository.class);
        plantillas = mock(PlantillaRepository.class);
        estilos = mock(EstiloRepository.class);
        generador = mock(GeneradorClient.class);
        service = new LibroService(libros, plantillas, estilos, generador);

        plantilla = new Plantilla("Aventura del héroe", "Aventura", null);
        plantilla.setId(1L);
        for (int i = 1; i <= 6; i++) {
            plantilla.agregarSeccion(new SeccionPlantilla(i, "Sección " + i, "{protagonista} y {tema}"));
        }
        estilo = new EstiloIlustracion("Acuarela", null);
        estilo.setId(1L);
    }

    private LibroRequest pedido(long plantillaId, int capitulos) {
        return new LibroRequest(plantillaId, 1L, "Sofía y el dragón miedoso", "Sofía", 7,
                "un dragón que le teme al fuego", "divertido", capitulos, "Para Sofía, de papá");
    }

    private void prepararCreacion() {
        when(plantillas.findById(1L)).thenReturn(Optional.of(plantilla));
        when(estilos.findById(1L)).thenReturn(Optional.of(estilo));
        when(libros.save(any(Libro.class))).thenAnswer(inv -> {
            Libro l = inv.getArgument(0);
            l.setId(10L);
            return l;
        });
    }

    private List<CapituloDto> capitulos(int cantidad) {
        return java.util.stream.IntStream.rangeClosed(1, cantidad)
                .mapToObj(i -> new CapituloDto(i, "Sección " + i, "Texto " + i))
                .toList();
    }

    @Test
    void crearConGeneradorDisponibleDejaElLibroGenerado() {
        prepararCreacion();
        when(generador.generar(any())).thenReturn(capitulos(6));

        LibroResponse resp = service.crear(5L, pedido(1L, 6));

        assertThat(resp.id()).isEqualTo(10L);
        assertThat(resp.estado()).isEqualTo("GENERADO");
        assertThat(resp.capitulos()).hasSize(6);
        assertThat(resp.plantilla()).isEqualTo("Aventura del héroe");
    }

    @Test
    void crearConGeneradorCaidoGuardaElLibroConError() {
        prepararCreacion();
        when(generador.generar(any())).thenThrow(new RuntimeException("Connection refused"));

        LibroResponse resp = service.crear(5L, pedido(1L, 6));

        assertThat(resp.estado()).isEqualTo("ERROR_GENERACION");
        assertThat(resp.capitulos()).isEmpty();
        verify(libros).save(any(Libro.class));     // el libro se guarda igual
    }

    @Test
    void reintentarUnLibroConErrorLoDejaGenerado() {
        Libro libro = new Libro(5L, plantilla, estilo);
        libro.setNumCapitulos(6);
        libro.setEstado(EstadoLibro.ERROR_GENERACION);
        when(libros.findById(10L)).thenReturn(Optional.of(libro));
        when(generador.generar(any())).thenReturn(capitulos(6));

        LibroResponse resp = service.reintentar(10L, 5L);

        assertThat(resp.estado()).isEqualTo("GENERADO");
        assertThat(resp.capitulos()).hasSize(6);
    }

    @Test
    void reintentarUnLibroYaGeneradoLanza409() {
        Libro libro = new Libro(5L, plantilla, estilo);
        libro.setEstado(EstadoLibro.GENERADO);
        when(libros.findById(10L)).thenReturn(Optional.of(libro));

        assertThatThrownBy(() -> service.reintentar(10L, 5L))
                .isInstanceOf(ConflictoException.class);
        verify(generador, never()).generar(any());
    }

    @Test
    void crearConPlantillaInexistenteLanza404() {
        when(plantillas.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.crear(5L, pedido(99L, 6)))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(libros, never()).save(any());
    }

    @Test
    void crearConMasCapitulosQueSeccionesLanza400() {
        when(plantillas.findById(1L)).thenReturn(Optional.of(plantilla));
        when(estilos.findById(1L)).thenReturn(Optional.of(estilo));
        assertThatThrownBy(() -> service.crear(5L, pedido(1L, 8)))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void otroUsuarioNoPuedeVerElLibro() {
        Libro libro = new Libro(5L, plantilla, estilo);
        when(libros.findById(10L)).thenReturn(Optional.of(libro));
        assertThatThrownBy(() -> service.obtener(10L, 6L))
                .isInstanceOf(AccesoDenegadoException.class);
    }
}
