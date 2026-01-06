// Fichier : Main.java (version Swing)
package gestion.departements;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class Main {
    private static JFrame frame;
    private static JList<String> listeDepartements;
    private static DefaultListModel<String> modelListe;
    private static JTextArea zoneDetails;

    public static void main(String[] args) {
        // Charger les données au démarrage
        PersistanceCSV.charger();

        // Créer l'interface graphique
        SwingUtilities.invokeLater(() -> {
            frame = new JFrame("Gestion des Départements");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);
            frame.setLayout(new BorderLayout());

            // Liste des départements
            modelListe = new DefaultListModel<>();
            listeDepartements = new JList<>(modelListe);
            mettreAJourListe();

            JScrollPane scrollListe = new JScrollPane(listeDepartements);
            frame.add(scrollListe, BorderLayout.WEST);

            // Zone de détails
            zoneDetails = new JTextArea();
            zoneDetails.setEditable(false);
            frame.add(new JScrollPane(zoneDetails), BorderLayout.CENTER);

            // Panneau de boutons
            JPanel panneauBoutons = new JPanel();
            JButton btnAjouterDept = new JButton("Ajouter Département");
            JButton btnSupprimerDept = new JButton("Supprimer Département");
            JButton btnAjouterEmp = new JButton("Ajouter Employé");
            JButton btnDesignerResp = new JButton("Désigner Responsable");
            JButton btnActualiser = new JButton("Actualiser");

            panneauBoutons.add(btnAjouterDept);
            panneauBoutons.add(btnSupprimerDept);
            panneauBoutons.add(btnAjouterEmp);
            panneauBoutons.add(btnDesignerResp);
            panneauBoutons.add(btnActualiser);

            frame.add(panneauBoutons, BorderLayout.SOUTH);

            // Actions des boutons
            btnAjouterDept.addActionListener(e -> ajouterDepartementGUI());
            btnSupprimerDept.addActionListener(e -> supprimerDepartementGUI());
            btnAjouterEmp.addActionListener(e -> ajouterEmployeGUI());
            btnDesignerResp.addActionListener(e -> designerResponsableGUI());
            btnActualiser.addActionListener(e -> mettreAJourListeEtDetails());

            // Sélection dans la liste
            listeDepartements.addListSelectionListener(e -> afficherDetailsDepartement());

            frame.setVisible(true);
        });
    }

    private static void mettreAJourListe() {
        modelListe.clear();
        for (Departement d : GestionDepartements.getListeDepartements()) {
            String resp = d.getResponsable() != null ? " (Resp: " + d.getResponsable().getNom() + ")" : "";
            modelListe.addElement(d.getNom() + resp + " - " + d.getNombrePersonnes() + " employés");
        }
    }

    private static void mettreAJourListeEtDetails() {
        mettreAJourListe();
        afficherDetailsDepartement();
        PersistanceCSV.sauvegarder();
    }

    private static Departement getDepartementSelectionne() {
        int index = listeDepartements.getSelectedIndex();
        if (index == -1) return null;
        return GestionDepartements.getListeDepartements().get(index);
    }

    private static void afficherDetailsDepartement() {
        Departement dept = getDepartementSelectionne();
        if (dept == null) {
            zoneDetails.setText("Sélectionnez un département pour voir les détails.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Département : ").append(dept.getNom()).append("\n");
        sb.append("Responsable : ").append(dept.getResponsable() != null ? dept.getResponsable().getNom() : "Aucun").append("\n");
        sb.append("Nombre d'employés : ").append(dept.getNombrePersonnes()).append("\n\n");
        sb.append("Liste des employés :\n");
        for (Employe e : dept.getEmployes()) {
            sb.append("- ").append(e.toString()).append("\n");
        }
        zoneDetails.setText(sb.toString());
    }

    private static void ajouterDepartementGUI() {
        String nom = JOptionPane.showInputDialog(frame, "Nom du nouveau département :");
        if (nom == null || nom.trim().isEmpty()) return;
        try {
            Departement dept = new Departement(nom.trim());
            GestionDepartements.ajouterDepartement(dept);
            mettreAJourListeEtDetails();
            JOptionPane.showMessageDialog(frame, "Département ajouté !");
        } catch (DepartementException ex) {
            JOptionPane.showMessageDialog(frame, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void supprimerDepartementGUI() {
        Departement dept = getDepartementSelectionne();
        if (dept == null) {
            JOptionPane.showMessageDialog(frame, "Sélectionnez un département.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(frame, "Supprimer " + dept.getNom() + " ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                GestionDepartements.supprimerDepartement(dept);
                mettreAJourListeEtDetails();
                JOptionPane.showMessageDialog(frame, "Département supprimé !");
            } catch (DepartementException ex) {
                JOptionPane.showMessageDialog(frame, "Impossible : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static void ajouterEmployeGUI() {
        Departement dept = getDepartementSelectionne();
        if (dept == null) {
            JOptionPane.showMessageDialog(frame, "Sélectionnez un département.");
            return;
        }
        String nom = JOptionPane.showInputDialog(frame, "Nom de l'employé :");
        if (nom == null || nom.trim().isEmpty()) return;
        String poste = JOptionPane.showInputDialog(frame, "Poste (laisser vide si aucun) :", "Employé");
        if (poste == null) poste = "Employé";

        try {
            Employe emp = new Employe(nom.trim(), poste);
            dept.ajouterEmploye(emp);
            mettreAJourListeEtDetails();
            JOptionPane.showMessageDialog(frame, "Employé ajouté !");
        } catch (DepartementException ex) {
            JOptionPane.showMessageDialog(frame, "Erreur : " + ex.getMessage());
        }
    }

    private static void designerResponsableGUI() {
        Departement dept = getDepartementSelectionne();
        if (dept == null) {
            JOptionPane.showMessageDialog(frame, "Sélectionnez un département.");
            return;
        }
        List<Employe> employes = dept.getEmployes();
        if (employes.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Aucun employé dans ce département.");
            return;
        }

        Object[] options = employes.toArray();
        Employe choisi = (Employe) JOptionPane.showInputDialog(frame, "Choisir le responsable :", "Désigner responsable",
                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

        if (choisi == null) return;

        Responsable resp;
        if (choisi instanceof Responsable) {
            resp = (Responsable) choisi;
        } else {
            resp = new Responsable(choisi.getNom(), choisi.getPoste(), "Responsable");
            try {
                dept.retirerEmploye(choisi);
                dept.ajouterEmploye(resp);
            } catch (DepartementException ex) {
                JOptionPane.showMessageDialog(frame, "Erreur interne : " + ex.getMessage());
                return;
            }
        }

        try {
            dept.setResponsable(resp);
            mettreAJourListeEtDetails();
            JOptionPane.showMessageDialog(frame, resp.getNom() + " est maintenant responsable !");
        } catch (DepartementException ex) {
            JOptionPane.showMessageDialog(frame, "Erreur : " + ex.getMessage());
        }
    }
}