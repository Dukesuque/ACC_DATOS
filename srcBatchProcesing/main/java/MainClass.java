import java.sql.*;

/**
 * Batch Processing Simple - Envía sentencias SQL en lotes de 5
 */
public class MainClass {
    
    public static void main(String[] args) {
        
        // 1. CONEXIÓN A LA BASE DE DATOS
        String url = "jdbc:mysql://localhost:3306/bd_neptuno2";
        String user = "root";
        String password = "tu_password";
        
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            
            conn.setAutoCommit(false); // Importante para batch
            
            // 2. BATCH INSERT - Insertar 10 clientes en lotes de 5
            hacerInserts(conn);
            
            // 3. BATCH UPDATE - Actualizar 10 clientes en lotes de 5
            
            System.out.println("\n✓ TODO COMPLETADO");
            
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
    
    
 static void hacerInserts(Connection conn) throws SQLException {
        
        String sql = "INSERT INTO clientes (idCliente, NombreCompania, Ciudad, Pais) VALUES (?, ?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        
        System.out.println("=== INSERTS ===");
        
        // 10 clientes de ejemplo
        String[][] datos = {
            {"C01", "Empresa 1", "Madrid", "España"},
            {"C02", "Empresa 2", "Barcelona", "España"},
            {"C03", "Empresa 3", "Valencia", "España"},
            {"C04", "Empresa 4", "Sevilla", "España"},
            {"C05", "Empresa 5", "Málaga", "España"},
            {"C06", "Empresa 6", "Bilbao", "España"},
            {"C07", "Empresa 7", "Zaragoza", "España"},
            {"C08", "Empresa 8", "Murcia", "España"},
            {"C09", "Empresa 9", "Alicante", "España"},
            {"C10", "Empresa 10", "Córdoba", "España"}
        };
        
        int contador = 0;
        int lote = 1;
        
        for (int i = 0; i < datos.length; i++) {
            // Poner valores en la sentencia SQL
            ps.setString(1, datos[i][0]);
            ps.setString(2, datos[i][1]);
            ps.setString(3, datos[i][2]);
            ps.setString(4, datos[i][3]);
            
            ps.addBatch(); // Añadir al lote
            contador++;
            
            // Cuando llegamos a 5 sentencias, ejecutar el lote
            if (contador == 5 || i == datos.length - 1) {
                ps.executeBatch(); // Ejecutar todas las sentencias del lote
                conn.commit();     // Confirmar cambios
                
                System.out.println("Lote " + lote + ": " + contador + " inserts");
                
                contador = 0;
                lote++;
            }
        }
        
        ps.close();
    }
}