package ms.reto.producto.service;

import ms.reto.producto.controller.dto.ProductoRequest;
import ms.reto.producto.controller.dto.ProductoResponse;
import reactor.core.publisher.Mono;

public interface ProductoService {
    Mono<ProductoResponse> save(ProductoRequest request);
    Mono<ProductoResponse> findById(Long id);
}