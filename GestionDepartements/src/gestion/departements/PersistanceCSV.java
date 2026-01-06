// Fichier : PersistanceCSV.java
package gestion.departements;

import java.io.*;
import java.util.List;

public class PersistanceCSV {

    private static final String FICHIER = "departements.csv";
    private static final String SEPARATEUR = ";";

    // Sauvegarde tous les départements dans le CSV
    public static void sauvegarder() {
        List<Departement> departements = GestionDepartements.getListeDepartements();
        try (PrintWriter writer = new PrintWriter(new FileWriter(FICHIER))) {
            // Écrire chaque département, puis ses employés
            for (Departement dept : departements) {
                String respNom = (dept.getResponsable() != null) ? dept.getResponsable().getNom() : "";
                writer.println("DEPT" + SEPARATEUR + dept.getNom() + SEPARATEUR + respNom);

                for (Employe emp : dept.getEmployes()) {
                    String type = (emp instanceof Responsable) ? "RESP" : "EMP";
                    String role = (emp instanceof Responsable) ? ((Responsable) emp).getRoleDirection() : "";
                    writer.println(type + SEPARATEUR +
                                   dept.getNom() + SEPARATEUR +
                                   emp.getNom() + SEPARATEUR +
                                   emp.getPoste() + SEPARATEUR +
                                   role);
                }
            }
            System.out.println("✅ Données sauvegardées dans " + FICHIER);
        } catch (IOException e) {
            System.out.println("❌ Erreur sauvegarde : " + e.getMessage());
        }
    }

    // Charge les données depuis le CSV au démarrage
    public static void charger() {
        File file = new File(FICHIER);
        if (!file.exists()) {
            System.out.println("Aucun fichier de sauvegarde trouvé. Démarrage vide.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String ligne;
            Departement deptCourant = null;

            while ((ligne = reader.readLine()) != null) {
                String[] parts = ligne.split(SEPARATEUR);

                if (parts[0].equals("DEPT")) {
                    // Nouvelle ligne département
                    String nomDept = parts[1];
                    deptCourant = new Departement(nomDept);
                    GestionDepartements.ajouterDepartement(deptCourant);

                    if (!parts[2].isEmpty()) {
                        // Il y a un responsable nommé, on le créera plus tard quand on aura les employés
                        // On stocke temporairement le nom
                        deptCourant.setNom(parts[2]); // astuce temporaire, on corrigera après
                    }

                } else if (parts[0].equals("EMP") || parts[0].equals("RESP")) {
                    if (deptCourant == null) continue;

                    String nomDept = parts[1];
                    String nomEmp = parts[2];
                    String poste = parts[3];
                    String role = parts.length > 4 ? parts[4] : "";

                    Employe emp;
                    if (parts[0].equals("RESP")) {
                        emp = new Responsable(nomEmp, poste, role.isEmpty() ? "Responsable" : role);
                    } else {
                        emp = new Employe(nomEmp, poste);
                    }

                    deptCourant.ajouterEmploye(emp);

                    // Si le responsable était marqué dans la ligne DEPT, on le désigne maintenant
                    // (on compare par nom, c'est simple pour ce projet)
                    if (deptCourant.getResponsable() == null && nomEmp.equals(deptCourant.getNom())) {
                        deptCourant.setResponsable((Responsable) emp);
                    }
                }
            }
            System.out.println("✅ Données chargées depuis " + FICHIER);
        } catch (Exception e) {
            System.out.println("❌ Erreur chargement : " + e.getMessage());
        }
    }
}