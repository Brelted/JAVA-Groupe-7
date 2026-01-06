// Fichier : UniteOrganisationnelle.java
package gestion.departements;

public abstract class UniteOrganisationnelle {
    private String nom;
    private int nombrePersonnes;

    public UniteOrganisationnelle(String nom, int nombrePersonnes) {
        this.nom = nom;
        this.nombrePersonnes = nombrePersonnes;
    }

    // Getters et setters
    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getNombrePersonnes() {
        return nombrePersonnes;
    }

    public void setNombrePersonnes(int nombrePersonnes) {
        this.nombrePersonnes = nombrePersonnes;
    }
}