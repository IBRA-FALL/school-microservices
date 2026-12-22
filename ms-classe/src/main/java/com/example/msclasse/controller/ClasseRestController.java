package com.example.msclasse.controller;

import com.example.msclasse.entity.Classe;
import com.example.msclasse.repository.ClasseRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/classes")
public class ClasseRestController {

    private final ClasseRepository repo;

    public ClasseRestController(ClasseRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    public Classe ajouter(@RequestBody Classe classe) {
        long nextId = repo.findTopByOrderByIdDesc()
                .map(c -> c.getId() + 1)
                .orElse(1L);
        classe.setId(nextId);
        return repo.save(classe);
    }

    @PutMapping("/{id}")
    public Classe modifier(@PathVariable Long id, @RequestBody Classe classe) {
        Classe existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Classe introuvable : " + id));
        existing.setLibelle(classe.getLibelle());
        existing.setNiveau(classe.getNiveau());
        existing.setSpecialite(classe.getSpecialite());
        existing.setDepartement(classe.getDepartement());
        return repo.save(existing);
    }

    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable Long id) {
        repo.deleteById(id);
    }

    @GetMapping
    public List<Classe> lister() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Classe getById(@PathVariable Long id) {
        return repo.findById(id).orElse(null);
    }
}