import { useEffect, useState } from "react";
import {
  EtudiantAPI,
  ClasseAPI,
  ETUDIANT_QUERIES,
  CLASSE_QUERIES,
  graphqlRequest,
} from "./api";
import "./App.css";

function App() {
  const [tab, setTab] = useState("etudiants");

  return (
      <div className="app">
        <header className="header">
          <h1>🎓 Gestion Étudiants & Classes</h1>
          <nav className="tabs">
            <button
                className={tab === "etudiants" ? "active" : ""}
                onClick={() => setTab("etudiants")}
            >
              Étudiants
            </button>
            <button
                className={tab === "classes" ? "active" : ""}
                onClick={() => setTab("classes")}
            >
              Classes
            </button>
          </nav>
        </header>

        <main className="content">
          {tab === "etudiants" ? <EtudiantsSection /> : <ClassesSection />}
        </main>
      </div>
  );
}

/* ============================ ÉTUDIANTS ============================ */

function EtudiantsSection() {
  const [etudiants, setEtudiants] = useState([]);
  const [classes, setClasses] = useState([]);
  const [search, setSearch] = useState("");
  const [searchBy, setSearchBy] = useState("nom");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [editing, setEditing] = useState(null); // objet étudiant ou null
  const [form, setForm] = useState({
    matricule: "",
    nom: "",
    prenom: "",
    telephone: "",
    adresse: "",
    classeId: "",
  });

  // Charger les classes (pour le menu déroulant et l'affichage)
  async function loadClasses() {
    try {
      const data = await graphqlRequest("/classes/graphql", CLASSE_QUERIES.list);
      setClasses(data.classes || []);
    } catch (e) {
      console.error("Chargement classes:", e);
    }
  }

  async function loadEtudiants() {
    setLoading(true);
    setError("");
    try {
      const data = await graphqlRequest("/etudiants/graphql", ETUDIANT_QUERIES.list);
      setEtudiants(data.etudiants || []);
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleSearch(e) {
    e.preventDefault();
    if (!search.trim()) {
      loadEtudiants();
      return;
    }
    setLoading(true);
    setError("");
    try {
      const vars =
          searchBy === "nom"
              ? { nom: search }
              : searchBy === "matricule"
                  ? { matricule: search }
                  : { classeId: search };
      const data = await graphqlRequest(
          "/etudiants/graphql",
          ETUDIANT_QUERIES.search,
          vars
      );
      setEtudiants(data.rechercherEtudiants || []);
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadEtudiants();
    loadClasses();
  }, []);

  function resetForm() {
    setForm({
      matricule: "",
      nom: "",
      prenom: "",
      telephone: "",
      adresse: "",
      classeId: "",
    });
    setEditing(null);
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    try {
      if (editing) {
        await EtudiantAPI.update(editing.id, form);
      } else {
        await EtudiantAPI.create(form);
      }
      resetForm();
      loadEtudiants();
    } catch (err) {
      const msg =
          err?.response?.data?.erreur ||
          err?.response?.data?.message ||
          err.message;
      setError("Erreur : " + msg);
    }
  }

  async function handleDelete(id) {
    if (!window.confirm("Supprimer cet étudiant ?")) return;
    try {
      await EtudiantAPI.remove(id);
      loadEtudiants();
    } catch (e) {
      setError("Erreur suppression : " + e.message);
    }
  }

  function handleEdit(et) {
    setEditing(et);
    setForm({
      matricule: et.matricule || "",
      nom: et.nom || "",
      prenom: et.prenom || "",
      telephone: et.telephone || "",
      adresse: et.adresse || "",
      classeId: et.classeId || "",
    });
  }

  const classeLabel = (id) => {
    const c = classes.find((c) => c.id === id);
    return c ? `${c.libelle} (${c.niveau})` : id || "—";
  };

  return (
      <div className="section">
        <h2>Liste des étudiants</h2>

        <form className="search-bar" onSubmit={handleSearch}>
          <select value={searchBy} onChange={(e) => setSearchBy(e.target.value)}>
            <option value="nom">Nom</option>
            <option value="matricule">Matricule</option>
            <option value="classeId">Classe ID</option>
          </select>
          <input
              type="text"
              placeholder="Rechercher…"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
          />
          <button type="submit">Rechercher</button>
          <button
              type="button"
              onClick={() => {
                setSearch("");
                loadEtudiants();
              }}
          >
            Réinitialiser
          </button>
        </form>

        {error && <p className="error">{error}</p>}
        {loading ? (
            <p>Chargement…</p>
        ) : (
            <table className="table">
              <thead>
              <tr>
                <th>ID</th>
                <th>Matricule</th>
                <th>Nom</th>
                <th>Prénom</th>
                <th>Téléphone</th>
                <th>Adresse</th>
                <th>Classe</th>
                <th>Actions</th>
              </tr>
              </thead>
              <tbody>
              {etudiants.map((et) => (
                  <tr key={et.id}>
                    <td>{et.id}</td>
                    <td>{et.matricule}</td>
                    <td>{et.nom}</td>
                    <td>{et.prenom}</td>
                    <td>{et.telephone}</td>
                    <td>{et.adresse}</td>
                    <td>{classeLabel(et.classeId)}</td>
                    <td>
                      <button onClick={() => handleEdit(et)}>✏️</button>{" "}
                      <button onClick={() => handleDelete(et.id)}>🗑️</button>
                    </td>
                  </tr>
              ))}
              {etudiants.length === 0 && (
                  <tr>
                    <td colSpan="8">Aucun étudiant.</td>
                  </tr>
              )}
              </tbody>
            </table>
        )}

        <h3>{editing ? `Modifier l'étudiant #${editing.id}` : "Ajouter un étudiant"}</h3>
        <form className="form" onSubmit={handleSubmit}>
          <input
              required
              placeholder="Matricule *"
              value={form.matricule}
              onChange={(e) => setForm({ ...form, matricule: e.target.value })}
          />
          <input
              placeholder="Nom"
              value={form.nom}
              onChange={(e) => setForm({ ...form, nom: e.target.value })}
          />
          <input
              placeholder="Prénom"
              value={form.prenom}
              onChange={(e) => setForm({ ...form, prenom: e.target.value })}
          />
          <input
              placeholder="Téléphone"
              value={form.telephone}
              onChange={(e) => setForm({ ...form, telephone: e.target.value })}
          />
          <input
              placeholder="Adresse"
              value={form.adresse}
              onChange={(e) => setForm({ ...form, adresse: e.target.value })}
          />
          <select
              value={form.classeId}
              onChange={(e) => setForm({ ...form, classeId: e.target.value })}
          >
            <option value="">-- Aucune classe --</option>
            {classes.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.libelle} ({c.niveau}) - {c.specialite}
                </option>
            ))}
          </select>
          <button type="submit">{editing ? "Mettre à jour" : "Ajouter"}</button>
          {editing && (
              <button type="button" onClick={resetForm}>
                Annuler
              </button>
          )}
        </form>
      </div>
  );
}

/* ============================ CLASSES ============================ */

function ClassesSection() {
  const [classes, setClasses] = useState([]);
  const [search, setSearch] = useState("");
  const [searchBy, setSearchBy] = useState("libelle");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState({
    libelle: "",
    niveau: "",
    specialite: "",
    departement: "",
  });

  async function loadClasses() {
    setLoading(true);
    setError("");
    try {
      const data = await graphqlRequest("/classes/graphql", CLASSE_QUERIES.list);
      setClasses(data.classes || []);
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleSearch(e) {
    e.preventDefault();
    if (!search.trim()) {
      loadClasses();
      return;
    }
    setLoading(true);
    setError("");
    try {
      const vars =
          searchBy === "libelle"
              ? { libelle: search }
              : searchBy === "niveau"
                  ? { niveau: search }
                  : { specialite: search };
      const data = await graphqlRequest(
          "/classes/graphql",
          CLASSE_QUERIES.search,
          vars
      );
      setClasses(data.rechercherClasses || []);
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadClasses();
  }, []);

  function resetForm() {
    setForm({ libelle: "", niveau: "", specialite: "", departement: "" });
    setEditing(null);
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    try {
      if (editing) {
        await ClasseAPI.update(editing.id, form);
      } else {
        await ClasseAPI.create(form);
      }
      resetForm();
      loadClasses();
    } catch (err) {
      const msg =
          err?.response?.data?.erreur ||
          err?.response?.data?.message ||
          err.message;
      setError("Erreur : " + msg);
    }
  }

  async function handleDelete(id) {
    if (!window.confirm("Supprimer cette classe ?")) return;
    try {
      await ClasseAPI.remove(id);
      loadClasses();
    } catch (e) {
      setError("Erreur suppression : " + e.message);
    }
  }

  function handleEdit(c) {
    setEditing(c);
    setForm({
      libelle: c.libelle || "",
      niveau: c.niveau || "",
      specialite: c.specialite || "",
      departement: c.departement || "",
    });
  }

  return (
      <div className="section">
        <h2>Liste des classes</h2>

        <form className="search-bar" onSubmit={handleSearch}>
          <select value={searchBy} onChange={(e) => setSearchBy(e.target.value)}>
            <option value="libelle">Libellé</option>
            <option value="niveau">Niveau</option>
            <option value="specialite">Spécialité</option>
          </select>
          <input
              type="text"
              placeholder="Rechercher…"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
          />
          <button type="submit">Rechercher</button>
          <button
              type="button"
              onClick={() => {
                setSearch("");
                loadClasses();
              }}
          >
            Réinitialiser
          </button>
        </form>

        {error && <p className="error">{error}</p>}
        {loading ? (
            <p>Chargement…</p>
        ) : (
            <table className="table">
              <thead>
              <tr>
                <th>ID</th>
                <th>Libellé</th>
                <th>Niveau</th>
                <th>Spécialité</th>
                <th>Département</th>
                <th>Actions</th>
              </tr>
              </thead>
              <tbody>
              {classes.map((c) => (
                  <tr key={c.id}>
                    <td>{c.id}</td>
                    <td>{c.libelle}</td>
                    <td>{c.niveau}</td>
                    <td>{c.specialite}</td>
                    <td>{c.departement}</td>
                    <td>
                      <button onClick={() => handleEdit(c)}>✏️</button>{" "}
                      <button onClick={() => handleDelete(c.id)}>🗑️</button>
                    </td>
                  </tr>
              ))}
              {classes.length === 0 && (
                  <tr>
                    <td colSpan="6">Aucune classe.</td>
                  </tr>
              )}
              </tbody>
            </table>
        )}

        <h3>{editing ? `Modifier la classe` : "Ajouter une classe"}</h3>
        <form className="form" onSubmit={handleSubmit}>
          <input
              required
              placeholder="Libellé *"
              value={form.libelle}
              onChange={(e) => setForm({ ...form, libelle: e.target.value })}
          />
          <input
              placeholder="Niveau"
              value={form.niveau}
              onChange={(e) => setForm({ ...form, niveau: e.target.value })}
          />
          <input
              placeholder="Spécialité"
              value={form.specialite}
              onChange={(e) => setForm({ ...form, specialite: e.target.value })}
          />
          <input
              placeholder="Département"
              value={form.departement}
              onChange={(e) => setForm({ ...form, departement: e.target.value })}
          />
          <button type="submit">{editing ? "Mettre à jour" : "Ajouter"}</button>
          {editing && (
              <button type="button" onClick={resetForm}>
                Annuler
              </button>
          )}
        </form>
      </div>
  );
}

export default App;