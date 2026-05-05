package model;

public class Etudiant {
    private int id;
    private String nom, prenom, email, spec;
    private String dateNaissance;

    public Etudiant(int id, String nom, String prenom, String dateNaissance, String email, String spec) {
        this.id = id; this.nom = nom; this.prenom = prenom;
        this.dateNaissance = dateNaissance; this.email = email; this.spec = spec;
    }

    public int getId()             { return id; }
    public String getNom()         { return nom; }
    public String getPrenom()      { return prenom; }
    public String getDateNaissance(){ return dateNaissance; }
    public String getEmail()       { return email; }
    public String getSpec()        { return spec; }

    public void setNom(String v)          { nom = v; }
    public void setPrenom(String v)       { prenom = v; }
    public void setDateNaissance(String v){ dateNaissance = v; }
    public void setEmail(String v)        { email = v; }
    public void setSpec(String v)         { spec = v; }

    @Override public String toString() { return id + " - " + prenom + " " + nom; }
}
