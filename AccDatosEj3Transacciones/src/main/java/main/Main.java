package main;

import utils.ProfesorAsignaturaDAO;

public class Main {
    
    public static void main(String[] args) {
        ProfesorAsignaturaDAO dao = new ProfesorAsignaturaDAO();
        
        System.out.println("=== INICIANDO IMPORTACIÓN ===\n");
        
        dao.importarDesdeArchivo("datos.txt");
        
        System.out.println("\n=== IMPORTACIÓN FINALIZADA ===");
    }
}