package models;

public class Asignatura {
    private String codAsignatura;
    private String nombre;
    private int idProfesor;  // FK al profesor
    
    // Constructor
    public Asignatura(String codAsignatura, String nombre, int idProfesor) {
        this.codAsignatura = codAsignatura;
        this.nombre = nombre;
        this.idProfesor = idProfesor;
    }
    
    // Getters y setters
    public String getCodAsignatura() { return codAsignatura; }
    public String getNombre() { return nombre; }
    public int getIdProfesor() { return idProfesor; }
    
    @Override
    public String toString() {
        return "Asignatura [Código=" + codAsignatura + ", Nombre=" + nombre + "]";
    }
}