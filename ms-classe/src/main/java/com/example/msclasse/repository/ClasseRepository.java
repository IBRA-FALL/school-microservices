package com.example.msclasse.repository;

import com.example.msclasse.entity.Classe;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface ClasseRepository extends MongoRepository<Classe, String> {
    List<Classe> findByLibelleContainingIgnoreCase(String libelle);
    List<Classe> findByNiveau(String niveau);
    List<Classe> findBySpecialite(String specialite);
}