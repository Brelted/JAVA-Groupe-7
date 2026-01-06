package gestion.departements;

public class Responsable extends Employe {
    private String roleDirection;
    private Departement departementDirige;

    public Responsable(String nom, String poste, String roleDirection) {
        super(nom, poste);
        this.roleDirection = roleDirection;
    }

    public String getRoleDirection() { return roleDirection; }
    public void setRoleDirection(String roleDirection) { this.roleDirection = roleDirection; }

    public Departement getDepartementDirige() { return departementDirige; }
    public void setDepartementDirige(Departement departementDirige) { this.departementDirige = departementDirige; }

    @Override
    public String toString() {
        return super.toString() + " [Responsable - " + roleDirection + "]";
    }
}