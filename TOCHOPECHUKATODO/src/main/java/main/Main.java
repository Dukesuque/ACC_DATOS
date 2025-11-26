package main;

import dao.EmpleadoDAO;
import model.Empleado;

public class Main {

	public static void main(String[] args) {
		EmpleadoDAO dao = new EmpleadoDAO();

		try {
			System.out.println("========== EXAMEN 1 ==========\n");

			// PARTE 1 - CRUD
			System.out.println("--- PARTE 1: CRUD ---");

			// Crear
			Empleado nuevo = new Empleado("Pedro", "García", 2000.00, "Ventas");
			int id = dao.crear(nuevo);
			System.out.println("✓ Creado con ID: " + id);

			// Leer todos
			System.out.println("\nEmpleados:");
			dao.leerTodos().forEach(System.out::println);

			// Actualizar
			nuevo.setId(id);
			nuevo.setSalario(2200.00);
			dao.actualizar(nuevo);
			System.out.println("✓ Actualizado");

			// Eliminar
			dao.eliminar(id);
			System.out.println("✓ Eliminado\n");

			// PARTE 2 - EXPORTAR
			System.out.println("--- PARTE 2: EXPORTAR CSV ---");
			dao.exportarCSV("empleados_export.csv");
			System.out.println();

			// PARTE 3 - BATCH
			System.out.println("--- PARTE 3: BATCH PROCESSING ---");
			int afectados = dao.aumentarSalarioDepartamento("Ventas", 10);
			System.out.println("✓ Empleados actualizados: " + afectados);
			System.out.println();

			// PARTE 4 - PROCEDURE
			System.out.println("--- PARTE 4: PROCEDIMIENTO ---");
			dao.actualizarSalarioProcedure(1, 100.00);

			// Verificar cambios
			System.out.println("\nEmpleados después de cambios:");
			dao.leerTodos().forEach(System.out::println);

			System.out.println("\n========== FIN ==========");

		} catch (Exception e) {
			System.err.println("ERROR: " + e.getMessage());
			e.printStackTrace();
		}
	}
}
