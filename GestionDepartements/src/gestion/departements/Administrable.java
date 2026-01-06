// Administrable.java
package gestion.departements;

public interface Administrable {
    void ajouterEmploye(Employe employe) throws DepartementException;
    void retirerEmploye(Employe employe) throws DepartementException;
}