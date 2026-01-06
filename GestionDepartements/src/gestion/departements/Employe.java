package gestion.departements;

public class Employe {
    private String nom;
    private String poste;
    private Departement departement;

    public Employe(String nom, String poste) {
        this.nom = nom;
        this.poste = poste;
    }

    // Getters et setters
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPoste() { return poste; }
    public void setPoste(String poste) { this.poste = poste; }

    public Departement getDepartement() { return departement; }
    public void setDepartement(Departement departement) { this.departement = departement; }

    @Override
    public String toString() {
        return nom + " (" + poste + ")";
    }
}