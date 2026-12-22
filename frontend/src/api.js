import axios from "axios";

export const api = axios.create({
    baseURL: "http://localhost:8080",
    headers: { "Content-Type": "application/json" },
});

// Requête GraphQL générique
export async function graphqlRequest(path, query, variables = {}) {
    const res = await api.post(path, { query, variables });
    if (res.data.errors) {
        throw new Error(res.data.errors.map((e) => e.message).join(", "));
    }
    return res.data.data;
}

// ---- ÉTUDIANTS ----
export const EtudiantAPI = {
    create: (data) => api.post("/etudiants", data),
    update: (id, data) => api.put(`/etudiants/${id}`, data),
    remove: (id) => api.delete(`/etudiants/${id}`),
};

export const ETUDIANT_QUERIES = {
    list: `
    query {
      etudiants { id matricule nom prenom telephone adresse classeId }
    }
  `,
    search: `
    query ($nom: String, $matricule: String, $classeId: String) {
      rechercherEtudiants(nom: $nom, matricule: $matricule, classeId: $classeId) {
        id matricule nom prenom telephone adresse classeId
      }
    }
  `,
};

// ---- CLASSES ----
export const ClasseAPI = {
    create: (data) => api.post("/classes", data),
    update: (id, data) => api.put(`/classes/${id}`, data),
    remove: (id) => api.delete(`/classes/${id}`),
};

export const CLASSE_QUERIES = {
    list: `
    query {
      classes { id libelle niveau specialite departement }
    }
  `,
    search: `
    query ($libelle: String, $niveau: String, $specialite: String) {
      rechercherClasses(libelle: $libelle, niveau: $niveau, specialite: $specialite) {
        id libelle niveau specialite departement
      }
    }
  `,
};