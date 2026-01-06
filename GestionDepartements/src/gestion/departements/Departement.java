package gestion.departements;

import java.util.ArrayList;
import java.util.List;

public class Departement extends UniteOrganisationnelle implements Administrable {
    private Responsable responsable;
    private List<Employe> employes = new ArrayList<>();

    public Departement(String nom) throws DepartementException {
        super(nom, 0); // nombrePersonnes commence à 0
        if (nom == null || nom.trim().isEmpty()) {
            throw new DepartementException("Le nom du département ne peut pas être vide.");
        }
    }

    
 // Dans Departement.java
    public void ajouterEmployeAvecControle(Employe employe) throws DepartementException {
        // même code que précédemment avec les contrôles et throws
    
        if (employe == null) {
            throw new DepartementException("Impossible d'ajouter un employé null.");
        }
        if (employe.getDepartement() != null && employe.getDepartement() != this) {
            throw new DepartementException("Cet employé est déjà rattaché à un autre département : " 
                + employe.getDepartement().getNom());
        }
        if (employes.contains(employe)) {
            return; // déjà présent, on ne fait rien
        }

        employes.add(employe);
        employe.setDepartement(this); // lien bidirectionnel
        setNombrePersonnes(getNombrePersonnes() + 1); // mise à jour auto
    }
    
    @Override
    public void ajouterEmploye(Employe employe)throws DepartementException {
        try {
            ajouterEmployeAvecControle(employe);
        } catch (DepartementException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        setNombrePersonnes(getNombrePersonnes() + 1);
        PersistanceCSV.sauvegarder();  // ← Ajoute cette ligne
    }
    
    

    @Override
    public void retirerEmploye(Employe employe) throws DepartementException {
        if (employe == null) {
            throw new DepartementException("Impossible de retirer un employé null.");
        }
        if (!employes.contains(employe)) {
            throw new DepartementException("Cet employé n'appartient pas à ce département.");
        }
        if (employe == responsable) {
            throw new DepartementException("Impossible de retirer le responsable du département sans le remplacer d'abord.");
        }

        employes.remove(employe);
        employe.setDepartement(null); // on casse le lien
        setNombrePersonnes(getNombrePersonnes() - 1);
    }

    // Méthode pour assigner un responsable
    public void setResponsable(Responsable nouveauResponsable) throws DepartementException {
        if (nouveauResponsable == null) {
            // On autorise à enlever le responsable actuel
            if (this.responsable != null) {
                this.responsable.setDepartementDirige(null);
            }
            this.responsable = null;
            return;
        }

        // Vérifie que le nouveau responsable appartient bien à ce département
        if (!employes.contains(nouveauResponsable) && nouveauResponsable.getDepartement() != this) {
            throw new DepartementException("Le responsable doit d'abord être employé dans ce département.");
        }

        // Si l'ancien responsable existe, on le "dégrade"
        if (this.responsable != null) {
            this.responsable.setDepartementDirige(null);
        }

        this.responsable = nouveauResponsable;
        nouveauResponsable.setDepartementDirige(this); // lien bidirectionnel
    }

    // Getters
    public Responsable getResponsable() {
        return responsable;
    }

    public List<Employe> getEmployes() {
        return new ArrayList<>(employes); // retour copie pour éviter modification externe
    }
    
    
    

    @Override
    public String toString() {
        String resp = (responsable != null) ? responsable.getNom() : "Aucun";
        return "Département : " + getNom() + 
               " | Responsable : " + resp + 
               " | Employés : " + getNombrePersonnes();
    }
}