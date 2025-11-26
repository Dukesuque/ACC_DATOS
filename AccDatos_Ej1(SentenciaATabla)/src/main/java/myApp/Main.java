package myApp;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;

import conexion.Conexion;

public class Main {

	public static void main(String[] args) {
		TablaaTxt("empleados");
	}

	
	/*
	 * metodo que realiza una sentencia de sql y la 
	 * */
	
	public static void TablaaTxt(String tabla) {

		//creamos la instacia de conexion
		Connection conexion = new Conexion().conectar();
		
		try (	
			// le decimos a la base de datos que vamos a realizar una sentencia con el St
				Statement st = conexion.createStatement(); // La conexion es su lanzador
				
				/*con resulset realizamos la sentencia y la guardamos. 
				 * ExecuteQuery ejecuta sentencias de Sql tipo String
				*/
				ResultSet datos = st.executeQuery("SELECT * FROM " + tabla);
				// "objeto libreta al cual le pasamos el boli para escribir"
				BufferedWriter escritorArchivo = new BufferedWriter(new FileWriter(tabla + ".txt"))) {
			
				// ResultSetMetaData nos da las "stats" de la sentencia que 
				ResultSetMetaData columnas = datos.getMetaData();
				int nColumnas = columnas.getColumnCount();

				
				//metodo para escribir el archivo
			while (datos.next()) {
				for (int i = 1; i <= nColumnas; i++) {

					escritorArchivo.write(datos.getString(i));

					if (i < nColumnas)
						escritorArchivo.write("\t");

				}
				escritorArchivo.newLine();
			}
			System.out.println("archivo ha sido creado y su nombre es: " + tabla + ".txt");
			
		} catch (Exception e) {
            e.printStackTrace();
		}

	}

}
