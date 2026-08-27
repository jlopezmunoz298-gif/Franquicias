package com.example.franquicias.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.example.franquicias.model.Franquicia;

public interface FranquiciaRepository extends ReactiveMongoRepository<Franquicia, String> {
}