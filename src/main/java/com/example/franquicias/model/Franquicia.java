package com.example.franquicias.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document("franquicias")
public class Franquicia {

    @Id
    private String id;
    private String nombre;
    private List<Sucursal> sucursales = new ArrayList<>();

    public Franquicia(String nombre) {
        this(UUID.randomUUID().toString(), nombre, new ArrayList<>());
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Sucursal {
        private String id;
        private String nombre;
        private List<Producto> productos = new ArrayList<>();

        public Sucursal(String nombre) {
            this(UUID.randomUUID().toString(), nombre, new ArrayList<>());
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Producto {
        private String id;
        private String nombre;
        private int stock;

        public Producto(String nombre, int stock) {
            this(UUID.randomUUID().toString(), nombre, stock);
        }
    }
}