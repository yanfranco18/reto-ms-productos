package ms.reto.producto.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ms.reto.producto.controller.dto.ProductoRequest;
import ms.reto.producto.controller.dto.ProductoResponse;
import ms.reto.producto.excepciones.ProductoNotFoundException;
import ms.reto.producto.mapper.ProductoMapper;
import ms.reto.producto.repositorio.ProductoRepositorio;
import ms.reto.producto.service.ProductoService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepositorio productoRepositorio;
    private final ProductoMapper productoMapper;

    @Override
    public Mono<ProductoResponse> save(ProductoRequest request) {
        return Mono.just(request)
                .map(productoMapper::toEntity)
                .flatMap(productoRepositorio::save)
                .map(productoMapper::toResponse)
                .doOnSuccess(p -> log.info("Producto creado con ID: {}", p.productoId()));
    }

    @Override
    public Mono<ProductoResponse> findById(Long id) {
        return productoRepositorio.findById(id)
                .map(productoMapper::toResponse)
                .switchIfEmpty(Mono.error(() ->
                        new ProductoNotFoundException("Producto no encontrado con ID: " + id)));
    }
}
