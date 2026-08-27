package com.example.franquicias.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.franquicias.dto.FranquiciaResponse;
import com.example.franquicias.dto.ApiResponse;
import com.example.franquicias.model.Franquicia;
import com.example.franquicias.dto.NombreRequest;
import com.example.franquicias.dto.ProductoMayorStockResponse;
import com.example.franquicias.dto.ProductoRequest;
import com.example.franquicias.dto.ProductoResponse;
import com.example.franquicias.dto.StockRequest;
import com.example.franquicias.dto.SucursalResponse;
import com.example.franquicias.service.FranquiciaService;
import com.example.franquicias.repository.FranquiciaRepository;

import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.List;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping
@CrossOrigin(origins = "*")
@Slf4j
public class FranquiciaController {

    private final FranquiciaService service;
    private final FranquiciaRepository franquiciaRepository;

    @GetMapping("/franquicias")
    public Mono<ResponseEntity<List<Franquicia>>> listarFranquicias() {
        log.info("[GET /franquicias] Recibida solicitud para listar todas las franquicias");
        return franquiciaRepository.findAll()
                .collectList()
                .doOnSuccess(lista -> {
                    log.info("[GET /franquicias] Encontradas {} franquicias", lista.size());
                    lista.forEach(f -> log.debug("  - Franquicia: {} ({})", f.getNombre(), f.getId()));
                })
                .doOnError(error -> log.error("[GET /franquicias] Error al listar franquicias", error))
                .map(lista -> ResponseEntity.ok(lista))
                .onErrorResume(error -> {
                    log.error("Error fatal al listar franquicias", error);
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
                });
    }

    @PostMapping("/franquicias")
    public Mono<ResponseEntity<FranquiciaResponse>> crear(@Valid @RequestBody NombreRequest request) {
        return service.crearFranquicia(request.nombre())
                .map(franquicia -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(new FranquiciaResponse(franquicia.getId(), franquicia.getNombre())));
    }

    @PostMapping("/franquicias/{franquiciaId}/sucursales")
    public Mono<ResponseEntity<SucursalResponse>> agregarSucursal(@PathVariable String franquiciaId,
                                                                    @Valid @RequestBody NombreRequest request) {
        return service.agregarSucursal(franquiciaId, request.nombre())
                .map(sucursal -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(new SucursalResponse(sucursal.getId(), sucursal.getNombre())));
    }

    @GetMapping("/franquicias/{franquiciaId}/productos-mas-stock")
    public Flux<ProductoMayorStockResponse> productosMasStock(@PathVariable String franquiciaId) {
        return service.productosConMayorStock(franquiciaId);
    }

    @PatchMapping("/franquicias/{franquiciaId}/nombre")
    public Mono<ResponseEntity<ApiResponse<Void>>> actualizarNombreFranquicia(@PathVariable String franquiciaId,
                                                                                @Valid @RequestBody NombreRequest request) {
        return service.actualizarNombreFranquicia(franquiciaId, request.nombre())
                .thenReturn(ResponseEntity.ok(ApiResponse.success("Nombre de franquicia actualizado correctamente")));
    }

    @PostMapping("/sucursales/{sucursalId}/productos")
    public Mono<ResponseEntity<ProductoResponse>> agregarProducto(@PathVariable String sucursalId,
                                                                   @Valid @RequestBody ProductoRequest request) {
        return service.agregarProducto(sucursalId, request.nombre(), request.stock())
                .map(producto -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(new ProductoResponse(producto.getId(), producto.getNombre(), producto.getStock())));
    }

    @PatchMapping("/sucursales/{sucursalId}/nombre")
    public Mono<ResponseEntity<ApiResponse<Void>>> actualizarNombreSucursal(@PathVariable String sucursalId,
                                                                              @Valid @RequestBody NombreRequest request) {
        return service.actualizarNombreSucursal(sucursalId, request.nombre())
                .thenReturn(ResponseEntity.ok(ApiResponse.success("Nombre de sucursal actualizado correctamente")));
    }

    @DeleteMapping("/productos/{productoId}")
    public Mono<ResponseEntity<ApiResponse<Void>>> eliminarProducto(@PathVariable String productoId) {
        return service.eliminarProducto(productoId)
                .thenReturn(ResponseEntity.ok(ApiResponse.success("Producto eliminado correctamente")));
    }

    @PatchMapping("/productos/{productoId}/stock")
    public Mono<ResponseEntity<ApiResponse<Void>>> actualizarStock(@PathVariable String productoId,
                                                                    @Valid @RequestBody StockRequest request) {
        return service.actualizarStock(productoId, request.stock())
                .thenReturn(ResponseEntity.ok(ApiResponse.success("Stock actualizado correctamente")));
    }

    @PatchMapping("/productos/{productoId}/nombre")
    public Mono<ResponseEntity<ApiResponse<Void>>> actualizarNombreProducto(@PathVariable String productoId,
                                                                             @Valid @RequestBody NombreRequest request) {
        return service.actualizarNombreProducto(productoId, request.nombre())
                .thenReturn(ResponseEntity.ok(ApiResponse.success("Nombre de producto actualizado correctamente")));
    }
}