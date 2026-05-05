package model;

public class Module {
    private int id, coefficient, volumeHoraire, idEnseignant;
    private String nom;

    public Module(int id, String nom, int coefficient, int volumeHoraire, int idEnseignant) {
        this.id = id; this.nom = nom; this.coefficient = coefficient;
        this.volumeHoraire = volumeHoraire; this.idEnseignant = idEnseignant;
    }

    public int getId()            { return id; }
    public String getNom()        { return nom; }
    public int getCoefficient()   { return coefficient; }
    public int getVolumeHoraire() { return volumeHoraire; }
    public int getIdEnseignant()  { return idEnseignant; }

    public void setNom(String v)           { nom = v; }
    public void setCoefficient(int v)      { coefficient = v; }
    public void setVolumeHoraire(int v)    { volumeHoraire = v; }
    public void setIdEnseignant(int v)     { idEnseignant = v; }

    @Override public String toString() { return id + " - " + nom; }
}
