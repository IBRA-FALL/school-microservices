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
        // request.getId() est un long (proto: int64 id = 1;)
        Classe c = repo.findById(request.getId()).orElse(null);

        ClasseResponse response = (c == null)
                ? ClasseResponse.newBuilder().build()   // réponse vide si non trouvée
                : toProto(c);

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getAllClasses(Empty request, StreamObserver<ClasseListResponse> responseObserver) {
        List<Classe> list = repo.findAll();

        ClasseListResponse.Builder builder = ClasseListResponse.newBuilder();
        for (Classe c : list) {
            builder.addClasses(toProto(c));
        }

        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }

    // Conversion entité MongoDB -> message gRPC
    private ClasseResponse toProto(Classe c) {
        return ClasseResponse.newBuilder()
                .setId(c.getId() != null ? c.getId() : 0L)
                .setLibelle(safe(c.getLibelle()))
                .setNiveau(safe(c.getNiveau()))
                .setSpecialite(safe(c.getSpecialite()))
                .setDepartement(safe(c.getDepartement()))
                .build();
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }
}