package modelo;

public class Carrera {
    private int id;               // nuevo campo
    private String nombreCarrera;

    // Constructor completo
    public Carrera(int id, String nombreCarrera) {
        this.id = id;
        this.nombreCarrera = nombreCarrera;
    }

    // Constructor solo con nombre (opcional)
    public Carrera(String nombreCarrera) {
        this.nombreCarrera = nombreCarrera;
    }

    // Getters y setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombreCarrera() {
        return nombreCarrera;
    }

    public void setNombreCarrera(String nombreCarrera) {
        this.nombreCarrera = nombreCarrera;
    }
}
