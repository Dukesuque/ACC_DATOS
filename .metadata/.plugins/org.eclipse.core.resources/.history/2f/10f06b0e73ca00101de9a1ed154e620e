package model;

public class Empleado {
    private int id;
    private String nombre;
    private String apellido;
    private double salario;
    private String departamento;
    
    public Empleado() {}
    
    public Empleado(String nombre, String apellido, double salario, String departamento) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.salario = salario;
        this.departamento = departamento;
    }
    
    public Empleado(int id, String nombre, String apellido, double salario, String departamento) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.salario = salario;
        this.departamento = departamento;
    }
    
    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    
    public double getSalario() { return salario; }
    public void setSalario(double salario) { this.salario = salario; }
    
    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }
    
    @Override
    public String toString() {
        return String.format("[%d] %s %s - %.2f€ - %s", id, nombre, apellido, salario, departamento);
    }
}