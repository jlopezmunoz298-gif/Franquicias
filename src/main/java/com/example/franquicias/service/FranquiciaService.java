package com.example.franquicias.service;

import java.util.Comparator;

import org.bson.Document;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import com.example.franquicias.dto.ProductoMayorStockResponse;
import com.example.franquicias.exception.RecursoNoEncontradoException;
import com.example.franquicias.model.Franquicia;
import com.example.franquicias.model.Franquicia.Producto;
import com.example.franquicias.model.Franquicia.Sucursal;
import com.example.franquicias.repository.FranquiciaRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class FranquiciaService {

    private final FranquiciaRepository franquiciaRepository;
    private final ReactiveMongoTemplate mongoTemplate;

    public Mono<Franquicia> crearFranquicia(String nombre) {
        return franquiciaRepository.save(new Franquicia(nombre));
    }

    public Mono<Sucursal> agregarSucursal(String franquiciaId, String nombre) {
        Sucursal sucursal = new Sucursal(nombre);
        return modificar(franquiciaId, new Update().push("sucursales", sucursal))
                .thenReturn(sucursal);
    }

    public Mono<Producto> agregarProducto(String sucursalId, String nombre, int stock) {
        Producto producto = new Producto(nombre, stock);
        Query query = Query.query(Criteria.where("sucursales.id").is(sucursalId));
        Update update = new Update().push("sucursales.$.productos", producto);
        return modificar(query, update).thenReturn(producto);
    }

    public Mono<Void> eliminarProducto(String productoId) {
        Query query = Query.query(Criteria.where("sucursales.productos.id").is(productoId));
        Update update = new Update().pull("sucursales.$.productos", new Document("id", productoId));
        return modificar(query, update).then();
    }

    public Mono<Void> actualizarStock(String productoId, int stock) {
        return franquiciaRepository.findAll()
                .collectList()
                .flatMap(franquicias -> {
                    for (Franquicia franquicia : franquicias) {
                        for (Sucursal sucursal : franquicia.getSucursales()) {
                            for (Producto producto : sucursal.getProductos()) {
                                if (producto.getId().equals(productoId)) {
                                    producto.setStock(stock);
                                    return franquiciaRepository.save(franquicia).then();
                                }
                            }
                        }
                    }
                    return Mono.error(new RecursoNoEncontradoException("Producto no encontrado: " + productoId));
                });
    }

    public Mono<Void> actualizarNombreFranquicia(String id, String nombre) {
        return modificar(id, new Update().set("nombre", nombre)).then();
    }

    public Mono<Void> actualizarNombreSucursal(String sucursalId, String nombre) {
        Query query = Query.query(Criteria.where("sucursales.id").is(sucursalId));
        return modificar(query, new Update().set("sucursales.$.nombre", nombre)).then();
    }

    public Mono<Void> actualizarNombreProducto(String productoId, String nombre) {
        return franquiciaRepository.findAll()
                .collectList()
                .flatMap(franquicias -> {
                    for (Franquicia franquicia : franquicias) {
                        for (Sucursal sucursal : franquicia.getSucursales()) {
                            for (Producto producto : sucursal.getProductos()) {
                                if (producto.getId().equals(productoId)) {
                                    producto.setNombre(nombre);
                                    return franquiciaRepository.save(franquicia).then();
                                }
                            }
                        }
                    }
                    return Mono.error(new RecursoNoEncontradoException("Producto no encontrado: " + productoId));
                });
    }

    public Flux<ProductoMayorStockResponse> productosConMayorStock(String franquiciaId) {
        return franquiciaRepository.findById(franquiciaId)
                .switchIfEmpty(Mono.error(new RecursoNoEncontradoException("Franquicia no encontrada: " + franquiciaId)))
                .flatMapMany(franquicia -> Flux.fromIterable(franquicia.getSucursales())
                        .filter(sucursal -> sucursal.getProductos() != null && !sucursal.getProductos().isEmpty())
                        .map(sucursal -> sucursal.getProductos().stream()
                                .max(Comparator.comparingInt(Producto::getStock))
                                .map(producto -> new ProductoMayorStockResponse(
                                        sucursal.getNombre(), producto.getNombre(), producto.getStock()))
                                .orElseThrow()));
    }

    private Mono<Franquicia> modificar(String franquiciaId, Update update) {
        return modificar(Query.query(Criteria.where("_id").is(franquiciaId)), update);
    }

    private Mono<Franquicia> modificar(Query query, Update update) {
        return mongoTemplate.findAndModify(query, update,
                        FindAndModifyOptions.options().returnNew(true), Franquicia.class)
                .switchIfEmpty(Mono.error(new RecursoNoEncontradoException("Recurso no encontrado")));
    }
}