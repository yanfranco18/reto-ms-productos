package ms.reto.producto.excepciones;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. Manejo de Producto No Encontrado (Lanzado por el ProductoClient)
    @ExceptionHandler(ProductoNotFoundException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleProductoNotFound(ProductoNotFoundException ex) {
        log.error("Dependencia externa - Producto no encontrado: {}", ex.getMessage());
        return buildResponse(ex.getMessage(), "PRODUCTO_NOT_FOUND", HttpStatus.NOT_FOUND, null);
    }

    // 2. Manejo de Validaciones (@Valid) usando STREAMS para la lista de detalles
    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleValidationErrors(WebExchangeBindException ex) {
        log.error("Error de validación en la petición de órdenes");

        List<String> detalles = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());

        return buildResponse("Datos de entrada inválidos", "VALIDATION_ERROR", HttpStatus.BAD_REQUEST, detalles);
    }

    // 3. Manejo de Errores de Negocio (Ej: Stock insuficiente)
    @ExceptionHandler(RuntimeException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleRuntime(RuntimeException ex) {
        log.error("Error de regla de negocio: {}", ex.getMessage());
        return buildResponse(ex.getMessage(), "BUSINESS_ERROR", HttpStatus.BAD_REQUEST, null);
    }

    // 4. Error Genérico
    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ErrorResponse>> handleGenericError(Exception ex) {
        log.error("Error no controlado: ", ex);
        return buildResponse("Error interno del servidor", "INTERNAL_SERVER_ERROR", HttpStatus.INTERNAL_SERVER_ERROR, null);
    }

    /**
     * Método privado funcional para construir la respuesta de error de forma centralizada.
     */
    private Mono<ResponseEntity<ErrorResponse>> buildResponse(String mensaje, String codigo, HttpStatus status, List<String> detalles) {
        return Mono.just(ResponseEntity.status(status)
                .body(new ErrorResponse(
                        mensaje,
                        codigo,
                        LocalDateTime.now(),
                        detalles
                )));
    }
}