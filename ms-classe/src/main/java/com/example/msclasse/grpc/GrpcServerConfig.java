package com.example.msclasse.grpc;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Configuration
public class GrpcServerConfig {

    @Value("${grpc.server.port:9090}")
    private int port;

    private final ClasseGrpcService classeGrpcService;
    private Server server;

    public GrpcServerConfig(ClasseGrpcService classeGrpcService) {
        this.classeGrpcService = classeGrpcService;
    }

    @PostConstruct
    public void start() throws Exception {
        server = ServerBuilder.forPort(port)
                .addService(classeGrpcService)
                .build()
                .start();
        System.out.println("Serveur gRPC démarré sur le port " + port);
    }

    @PreDestroy
    public void stop() {
        if (server != null) server.shutdown();
    }
}