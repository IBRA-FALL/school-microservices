package com.example.msetudiant.repository;

import com.example.msetudiant.entity.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
    List<Etudiant> findByNomContainingIgnoreCase(String nom);
    List<Etudiant> findByMatricule(String matricule);
    List<Etudiant> findByClasseId(String classeId);
}