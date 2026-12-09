package com.gimnasio.backend.service;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.stereotype.Component;

import com.gimnasio.backend.model.Pago;
import com.gimnasio.backend.model.Socio;
import com.gimnasio.backend.model.Usuario;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class DatabaseIndexInitializer implements ApplicationRunner {

    private final MongoTemplate mongoTemplate;

    public DatabaseIndexInitializer(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        mongoTemplate.indexOps(Usuario.class)
                .createIndex(new Index()
                        .on("correo", Sort.Direction.ASC)
                        .unique()
                        .named("uq_usuarios_correo"));
        mongoTemplate.indexOps(Socio.class)
                .createIndex(new Index()
                        .on("documento", Sort.Direction.ASC)
                        .unique()
                        .named("uq_socios_documento"));
        mongoTemplate.indexOps(Pago.class)
                .createIndex(new Index()
                        .on("membresiaId", Sort.Direction.ASC)
                        .unique()
                        .named("uq_pagos_membresia"));
    }
}
