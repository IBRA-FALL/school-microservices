package com.example.msetudiant.controller;

import com.example.msetudiant.entity.Etudiant;
import com.example.msetudiant.repository.EtudiantRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class EtudiantGraphQLController {

    private final EtudiantRepository repo;

    public EtudiantGraphQLController(EtudiantRepository repo) {
        this.repo = repo;
    }

    @QueryMapping
    public List<Etudiant> etudiants() {
        return repo.findAll();
    }

    @QueryMapping
    public Etudiant etudiantById(@Argument Long id) {
        return repo.findById(id).orElse(null);
    }

    @QueryMapping
    public List<Etudiant> rechercherEtudiants(@Argument String nom,
                                              @Argument String matricule,
                                              @Argument String classeId) {
        if (nom != null && !nom.isBlank())
            return repo.findByNomContainingIgnoreCase(nom);
        if (matricule != null && !matricule.isBlank())
            return repo.findByMatricule(matricule);
        if (classeId != null && !classeId.isBlank())
            return repo.findByClasseId(classeId);
        return repo.findAll();
    }
}