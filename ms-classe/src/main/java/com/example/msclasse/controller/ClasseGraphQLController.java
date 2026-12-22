package com.example.msclasse.controller;

import com.example.msclasse.entity.Classe;
import com.example.msclasse.repository.ClasseRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class ClasseGraphQLController {

    private final ClasseRepository repo;

    public ClasseGraphQLController(ClasseRepository repo) {
        this.repo = repo;
    }

    @QueryMapping
    public List<Classe> classes() {
        return repo.findAll();
    }

    @QueryMapping
    public Classe classeById(@Argument String id) {
        return repo.findById(id).orElse(null);
    }

    @QueryMapping
    public List<Classe> rechercherClasses(@Argument String libelle,
                                          @Argument String niveau,
                                          @Argument String specialite) {
        if (libelle != null && !libelle.isBlank())
            return repo.findByLibelleContainingIgnoreCase(libelle);
        if (niveau != null && !niveau.isBlank())
            return repo.findByNiveau(niveau);
        if (specialite != null && !specialite.isBlank())
            return repo.findBySpecialite(specialite);
        return repo.findAll();
    }
}