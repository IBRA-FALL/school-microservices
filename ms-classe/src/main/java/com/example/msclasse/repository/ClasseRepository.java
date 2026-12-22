package com.example.msclasse.repository;

import com.example.msclasse.entity.Classe;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ClasseRepository extends MongoRepository<Classe, Long> {
    List<Classe> findByLibelleContainingIgnoreCase(String libelle);
    List<Classe> findByNiveau(String niveau);
    List<Classe> findBySpecialite(String specialite);
    Optional<Classe> findTopByOrderByIdDesc();
}