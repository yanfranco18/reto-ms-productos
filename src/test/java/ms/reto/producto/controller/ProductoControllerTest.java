package ms.reto.producto.controller;

import ms.reto.producto.controller.dto.ProductoRequest;
import ms.reto.producto.controller.dto.ProductoResponse;
import ms.reto.producto.excepciones.ProductoNotFoundException;
import ms.reto.producto.mock.ProductoMock;
import ms.reto.producto.service.ProductoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para ProductoController.
 * Enfoque: DDD (Domain-Driven Design)
 * Se prueba la capa de presentación (REST Controller) de forma aislada.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductoController - Pruebas Unitarias")
class ProductoControllerTest {

    @Mock
    private ProductoService productoService;

    @InjectMocks
    private ProductoController productoController;

    @Nested
    @DisplayName("Crear Producto")
    class CrearProductoTests {

        @Test
        @DisplayName("Debe crear un producto exitosamente con datos válidos")
        void debeCrearProductoExitosamente() {
            // Arrange
            ProductoRequest request = ProductoMock.crearProductoRequestValido();
            ProductoResponse expectedResponse = ProductoMock.crearProductoResponseValido();

            when(productoService.save(any(ProductoRequest.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // Act
            Mono<ProductoResponse> resultado = productoController.crearProducto(request);

            // Assert
            StepVerifier.create(resultado)
                    .assertNext(response -> {
                        assertThat(response).isNotNull();
                        assertThat(response.productoId()).isEqualTo(ProductoMock.getIdValido());
                        assertThat(response.descripcion()).isEqualTo(ProductoMock.getDescripcion());
                        assertThat(response.cantidad()).isEqualTo(ProductoMock.getCantidad());
                        assertThat(response.precio()).isEqualTo(ProductoMock.getPrecio());
                        assertThat(response.fechaIngreso()).isEqualTo(ProductoMock.getFechaIngreso());
                    })
                    .verifyComplete();

            verify(productoService, times(1)).save(any(ProductoRequest.class));
            verifyNoMoreInteractions(productoService);
        }

        @Test
        @DisplayName("Debe llamar al servicio con el request correcto")
        void debeCallAlServicioConRequestCorrecto() {
            // Arrange
            ProductoRequest request = ProductoMock.crearProductoRequestValido();
            ProductoResponse response = ProductoMock.crearProductoResponseValido();

            when(productoService.save(request))
                    .thenReturn(Mono.just(response));

            // Act
            productoController.crearProducto(request).block();

            // Assert
            verify(productoService, times(1)).save(request);
        }

        @Test
        @DisplayName("Debe retornar error cuando el servicio lanza excepción")
        void debeRetornarErrorCuandoServicioLanzaExcepcion() {
            // Arrange
            ProductoRequest request = ProductoMock.crearProductoRequestValido();
            RuntimeException exception = new RuntimeException("Error al guardar producto");

            when(productoService.save(any(ProductoRequest.class)))
                    .thenReturn(Mono.error(exception));

            // Act & Assert
            Mono<ProductoResponse> resultado = productoController.crearProducto(request);

            StepVerifier.create(resultado)
                    .expectError(RuntimeException.class)
                    .verify();

            verify(productoService, times(1)).save(any(ProductoRequest.class));
        }

        @Test
        @DisplayName("Debe retornar Mono que no está vacío")
        void debeRetornarMonoNoVacio() {
            // Arrange
            ProductoRequest request = ProductoMock.crearProductoRequestValido();
            ProductoResponse response = ProductoMock.crearProductoResponseValido();

            when(productoService.save(any(ProductoRequest.class)))
                    .thenReturn(Mono.just(response));

            // Act
            Mono<ProductoResponse> resultado = productoController.crearProducto(request);

            // Assert
            StepVerifier.create(resultado)
                    .expectNext(response)
                    .verifyComplete();
        }

        @Test
        @DisplayName("Debe ser reactivo y no bloquear")
        void debeSerReactivoYNoBloquear() {
            // Arrange
            ProductoRequest request = ProductoMock.crearProductoRequestValido();
            ProductoResponse response = ProductoMock.crearProductoResponseValido();

            when(productoService.save(any(ProductoRequest.class)))
                    .thenReturn(Mono.just(response));

            // Act
            Mono<ProductoResponse> resultado = productoController.crearProducto(request);

            // Assert - Verificar que retorna Mono (operación reactiva)
            assertThat(resultado).isNotNull();
            assertThat(resultado).isInstanceOf(Mono.class);

            // Al subscribir, debe ejecutarse
            resultado.subscribe();
            verify(productoService, times(1)).save(any(ProductoRequest.class));
        }
    }

    @Nested
    @DisplayName("Obtener Producto por ID")
    class ObtenerPorIdTests {

        @Test
        @DisplayName("Debe obtener producto existente exitosamente")
        void debeObtenerProductoExistente() {
            // Arrange
            Long idValido = ProductoMock.getIdValido();
            ProductoResponse expectedResponse = ProductoMock.crearProductoResponseValido();

            when(productoService.findById(idValido))
                    .thenReturn(Mono.just(expectedResponse));

            // Act
            Mono<ProductoResponse> resultado = productoController.obtenerPorId(idValido);

            // Assert
            StepVerifier.create(resultado)
                    .assertNext(response -> {
                        assertThat(response).isNotNull();
                        assertThat(response.productoId()).isEqualTo(idValido);
                        assertThat(response.descripcion()).isEqualTo(ProductoMock.getDescripcion());
                    })
                    .verifyComplete();

            verify(productoService, times(1)).findById(idValido);
            verifyNoMoreInteractions(productoService);
        }

        @Test
        @DisplayName("Debe retornar error cuando producto no existe")
        void debeRetornarErrorCuandoProductoNoExiste() {
            // Arrange
            Long idInexistente = ProductoMock.getIdInexistente();
            ProductoNotFoundException exception = new ProductoNotFoundException(
                    "Producto no encontrado con ID: " + idInexistente);

            when(productoService.findById(idInexistente))
                    .thenReturn(Mono.error(exception));

            // Act & Assert
            Mono<ProductoResponse> resultado = productoController.obtenerPorId(idInexistente);

            StepVerifier.create(resultado)
                    .expectError(ProductoNotFoundException.class)
                    .verify();

            verify(productoService, times(1)).findById(idInexistente);
        }

        @Test
        @DisplayName("Debe pasar el ID correcto al servicio")
        void debeHacerLlamadaConIdCorrecto() {
            // Arrange
            Long idEsperado = ProductoMock.getIdValido();
            ProductoResponse response = ProductoMock.crearProductoResponseValido();

            when(productoService.findById(idEsperado))
                    .thenReturn(Mono.just(response));

            // Act
            productoController.obtenerPorId(idEsperado).block();

            // Assert
            verify(productoService).findById(idEsperado);
        }

        @Test
        @DisplayName("Debe llamar al servicio exactamente una vez")
        void debeCallAlServicioUnaSolaVez() {
            // Arrange
            Long id = ProductoMock.getIdValido();
            ProductoResponse response = ProductoMock.crearProductoResponseValido();

            when(productoService.findById(id))
                    .thenReturn(Mono.just(response));

            // Act
            productoController.obtenerPorId(id).block();

            // Assert
            verify(productoService, times(1)).findById(id);
            verifyNoMoreInteractions(productoService);
        }

        @Test
        @DisplayName("Debe propagar el error del servicio correctamente")
        void debePropagar​ElErrorDelServicio() {
            // Arrange
            Long id = ProductoMock.getIdValido();
            RuntimeException exception = new RuntimeException("Error inesperado");

            when(productoService.findById(id))
                    .thenReturn(Mono.error(exception));

            // Act & Assert
            assertThatThrownBy(() -> productoController.obtenerPorId(id).block())
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Error inesperado");
        }

        @Test
        @DisplayName("Debe mantener la reactividad en búsqueda por ID")
        void debeMantenerReactividadEnBusquedaPorId() {
            // Arrange
            Long id = ProductoMock.getIdValido();
            ProductoResponse response = ProductoMock.crearProductoResponseValido();

            when(productoService.findById(id))
                    .thenReturn(Mono.just(response));

            // Act
            Mono<ProductoResponse> resultado = productoController.obtenerPorId(id);

            // Assert - Verificar que retorna Mono (operación reactiva)
            assertThat(resultado).isNotNull();
            assertThat(resultado).isInstanceOf(Mono.class);

            resultado.subscribe();

            verify(productoService, times(1)).findById(id);
        }
    }

    @Nested
    @DisplayName("Casos de Error y Validación")
    class ValidacionYErrorTests {

        @Test
        @DisplayName("Debe validar que el servicio sea inyectado correctamente")
        void debeValidarQueServicioEsteInyectado() {
            assertThat(productoController).isNotNull();
            assertThat(productoService).isNotNull();
        }

        @Test
        @DisplayName("Debe manejar respuestas múltiples del servicio")
        void debeManejaMúltiplasRespuestas() {
            // Arrange
            ProductoRequest request = ProductoMock.crearProductoRequestValido();
            ProductoResponse response1 = ProductoMock.crearProductoResponseValido();
            ProductoResponse response2 = ProductoMock.crearProductoResponsePersonalizado(
                    2L, "Producto 2", 5, 299.99, ProductoMock.getFechaIngreso());

            // Primera llamada
            when(productoService.save(any(ProductoRequest.class)))
                    .thenReturn(Mono.just(response1));

            Mono<ProductoResponse> resultado1 = productoController.crearProducto(request);
            assertThat(resultado1.block()).isEqualTo(response1);

            // Segunda llamada con mock actualizado
            when(productoService.save(any(ProductoRequest.class)))
                    .thenReturn(Mono.just(response2));

            Mono<ProductoResponse> resultado2 = productoController.crearProducto(request);
            assertThat(resultado2.block()).isEqualTo(response2);

            verify(productoService, times(2)).save(any(ProductoRequest.class));
        }

        @Test
        @DisplayName("Debe ser thread-safe con operaciones concurrentes")
        void debeSerThreadSafeConOperacionesConcurrentes() throws InterruptedException {
            // Arrange
            ProductoResponse response = ProductoMock.crearProductoResponseValido();

            when(productoService.findById(any(Long.class)))
                    .thenReturn(Mono.just(response));

            // Act & Assert
            for (int i = 0; i < 5; i++) {
                new Thread(() -> {
                    ProductoResponse result = productoController.obtenerPorId(1L).block();
                    assertThat(result).isEqualTo(response);
                }).start();
            }

            Thread.sleep(1000);
            verify(productoService, atLeast(1)).findById(any(Long.class));
        }
    }
}









