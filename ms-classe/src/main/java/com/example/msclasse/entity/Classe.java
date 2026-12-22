package com.example.msclasse.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "classes")
public class Classe {

    @Id
    private String id;
    private String libelle;
    private String niveau;
    private String specialite;
    private String departement;

    // Constructeurs, getters et setters
    public Classe() {}

    public Classe(String libelle, String niveau, String specialite, String departement) {
        this.libelle = libelle;
        this.niveau = niveau;
        this.specialite = specialite;
        this.departement = departement;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }
    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }
    public String getDepartement() { return departement; }
    public void setDepartement(String departement) { this.departement = departement; }
}