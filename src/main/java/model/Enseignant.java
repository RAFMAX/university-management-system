package model;

public class Enseignant {
    private int id;
    private String nom, specialite;

    public Enseignant(int id, String nom, String specialite) {
        this.id = id; this.nom = nom; this.specialite = specialite;
    }

    public int getId()           { return id; }
    public String getNom()       { return nom; }
    public String getSpecialite(){ return specialite; }

    public void setNom(String v)        { nom = v; }
    public void setSpecialite(String v) { specialite = v; }

    @Override public String toString() { return id + " - " + nom; }
}
