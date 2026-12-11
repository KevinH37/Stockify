package sv.edu.itca.appcoleccion.models;

public class Plataforma {
    private int id;
    private String nombre;
    private String fabricante; // Nintendo, Sony, Microsoft

    // Constructor vacío
    public Plataforma() {
    }

    // Constructor con parámetros
    public Plataforma(String nombre, String fabricante) {
        this.nombre = nombre;
        this.fabricante = fabricante;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getFabricante() {
        return fabricante;
    }

    public void setFabricante(String fabricante) {
        this.fabricante = fabricante;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
