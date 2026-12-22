package com.example.msetudiant.controller;

import com.example.classe.grpc.ClasseResponse;
import com.example.msetudiant.entity.Etudiant;
import com.example.msetudiant.grpc.ClasseGrpcClient;
import com.example.msetudiant.repository.EtudiantRepository;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/etudiants")
public class EtudiantRestController {

    private final EtudiantRepository repo;
    private final ClasseGrpcClient classeGrpcClient;

    public EtudiantRestController(EtudiantRepository repo, ClasseGrpcClient classeGrpcClient) {
        this.repo = repo;
        this.classeGrpcClient = classeGrpcClient;
    }

    @PostMapping
    public Etudiant ajouter(@RequestBody Etudiant e) {
        e.setId(null);
        return repo.save(e);
    }

    @PutMapping("/{id}")
    public Etudiant modifier(@PathVariable Long id, @RequestBody Etudiant e) {
        Etudiant existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Étudiant introuvable : " + id));
        existing.setMatricule(e.getMatricule());
        existing.setNom(e.getNom());
        existing.setPrenom(e.getPrenom());
        existing.setTelephone(e.getTelephone());
        existing.setAdresse(e.getAdresse());
        existing.setClasseId(e.getClasseId());
        return repo.save(existing);
    }

    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable Long id) {
        repo.deleteById(id);
    }

    @GetMapping
    public List<Etudiant> lister() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Etudiant getById(@PathVariable Long id) {
        return repo.findById(id).orElse(null);
    }

    // 🔥 Endpoint qui appelle ms-classe via gRPC
    @GetMapping("/{id}/classe")
    public Map<String, Object> getClasseDeEtudiant(@PathVariable Long id) {
        Etudiant etudiant = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Étudiant introuvable : " + id));

        Map<String, Object> result = new HashMap<>();
        result.put("etudiant", etudiant);

        if (etudiant.getClasseId() != null && !etudiant.getClasseId().isBlank()) {
            ClasseResponse classe = classeGrpcClient.getClasseById(etudiant.getClasseId());
            result.put("classe", Map.of(
                    "id", classe.getId(),
                    "libelle", classe.getLibelle(),
                    "niveau", classe.getNiveau(),
                    "specialite", classe.getSpecialite(),
                    "departement", classe.getDepartement()
            ));
        } else {
            result.put("classe", null);
        }
        return result;
    }
}