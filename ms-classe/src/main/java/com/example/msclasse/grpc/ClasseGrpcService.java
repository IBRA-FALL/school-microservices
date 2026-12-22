package com.example.msclasse.grpc;

import com.example.classe.grpc.*;
import com.example.msclasse.entity.Classe;
import com.example.msclasse.repository.ClasseRepository;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClasseGrpcService extends ClasseServiceGrpc.ClasseServiceImplBase {

    private final ClasseRepository repo;

    public ClasseGrpcService(ClasseRepository repo) {
        this.repo = repo;
    }

    @Override
    public void getClasseById(ClasseRequest request, StreamObserver<ClasseResponse> responseObserver) {
        Classe c = repo.findById(request.getId()).orElse(null);
        ClasseResponse response = (c == null)
                ? ClasseResponse.newBuilder().build()
                : ClasseResponse.newBuilder()
                .setId(c.getId())
                .setLibelle(c.getLibelle())
                .setNiveau(c.getNiveau())
                .setSpecialite(c.getSpecialite())
                .setDepartement(c.getDepartement())
                .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getAllClasses(Empty request, StreamObserver<ClasseListResponse> responseObserver) {
        List<Classe> list = repo.findAll();
        ClasseListResponse.Builder builder = ClasseListResponse.newBuilder();
        for (Classe c : list) {
            builder.addClasses(ClasseResponse.newBuilder()
                    .setId(c.getId())
                    .setLibelle(c.getLibelle())
                    .setNiveau(c.getNiveau())
                    .setSpecialite(c.getSpecialite())
                    .setDepartement(c.getDepartement())
                    .build());
        }
        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }
}