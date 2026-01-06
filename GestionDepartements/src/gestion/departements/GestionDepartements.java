// Fichier : GestionDepartements.java
package gestion.departements;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GestionDepartements {
    private static List<Departement> listeDepartements = new ArrayList<>();

    // Ajouter un département
    public static void ajouterDepartement(Departement dept) throws DepartementException {
        if (dept == null) {
            throw new DepartementException("Impossible d'ajouter un département null.");
        }
        if (listeDepartements.contains(dept)) {
            throw new DepartementException("Ce département existe déjà.");
        }
        if (trouverParNom(dept.getNom()) != null) {
            throw new DepartementException("Un département avec le nom '" + dept.getNom() + "' existe déjà.");
        }
        listeDepartements.add(dept);
    }

    // Supprimer un département
    public static void supprimerDepartement(Departement dept) throws DepartementException {
        if (dept == null) {
            throw new DepartementException("Impossible de supprimer un département null.");
        }
        if (!listeDepartements.contains(dept)) {
            throw new DepartementException("Ce département n'existe pas dans la liste.");
        }
        if (dept.getNombrePersonnes() > 0) {
            throw new DepartementException("Impossible de supprimer un département contenant des employés. Retirez-les d'abord.");
        }
        listeDepartements.remove(dept);
    }

    // Modifier le nom d’un département
    public static void modifierNomDepartement(Departement dept, String nouveauNom) throws DepartementException {
        if (nouveauNom == null || nouveauNom.trim().isEmpty()) {
            throw new DepartementException("Le nouveau nom ne peut pas être vide.");
        }
        if (trouverParNom(nouveauNom) != null && !trouverParNom(nouveauNom).equals(dept)) {
            throw new DepartementException("Un autre département porte déjà ce nom.");
        }
        dept.setNom(nouveauNom);
    }

    // Afficher tous les départements
    public static void afficherTous() {
        if (listeDepartements.isEmpty()) {
            System.out.println("Aucun département enregistré.");
            return;
        }
        System.out.println("\n=== Liste des départements ===");
        for (Departement d : listeDepartements) {
            System.out.println(d);
            System.out.println("   Employés :");
            for (Employe e : d.getEmployes()) {
                System.out.println("     - " + e);
            }
            System.out.println();
        }
    }

    // Recherche par nom (partiel)
    public static List<Departement> rechercherParNom(String terme) {
        if (terme == null || terme.trim().isEmpty()) {
            return new ArrayList<>(listeDepartements);
        }
        String termeLower = terme.toLowerCase();
        return listeDepartements.stream()
                .filter(d -> d.getNom().toLowerCase().contains(termeLower))
                .collect(Collectors.toList());
    }

    // Recherche par responsable
    public static List<Departement> rechercherParResponsable(String nomResponsable) {
        if (nomResponsable == null || nomResponsable.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String nomLower = nomResponsable.toLowerCase();
        return listeDepartements.stream()
                .filter(d -> d.getResponsable() != null && 
                             d.getResponsable().getNom().toLowerCase().contains(nomLower))
                .collect(Collectors.toList());
    }

    // Statistiques
    public static int getNombreTotalDepartements() {
        return listeDepartements.size();
    }

    public static double getNombreMoyenEmployesParDepartement() {
        if (listeDepartements.isEmpty()) return 0.0;
        int totalEmployes = listeDepartements.stream()
                .mapToInt(Departement::getNombrePersonnes)
                .sum();
        return (double) totalEmployes / listeDepartements.size();
    }

    // Méthode utilitaire : trouver par nom exact
    public static Departement trouverParNom(String nom) {
        if (nom == null) return null;
        return listeDepartements.stream()
                .filter(d -> d.getNom().equalsIgnoreCase(nom))
                .findFirst()
                .orElse(null);
    }

    // Getter pour la liste (copie défensive)
    public static List<Departement> getListeDepartements() {
        return new ArrayList<>(listeDepartements);
    }
}