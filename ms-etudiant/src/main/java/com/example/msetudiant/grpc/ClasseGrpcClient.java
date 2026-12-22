package com.example.msetudiant.grpc;

import com.example.classe.grpc.*;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Component
public class ClasseGrpcClient {

    @Value("${grpc.client.classe.host:localhost}")
    private String host;

    @Value("${grpc.client.classe.port:9090}")
    private int port;

    private ManagedChannel channel;
    private ClasseServiceGrpc.ClasseServiceBlockingStub stub;

    @PostConstruct
    public void init() {
        channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();
        stub = ClasseServiceGrpc.newBlockingStub(channel);
    }

    public ClasseResponse getClasseById(String id) {
        return stub.getClasseById(ClasseRequest.newBuilder().setId(id).build());
    }

    public ClasseListResponse getAllClasses() {
        return stub.getAllClasses(Empty.newBuilder().build());
    }

    @PreDestroy
    public void shutdown() {
        if (channel != null) channel.shutdown();
    }
}