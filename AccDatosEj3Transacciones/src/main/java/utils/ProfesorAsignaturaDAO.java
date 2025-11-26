package utils;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import models.Asignatura;
import models.Profesor;
import conexion.*;

public class ProfesorAsignaturaDAO {

	// metodo que lee el archivo y trata el texto para posteriormente poder subirlo a la base de datos
	public void importarDesdeArchivo(String Archivo) {

	    try (BufferedReader lector = new BufferedReader(new FileReader(Archivo))) {

	        String linea; 
	        Profesor profe = null;        // Necesario iniciarlo en null
	        List<Asignatura> asignaturas = new ArrayList<>();

	        while ((linea = lector.readLine()) != null) {

	            linea = linea.trim(); // nos quitamos los espacios

	            // if para indicar en que tipo de linea nos encontramos
	            if (linea.startsWith("Profesor")) {

	                //SI YA HABÍA UN PROFESOR, LO GUARDAMOS ANTES DE CREAR OTRO
	                if (profe != null) {
	                    guardarProfesorConAsignaturas(profe, asignaturas);
	                }

	                // tratamos la linea de profesor
	                String[] campos = linea.split(";");
	                // relleno los datos del profe
	                profe = new Profesor(
	                    campos[1].trim(), 
	                    campos[2].trim(), 
	                    campos[3].trim(), 
	                    campos[4].trim()
	                );

	                // se reinicia la lista de asignaturas para este profesor
	                asignaturas = new ArrayList<>();
	            }

	            else if (linea.startsWith("Asignatura")) {
	                String[] campos = linea.split(";");
	                Asignatura a = new Asignatura(
	                    campos[1].trim(), 
	                    campos[2].trim(), 
	                    0
	                );

	                //AÑADIR LA ASIGNATURA A LA LISTA
	                asignaturas.add(a);
	            }
	        }

	        //GUARDAR EL ÚLTIMO PROFESOR AL SALIR DEL BUCLE
	        if (profe != null) {
	            guardarProfesorConAsignaturas(profe, asignaturas);
	        }

	    } catch (IOException e) {
	        e.printStackTrace();
	    }
	}

	/**
     * Inserta un profesor y devuelve su ID generado
     */
    private int insertarProfesor(Connection cn, Profesor profesor) throws SQLException {
        String sql = "INSERT INTO profesor (DNI, Nombre, Departamento, Telefono) VALUES (?, ?, ?, ?)";
        
        //preparamos el statement le pasamos la sentencia y PreparedStatement.RETURN_GENERATED_KEYS es para que genere un id unico por fila
        try (PreparedStatement pstmt = cn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            
        	//setteamos cada uno de los datos del profesor
            pstmt.setString(1, profesor.getDni());
            pstmt.setString(2, profesor.getNombre());
            pstmt.setString(3, profesor.getDepartamento());
            pstmt.setString(4, profesor.getTelefono());
            
            
            pstmt.executeUpdate();
            
            //llamamos a la sentencia y le pedimos que nos de la llave autogenerada por insertar el profe
            ResultSet rs = pstmt.getGeneratedKeys();
            
            
            if (rs.next()) {
                return rs.getInt(1); // el uno indica la columna, este metodo nos devuelve el id del profe si es que se genero
            } else {
                throw new SQLException("No se pudo obtener el ID del profesor");
            }
        }
    }
    
    /**
     * Inserta una asignatura. Igual que el profe
     */
    private void insertarAsignatura(Connection cn, Asignatura asignatura, int idProfesor) throws SQLException {
        
    	  //FORZAR ERROR PARA PROBAR ROLLBACK
        if (asignatura.getCodAsignatura().equals("1DAM_LM")) {
            throw new SQLException("ERROR FORZADO PARA PROBAR ROLLBACK");
        }

    	
    	
    	String sql = "INSERT INTO asignatura (CodAsignatura, Nombre, IdProfesor) VALUES (?, ?, ?)";
        
        try (PreparedStatement pstmt = cn.prepareStatement(sql)) {
            pstmt.setString(1, asignatura.getCodAsignatura());
            pstmt.setString(2, asignatura.getNombre());
            pstmt.setInt(3, idProfesor);
            pstmt.executeUpdate();
        }
    }
	
	/**
     * Guarda un profesor y sus asignaturas en una TRANSACCIÓN. Es decir como realizar una transaccion paso a paso
     */
    private void guardarProfesorConAsignaturas(Profesor profesor, List<Asignatura> asignaturas) {
        Connection cn = null;
        
        try {
            cn = Conexion.conectar();
            
            cn.setAutoCommit(false);  // Para iniciar la transacion primero que todo dejamos los autocommits desactivados
            //insertamos el profesor pasandole la conexion y el objeto
            int idProfesor = insertarProfesor(cn, profesor);
            //obtenemos la id del profesor
            profesor.setIdProfesor(idProfesor);
            
            
            System.out.println("Profesor insertado: " + profesor);
            
            // una vez hemos insertado el profesor insertamos todas las asignaturas segun su id
            
            //"mientras haya asignaturas en la lista"
            for (Asignatura asignatura : asignaturas) {
                insertarAsignatura(cn, asignatura, idProfesor);
                System.out.println("Asignatura insertada: " + asignatura);
            }
            
            //hacemos el commit y se ejecuta en la base de datos
            cn.commit();
            System.out.println("Transacción confirmada para: " + profesor.getNombre());
            
        } catch (SQLException e) {
            System.err.println("Error en transacción: " + e.getMessage());
            if (cn != null) {
                try {
                    cn.rollback();
                    System.err.println("Transacción revertida");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } finally {
            if (cn != null) {
                try {
                    cn.setAutoCommit(true);
                    cn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
}
	
	
	
	
	

