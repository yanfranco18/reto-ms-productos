package ms.reto.producto.service.impl;

import ms.reto.producto.controller.dto.ProductoRequest;
import ms.reto.producto.controller.dto.ProductoResponse;
import ms.reto.producto.excepciones.ProductoNotFoundException;
import ms.reto.producto.mapper.ProductoMapper;
import ms.reto.producto.mock.ProductoMock;
import ms.reto.producto.repositorio.ProductoRepositorio;
import ms.reto.producto.repositorio.model.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.inOrder;

/**
 * Pruebas unitarias para ProductoServiceImpl.
 * Enfoque: DDD (Domain-Driven Design)
 * Se prueba la lógica de negocio (Service) de forma aislada.
 * Se mockean las dependencias externas (Repositorio y Mapper).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductoServiceImpl - Pruebas Unitarias de Lógica de Negocio")
class ProductoServiceImplTest {

    @Mock
    private ProductoRepositorio productoRepositorio;

    @Mock
    private ProductoMapper productoMapper;

    @InjectMocks
    private ProductoServiceImpl productoService;

    @Nested
    @DisplayName("Guardar Producto (save)")
    class SaveProductoTests {

        @Test
        @DisplayName("Debe guardar un producto exitosamente")
        void debeGuardarProductoExitosamente() {
            // Arrange
            ProductoRequest request = ProductoMock.crearProductoRequestValido();
            Producto productoParaGuardar = ProductoMock.crearProductoSinId();
            Producto productoGuardado = ProductoMock.crearProductoValido();
            ProductoResponse expectedResponse = ProductoMock.crearProductoResponseValido();

            when(productoMapper.toEntity(request)).thenReturn(productoParaGuardar);
            when(productoRepositorio.save(productoParaGuardar)).thenReturn(Mono.just(productoGuardado));
            when(productoMapper.toResponse(productoGuardado)).thenReturn(expectedResponse);

            // Act
            Mono<ProductoResponse> resultado = productoService.save(request);

            // Assert
            StepVerifier.create(resultado)
                    .assertNext(response -> {
                        assertThat(response).isNotNull();
                        assertThat(response.productoId()).isEqualTo(ProductoMock.getIdValido());
                        assertThat(response.descripcion()).isEqualTo(ProductoMock.getDescripcion());
                        assertThat(response.cantidad()).isEqualTo(ProductoMock.getCantidad());
                        assertThat(response.precio()).isEqualTo(ProductoMock.getPrecio());
                    })
                    .verifyComplete();

            verify(productoMapper, times(1)).toEntity(request);
            verify(productoRepositorio, times(1)).save(any(Producto.class));
            verify(productoMapper, times(1)).toResponse(productoGuardado);
        }

        @Test
        @DisplayName("Debe mapear correctamente el request a entidad")
        void debeMapearCorrectamenteRequestAEntidad() {
            // Arrange
            ProductoRequest request = ProductoMock.crearProductoRequestValido();
            Producto producto = ProductoMock.crearProductoSinId();
            Producto productoGuardado = ProductoMock.crearProductoValido();
            ProductoResponse response = ProductoMock.crearProductoResponseValido();

            when(productoMapper.toEntity(request)).thenReturn(producto);
            when(productoRepositorio.save(producto)).thenReturn(Mono.just(productoGuardado));
            when(productoMapper.toResponse(productoGuardado)).thenReturn(response);

            // Act
            productoService.save(request).block();

            // Assert
            verify(productoMapper).toEntity(request);
            verify(productoMapper).toResponse(any(Producto.class));
        }

        @Test
        @DisplayName("Debe llamar al repositorio con el producto mapeado")
        void debeCallAlRepositorioConProductoMapeado() {
            // Arrange
            ProductoRequest request = ProductoMock.crearProductoRequestValido();
            Producto producto = ProductoMock.crearProductoSinId();
            Producto productoGuardado = ProductoMock.crearProductoValido();
            ProductoResponse response = ProductoMock.crearProductoResponseValido();

            when(productoMapper.toEntity(request)).thenReturn(producto);
            when(productoRepositorio.save(producto)).thenReturn(Mono.just(productoGuardado));
            when(productoMapper.toResponse(productoGuardado)).thenReturn(response);

            // Act
            productoService.save(request).block();

            // Assert
            verify(productoRepositorio, times(1)).save(producto);
        }

        @Test
        @DisplayName("Debe mapear la entidad guardada a response")
        void debeMapearEntidadGuardadaAResponse() {
            // Arrange
            ProductoRequest request = ProductoMock.crearProductoRequestValido();
            Producto producto = ProductoMock.crearProductoSinId();
            Producto productoGuardado = ProductoMock.crearProductoValido();
            ProductoResponse response = ProductoMock.crearProductoResponseValido();

            when(productoMapper.toEntity(request)).thenReturn(producto);
            when(productoRepositorio.save(producto)).thenReturn(Mono.just(productoGuardado));
            when(productoMapper.toResponse(productoGuardado)).thenReturn(response);

            // Act
            productoService.save(request).block();

            // Assert
            verify(productoMapper).toResponse(productoGuardado);
        }

        @Test
        @DisplayName("Debe retornar Mono reactivo (no bloqueante)")
        void debeRetornarMonoReactivo() {
            // Arrange
            ProductoRequest request = ProductoMock.crearProductoRequestValido();
            Producto producto = ProductoMock.crearProductoSinId();
            Producto productoGuardado = ProductoMock.crearProductoValido();
            ProductoResponse response = ProductoMock.crearProductoResponseValido();

            when(productoMapper.toEntity(request)).thenReturn(producto);
            when(productoRepositorio.save(producto)).thenReturn(Mono.just(productoGuardado));
            when(productoMapper.toResponse(productoGuardado)).thenReturn(response);

            // Act
            Mono<ProductoResponse> resultado = productoService.save(request);

            // Assert - No se ejecuta hasta que se subscribe
            verify(productoRepositorio, never()).save(any());
            resultado.subscribe();
            verify(productoRepositorio, times(1)).save(any());
        }

        @Test
        @DisplayName("Debe propagar error del repositorio")
        void debePropagarErrorDelRepositorio() {
            // Arrange
            ProductoRequest request = ProductoMock.crearProductoRequestValido();
            Producto producto = ProductoMock.crearProductoSinId();
            RuntimeException exception = new RuntimeException("Error al guardar en BD");

            when(productoMapper.toEntity(request)).thenReturn(producto);
            when(productoRepositorio.save(producto)).thenReturn(Mono.error(exception));

            // Act & Assert
            StepVerifier.create(productoService.save(request))
                    .expectError(RuntimeException.class)
                    .verify();

            verify(productoRepositorio).save(any());
        }

        @Test
        @DisplayName("Debe ejecutar la cadena de operaciones en orden correcto")
        void debeEjecutarCadenaEnOrdenCorrecto() {
            // Arrange
            ProductoRequest request = ProductoMock.crearProductoRequestValido();
            Producto producto = ProductoMock.crearProductoSinId();
            Producto productoGuardado = ProductoMock.crearProductoValido();
            ProductoResponse response = ProductoMock.crearProductoResponseValido();

            when(productoMapper.toEntity(request)).thenReturn(producto);
            when(productoRepositorio.save(producto)).thenReturn(Mono.just(productoGuardado));
            when(productoMapper.toResponse(productoGuardado)).thenReturn(response);

            // Act
            productoService.save(request).block();

            // Assert - Verificar el orden de las llamadas
            InOrder inOrder = inOrder(productoMapper, productoRepositorio);
            inOrder.verify(productoMapper).toEntity(request);
            inOrder.verify(productoRepositorio).save(any());
            inOrder.verify(productoMapper).toResponse(any());
        }

        @Test
        @DisplayName("Debe retornar la respuesta exacta mapeada")
        void debeRetornarRespuestaExactaMapeada() {
            // Arrange
            ProductoRequest request = ProductoMock.crearProductoRequestValido();
            Producto producto = ProductoMock.crearProductoSinId();
            Producto productoGuardado = ProductoMock.crearProductoValido();
            ProductoResponse expectedResponse = ProductoMock.crearProductoResponseValido();

            when(productoMapper.toEntity(request)).thenReturn(producto);
            when(productoRepositorio.save(producto)).thenReturn(Mono.just(productoGuardado));
            when(productoMapper.toResponse(productoGuardado)).thenReturn(expectedResponse);

            // Act
            Mono<ProductoResponse> resultado = productoService.save(request);

            // Assert
            StepVerifier.create(resultado)
                    .expectNext(expectedResponse)
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("Buscar Producto por ID (findById)")
    class FindByIdTests {

        @Test
        @DisplayName("Debe encontrar un producto existente")
        void debeEncontrarProductoExistente() {
            // Arrange
            Long id = ProductoMock.getIdValido();
            Producto producto = ProductoMock.crearProductoValido();
            ProductoResponse expectedResponse = ProductoMock.crearProductoResponseValido();

            when(productoRepositorio.findById(id)).thenReturn(Mono.just(producto));
            when(productoMapper.toResponse(producto)).thenReturn(expectedResponse);

            // Act
            Mono<ProductoResponse> resultado = productoService.findById(id);

            // Assert
            StepVerifier.create(resultado)
                    .assertNext(response -> {
                        assertThat(response).isNotNull();
                        assertThat(response.productoId()).isEqualTo(id);
                        assertThat(response.descripcion()).isEqualTo(ProductoMock.getDescripcion());
                    })
                    .verifyComplete();

            verify(productoRepositorio, times(1)).findById(id);
            verify(productoMapper, times(1)).toResponse(producto);
        }

        @Test
        @DisplayName("Debe lanzar ProductoNotFoundException cuando no existe")
        void debeLanzarExcepcionCuandoNoExiste() {
            // Arrange
            Long idInexistente = ProductoMock.getIdInexistente();

            when(productoRepositorio.findById(idInexistente))
                    .thenReturn(Mono.empty());

            // Act & Assert
            StepVerifier.create(productoService.findById(idInexistente))
                    .expectError(ProductoNotFoundException.class)
                    .verify();

            verify(productoRepositorio).findById(idInexistente);
            verify(productoMapper, never()).toResponse(any());
        }

        @Test
        @DisplayName("Debe mapear el producto encontrado a response")
        void debeMapearProductoEncontradoAResponse() {
            // Arrange
            Long id = ProductoMock.getIdValido();
            Producto producto = ProductoMock.crearProductoValido();
            ProductoResponse response = ProductoMock.crearProductoResponseValido();

            when(productoRepositorio.findById(id)).thenReturn(Mono.just(producto));
            when(productoMapper.toResponse(producto)).thenReturn(response);

            // Act
            productoService.findById(id).block();

            // Assert
            verify(productoMapper).toResponse(producto);
        }

        @Test
        @DisplayName("Debe pasar el ID correcto al repositorio")
        void debePassArIdCorrectoAlRepositorio() {
            // Arrange
            Long id = ProductoMock.getIdValido();
            Producto producto = ProductoMock.crearProductoValido();
            ProductoResponse response = ProductoMock.crearProductoResponseValido();

            when(productoRepositorio.findById(id)).thenReturn(Mono.just(producto));
            when(productoMapper.toResponse(producto)).thenReturn(response);

            // Act
            productoService.findById(id).block();

            // Assert
            verify(productoRepositorio).findById(id);
        }

        @Test
        @DisplayName("Debe retornar Mono reactivo")
        void debeRetornarMonoReactivo() {
            // Arrange
            Long id = ProductoMock.getIdValido();
            Producto producto = ProductoMock.crearProductoValido();
            ProductoResponse response = ProductoMock.crearProductoResponseValido();

            when(productoRepositorio.findById(id)).thenReturn(Mono.just(producto));
            when(productoMapper.toResponse(producto)).thenReturn(response);

            // Act
            Mono<ProductoResponse> resultado = productoService.findById(id);

            // Assert - Verificar que es Mono (operación reactiva)
            assertThat(resultado).isNotNull();
            assertThat(resultado).isInstanceOf(Mono.class);

            resultado.subscribe();
            verify(productoRepositorio, times(1)).findById(id);
        }

        @Test
        @DisplayName("Debe usar switchIfEmpty para manejar producto no encontrado")
        void debeUsarSwitchIfEmptyParaManejarNoEncontrado() {
            // Arrange
            Long id = 999L;

            when(productoRepositorio.findById(id))
                    .thenReturn(Mono.empty());

            // Act & Assert
            StepVerifier.create(productoService.findById(id))
                    .expectErrorMatches(error ->
                            error instanceof ProductoNotFoundException &&
                            error.getMessage().contains("Producto no encontrado con ID: " + id))
                    .verify();
        }

        @Test
        @DisplayName("Debe propagar error del repositorio")
        void debePropagarErrorDelRepositorio() {
            // Arrange
            Long id = ProductoMock.getIdValido();
            RuntimeException exception = new RuntimeException("Error de conexión");

            when(productoRepositorio.findById(id))
                    .thenReturn(Mono.error(exception));

            // Act & Assert
            StepVerifier.create(productoService.findById(id))
                    .expectError(RuntimeException.class)
                    .verify();
        }

        @Test
        @DisplayName("Debe retornar respuesta idéntica mapeada del repositorio")
        void debeRetornarRespuestaIdenticaMapeada() {
            // Arrange
            Long id = ProductoMock.getIdValido();
            Producto producto = ProductoMock.crearProductoValido();
            ProductoResponse expectedResponse = ProductoMock.crearProductoResponseValido();

            when(productoRepositorio.findById(id)).thenReturn(Mono.just(producto));
            when(productoMapper.toResponse(producto)).thenReturn(expectedResponse);

            // Act
            Mono<ProductoResponse> resultado = productoService.findById(id);

            // Assert
            StepVerifier.create(resultado)
                    .expectNext(expectedResponse)
                    .verifyComplete();
        }

        @Test
        @DisplayName("Debe manejar múltiples búsquedas independientemente")
        void debeManejaMúltiplesBúsquedasIndependientemente() {
            // Arrange
            Long id1 = 1L;
            Long id2 = 2L;
            Producto producto1 = ProductoMock.crearProductoValido();
            Producto producto2 = Producto.builder()
                    .productoId(id2)
                    .descripcion("Producto 2")
                    .cantidad(20)
                    .precio(500.0)
                    .fechaIngreso(LocalDateTime.now())
                    .build();
            ProductoResponse response1 = ProductoMock.crearProductoResponseValido();
            ProductoResponse response2 = ProductoMock.crearProductoResponsePersonalizado(
                    id2, "Producto 2", 20, 500.0, LocalDateTime.now());

            when(productoRepositorio.findById(id1)).thenReturn(Mono.just(producto1));
            when(productoRepositorio.findById(id2)).thenReturn(Mono.just(producto2));
            when(productoMapper.toResponse(producto1)).thenReturn(response1);
            when(productoMapper.toResponse(producto2)).thenReturn(response2);

            // Act & Assert
            StepVerifier.create(productoService.findById(id1))
                    .expectNext(response1)
                    .verifyComplete();

            StepVerifier.create(productoService.findById(id2))
                    .expectNext(response2)
                    .verifyComplete();

            verify(productoRepositorio).findById(id1);
            verify(productoRepositorio).findById(id2);
        }
    }

    @Nested
    @DisplayName("Manejo de Dependencias e Inyección")
    class DependenciesAndInjectionTests {

        @Test
        @DisplayName("Debe tener el repositorio inyectado correctamente")
        void debeRepositorioInyectadoCorrectamente() {
            assertThat(productoService).isNotNull();
            assertThat(productoRepositorio).isNotNull();
        }

        @Test
        @DisplayName("Debe tener el mapper inyectado correctamente")
        void debeMapperInyectadoCorrectamente() {
            assertThat(productoService).isNotNull();
            assertThat(productoMapper).isNotNull();
        }

        @Test
        @DisplayName("Debe verificar que no hay interacción no esperada")
        void debeVerificarNoInteraccionNoEsperada() {
            // Arrange
            Long id = ProductoMock.getIdValido();
            Producto producto = ProductoMock.crearProductoValido();
            ProductoResponse response = ProductoMock.crearProductoResponseValido();

            when(productoRepositorio.findById(id)).thenReturn(Mono.just(producto));
            when(productoMapper.toResponse(producto)).thenReturn(response);

            // Act
            productoService.findById(id).block();

            // Assert
            verifyNoMoreInteractions(productoRepositorio, productoMapper);
        }
    }

    @Nested
    @DisplayName("Integración de Flujos Reactivos")
    class ReactivoFlowsTests {

        @Test
        @DisplayName("Debe mantener la cadena reactiva sin bloqueos")
        void debeMantenerCadenaReactivaSinBloqueos() {
            // Arrange
            ProductoRequest request = ProductoMock.crearProductoRequestValido();
            Producto producto = ProductoMock.crearProductoSinId();
            Producto productoGuardado = ProductoMock.crearProductoValido();
            ProductoResponse response = ProductoMock.crearProductoResponseValido();

            when(productoMapper.toEntity(request)).thenReturn(producto);
            when(productoRepositorio.save(producto)).thenReturn(Mono.just(productoGuardado));
            when(productoMapper.toResponse(productoGuardado)).thenReturn(response);

            // Act
            Mono<ProductoResponse> resultado = productoService.save(request);

            // Assert - Verificar que es reactivo
            verify(productoRepositorio, never()).save(any());
            StepVerifier.create(resultado)
                    .assertNext(r -> assertThat(r).isEqualTo(response))
                    .verifyComplete();
        }

        @Test
        @DisplayName("Debe completar correctamente sin errores")
        void debeCompletarCorrectamenteSinErrores() {
            // Arrange
            Long id = ProductoMock.getIdValido();
            Producto producto = ProductoMock.crearProductoValido();
            ProductoResponse response = ProductoMock.crearProductoResponseValido();

            when(productoRepositorio.findById(id)).thenReturn(Mono.just(producto));
            when(productoMapper.toResponse(producto)).thenReturn(response);

            // Act & Assert
            StepVerifier.create(productoService.findById(id))
                    .expectNextCount(1)
                    .verifyComplete();
        }

        @Test
        @DisplayName("Debe manejar errores en la cadena reactiva")
        void debeManejErroresEnCadenaReactiva() {
            // Arrange
            Long id = ProductoMock.getIdValido();
            RuntimeException dbError = new RuntimeException("Database unavailable");

            when(productoRepositorio.findById(id))
                    .thenReturn(Mono.error(dbError));

            // Act & Assert
            StepVerifier.create(productoService.findById(id))
                    .expectError(RuntimeException.class)
                    .verify();
        }
    }
}





