package dao;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import config.Conexion;
import model.Empleado;

public class EmpleadoDAO {
    
    // ========================================
    // PARTE 1: CRUD (40%)
    // ========================================
    
    /**
     * Método que crea un empleado en la base de datos
     * @param emp objeto Empleado con los datos a insertar
     * @return el ID generado automáticamente, o -1 si falla
     */
    public int crear(Empleado emp) throws SQLException {
        // Preparamos la sentencia SQL (sin el ID porque es autoincremental)
        String sql = "INSERT INTO empleados (nombre, apellido, salario, departamento) VALUES (?, ?, ?, ?)";
        
        // Try-with-resources: cierra automáticamente la conexión y el PreparedStatement
        try (Connection cn = Conexion.conectar();
             // PreparedStatement.RETURN_GENERATED_KEYS nos permite obtener el ID que se genera automáticamente
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            // Setteamos cada uno de los parámetros (los ? del SQL)
            ps.setString(1, emp.getNombre());      // Primer ?
            ps.setString(2, emp.getApellido());    // Segundo ?
            ps.setDouble(3, emp.getSalario());     // Tercer ?
            ps.setString(4, emp.getDepartamento()); // Cuarto ?
            
            // Ejecutamos el INSERT
            ps.executeUpdate();
            
            // Obtenemos el ID que se generó automáticamente
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1); // Devolvemos el ID (columna 1)
            }
        }
        // Si algo falla, devolvemos -1
        return -1;
    }
    
    /**
     * Lee todos los empleados de la base de datos
     * @return lista con todos los empleados
     */
    public List<Empleado> leerTodos() throws SQLException {
        // Creamos la lista vacía donde guardaremos los empleados
        List<Empleado> lista = new ArrayList<>();
        
        // SQL simple: traer todos los registros
        String sql = "SELECT * FROM empleados";
        
        // Try-with-resources: cierra automáticamente los recursos
        try (Connection cn = Conexion.conectar();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            // Mientras haya filas en el resultado...
            while (rs.next()) {
                // Creamos un objeto Empleado con los datos de cada fila
                lista.add(new Empleado(
                    rs.getInt("id"),              // Columna id
                    rs.getString("nombre"),       // Columna nombre
                    rs.getString("apellido"),     // Columna apellido
                    rs.getDouble("salario"),      // Columna salario
                    rs.getString("departamento")  // Columna departamento
                ));
            }
        }
        // Devolvemos la lista completa
        return lista;
    }
    
    /**
     * Actualiza los datos de un empleado existente
     * @param emp objeto Empleado con los nuevos datos (debe tener el ID)
     * @return true si se actualizó correctamente, false si no
     */
    public boolean actualizar(Empleado emp) throws SQLException {
        // SQL para actualizar: modificamos todos los campos del empleado con ese ID
        String sql = "UPDATE empleados SET nombre=?, apellido=?, salario=?, departamento=? WHERE id=?";
        
        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            // Setteamos los nuevos valores
            ps.setString(1, emp.getNombre());
            ps.setString(2, emp.getApellido());
            ps.setDouble(3, emp.getSalario());
            ps.setString(4, emp.getDepartamento());
            ps.setInt(5, emp.getId()); // El ID para saber QUÉ empleado actualizar
            
            // executeUpdate() devuelve el número de filas afectadas
            // Si es mayor que 0, significa que se actualizó algo
            return ps.executeUpdate() > 0;
        }
    }
    
    /**
     * Elimina un empleado por su ID
     * @param id el ID del empleado a eliminar
     * @return true si se eliminó, false si no existía
     */
    public boolean eliminar(int id) throws SQLException {
        // SQL simple: borrar el registro con ese ID
        String sql = "DELETE FROM empleados WHERE id=?";
        
        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            // Setteamos el ID del empleado a eliminar
            ps.setInt(1, id);
            
            // Si se eliminó al menos 1 fila, devolvemos true
            return ps.executeUpdate() > 0;
        }
    }
    
    // ========================================
    // PARTE 2: EXPORTAR A CSV (30%)
    // ========================================
    
    /**
     * Exporta todos los empleados a un archivo CSV
     * @param archivo ruta del archivo donde guardar (ej: "empleados.csv")
     */
    public void exportarCSV(String archivo) throws Exception {
        // Primero obtenemos todos los empleados de la BD
        List<Empleado> empleados = leerTodos();
        
        // BufferedWriter para escribir en el archivo de forma eficiente
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo))) {
            
            // Escribir la cabecera del CSV (primera línea con los nombres de columnas)
            bw.write("id;nombre;apellido;salario;departamento");
            bw.newLine(); // Salto de línea
            
            // Para cada empleado, escribimos una línea en formato CSV
            for (Empleado emp : empleados) {
                // Formato: id;nombre;apellido;salario;departamento
                bw.write(String.format("%d;%s;%s;%.2f;%s", 
                    emp.getId(), 
                    emp.getNombre(), 
                    emp.getApellido(), 
                    emp.getSalario(), 
                    emp.getDepartamento()));
                bw.newLine(); // Salto de línea después de cada empleado
            }
        }
        // Mensaje de confirmación
        System.out.println("✓ Exportado: " + archivo);
    }
    
    // ========================================
    // PARTE 3: BATCH PROCESSING (15%)
    // ========================================
    
    /**
     * Aumenta el salario de todos los empleados de un departamento
     * usando batch processing (procesar en lotes)
     * @param departamento nombre del departamento (ej: "Ventas")
     * @param porcentaje porcentaje de aumento (ej: 10 para 10%)
     * @return número de empleados actualizados
     */
    public int aumentarSalarioDepartamento(String departamento, double porcentaje) throws SQLException {
        // SQL que multiplica el salario actual por un factor
        // Ejemplo: si porcentaje es 10%, multiplicamos por 1.10
        String sql = "UPDATE empleados SET salario = salario * ? WHERE departamento = ?";
        
        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            // Calculamos el multiplicador: 10% = 1.10, 5% = 1.05, etc.
            double multiplicador = 1 + (porcentaje / 100);
            
            // Setteamos los parámetros
            ps.setDouble(1, multiplicador);     // El factor por el que multiplicamos
            ps.setString(2, departamento);       // El departamento a filtrar
            
            // addBatch() añade la operación al lote (batch)
            ps.addBatch();
            
            // executeBatch() ejecuta todas las operaciones del lote de una vez
            // Devuelve un array con el número de filas afectadas por cada operación
            int[] resultados = ps.executeBatch();
            
            // En este caso solo tenemos 1 operación, así que devolvemos su longitud
            return resultados.length;
        }
    }
    
    // ========================================
    // PARTE 4: PROCEDIMIENTO ALMACENADO (15%)
    // ========================================
    
    /**
     * Llama al procedimiento almacenado actualizar_salario
     * que está definido en MySQL
     * @param id ID del empleado
     * @param incremento cantidad en euros a aumentar (puede ser negativo)
     */
    public void actualizarSalarioProcedure(int id, double incremento) throws SQLException {
        // Sintaxis especial para llamar a procedimientos: {CALL nombre_procedure(?, ?)}
        String sql = "{CALL actualizar_salario(?, ?)}";
        
        try (Connection cn = Conexion.conectar();
             // CallableStatement es específico para llamar a procedimientos almacenados
             CallableStatement cs = cn.prepareCall(sql)) {
            
            // Setteamos los parámetros IN del procedimiento
            cs.setInt(1, id);              // Primer parámetro: ID del empleado
            cs.setDouble(2, incremento);   // Segundo parámetro: incremento en euros
            
            // execute() ejecuta el procedimiento
            cs.execute();
            
            System.out.println("✓ Procedimiento ejecutado");
        }
    }
}