package dao;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;

import models.*;

public class UtilFicherosCSV {

	// -----------------------------
	//  TU MÉTODO ORIGINAL (NO TOCADO)
	// -----------------------------
	public static ArrayList<Producto> listarProductos(String nombrefichero) {

		ArrayList<Producto> ListaProductos = new ArrayList<>();

		try (BufferedReader lector = new BufferedReader(new FileReader(nombrefichero))) {

			String linea = lector.readLine();  
			linea = lector.readLine();         

			while (linea != null) {

				String[] espacio = linea.split(";");

				for (int i = 0; i < espacio.length; i++) {
					espacio[i] = espacio[i].replace("\"", "");
				}

				int idCategoria = Integer.parseInt(espacio[0]);
				String nombre = espacio[1];
				double precio = Double.parseDouble(espacio[2]);
				int Categoria = Integer.parseInt(espacio[3]);

				ListaProductos.add(new Producto(idCategoria, nombre, precio, Categoria));

				linea = lector.readLine();
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return ListaProductos;
	}

	// =========================================
	//   EXPORTAR PEDIDOS FULL  (VERSIÓN SIMPLE)
	// =========================================
	private void exportarPedidosFull(String nombrFichero) {

		String sql =
				"SELECT p.id_pedido, p.fecha, c.id_cliente, c.nombre AS cliente_nombre, c.email, " +
						"pr.id_producto, pr.nombre AS producto_nombre, pr.precio, cat.id_categoria, cat.nombre AS categoria_nombre " +
						"FROM pedido p " +
						"JOIN cliente c ON p.id_cliente = c.id_cliente " +
						"JOIN lineapedido lp ON p.id_pedido = lp.id_pedido " +
						"JOIN producto pr ON lp.id_producto = pr.id_producto " +
						"JOIN categoria cat ON pr.id_categoria = cat.id_categoria " +
						"ORDER BY p.id_pedido;";

		try (PreparedStatement ps = cn.prepareStatement(sql);
			 ResultSet rs = ps.executeQuery();
			 FileWriter fw = new FileWriter(nombrFichero)) {

			int pedidoActual = -1;

			while (rs.next()) {

				int idPedido = rs.getInt("id_pedido");

				if (idPedido != pedidoActual) {

					pedidoActual = idPedido;

					fw.write("PEDIDO [" + idPedido + "]\n");
					fw.write(
							rs.getString("fecha") + ";" +
									rs.getInt("id_cliente") + ";" +
									rs.getString("cliente_nombre") + ";" +
									rs.getString("email") + "\n\n"
					);

					fw.write("LINEAS PEDIDO [" + idPedido + "]\n");
				}

				fw.write(
						rs.getInt("id_producto") + ";" +
								rs.getString("producto_nombre") + ";" +
								rs.getDouble("precio") + ";" +
								rs.getInt("id_categoria") + ";" +
								rs.getString("categoria_nombre") + "\n"
				);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}




	// =========================================
	//   IMPORTAR PEDIDOS FULL  (VERSIÓN SIMPLE)
	// =========================================
	public void importarPedidosFull(String nombrefichero) {

		try (BufferedReader br = new BufferedReader(new FileReader(nombrefichero))) {

			cn.setAutoCommit(false);

			String linea;
			int idPedidoActual = -1;

			while ((linea = br.readLine()) != null) {

				// ---------------------------
				// DETECTAR NUEVO PEDIDO
				// ---------------------------
				if (linea.startsWith("PEDIDO")) {

					idPedidoActual = Integer.parseInt(
							linea.substring(linea.indexOf("[") + 1, linea.indexOf("]"))
					);

					// leer datos del cliente
					String datosCliente = br.readLine();
					String[] campos = datosCliente.split(";");

					String fecha = campos[0];
					int idCliente = Integer.parseInt(campos[1]);
					String nombreCliente = campos[2];
					String emailCliente = campos[3];

					insertarPedido(idPedidoActual, fecha, idCliente, nombreCliente, emailCliente);

					br.readLine(); // línea en blanco
					br.readLine(); // línea "LINEAS PEDIDO [x]"

					continue;
				}

				// ---------------------------
				// LINEAS DEL PEDIDO
				// ---------------------------
				if (!linea.isEmpty()) {

					String[] datos = linea.split(";");

					int idProducto = Integer.parseInt(datos[0]);

					insertarLineaPedido(idPedidoActual, idProducto);
				}
			}

			cn.commit();

		} catch (Exception e) {
			try { cn.rollback(); } catch (Exception ex) {}
			e.printStackTrace();
		}
	}

	// ============================================================
	//    ESTOS DOS MÉTODOS LOS PONES TÚ (por tu estructura SQL)
	// ============================================================
	public void insertarPedido(int idPedido, String fecha, int idCliente, String nombre, String email) {
		// TU IMPLEMENTACIÓN AQUÍ
	}

	public void insertarLineaPedido(int idPedido, int idProducto) {
		// TU IMPLEMENTACIÓN AQUÍ
	}

}
