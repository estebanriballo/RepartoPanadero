package Dominio;

import java.util.*;

import Persistencia.AgenteBD;

/**
 * Catálogo de productos disponibles en la panadería.
 *
 * <p>Combina los productos añadidos en memoria con los de la tabla
 * {@code producto} de la base de datos (vía {@link AgenteBD}). Si la base de
 * datos no está disponible, funciona solo con la lista en memoria.</p>
 */
public class Catalogo {

	private final List<Producto> productos = new ArrayList<Producto>();

	public Catalogo() {
	}

	/**
	 * @return lista de productos del catálogo (copia; nunca null). Incluye los
	 *         productos de la base de datos y los añadidos en memoria, sin
	 *         duplicar por id.
	 */
	public List<Producto> obtenerProductos() {
		Map<String, Producto> porId = new LinkedHashMap<String, Producto>();
		// Productos de la base de datos.
		for (Producto p : cargarProductosBD()) {
			String clave = claveProducto(p);
			if (clave != null) {
				porId.put(clave, p);
			} else {
				porId.put("mem:" + porId.size(), p);
			}
		}
		// Productos en memoria (añadidos en esta sesión); prevalecen sobre la BD.
		for (Producto p : productos) {
			if (p == null) {
				continue;
			}
			String clave = claveProducto(p);
			if (clave != null) {
				porId.put(clave, p);
			} else {
				porId.put("mem:" + porId.size(), p);
			}
		}
		return new ArrayList<Producto>(porId.values());
	}

	/**
	 * Añade un producto al catálogo (en memoria) y, si la base de datos está
	 * disponible, lo inserta en la tabla {@code producto}.
	 *
	 * @param producto producto a añadir (null se ignora)
	 * @return true si se añadió
	 */
	public boolean agregarProducto(Producto producto) {
		if (producto == null) {
			return false;
		}
		productos.add(producto);
		insertarProductoBD(producto);
		return true;
	}

	/**
	 * Elimina todos los productos del catálogo en memoria.
	 */
	public void limpiar() {
		productos.clear();
	}

	// ------------------------------------------------------------------
	// Persistencia
	// ------------------------------------------------------------------

	private static List<Producto> cargarProductosBD() {
		List<Producto> resultado = new ArrayList<Producto>();
		try {
			AgenteBD agente = AgenteBD.getAgenteBD();
			Vector<Object> filas = agente.nsert(
					"SELECT id, nombre, descripcion, disponibilidad FROM producto");
			if (filas == null) {
				return resultado;
			}
			for (Object filaObj : filas) {
				Vector<?> fila = (Vector<?>) filaObj;
				String id = str(fila, 0);
				String nombre = str(fila, 1);
				String descripcion = str(fila, 2);
				boolean disponibilidad = bool(fila, 3);
				resultado.add(new Producto(id, nombre, descripcion, disponibilidad));
			}
		} catch (Throwable t) {
			// Base de datos no disponible: usar solo memoria.
		}
		return resultado;
	}

	private static void insertarProductoBD(Producto p) {
		try {
			if (p.getId() == null || p.getId().trim().isEmpty() || p.getNombre() == null) {
				return;
			}
			AgenteBD agente = AgenteBD.getAgenteBD();
			String sql = "INSERT INTO producto (id, nombre, descripcion, disponibilidad) VALUES ("
					+ quote(p.getId()) + ", "
					+ quote(p.getNombre()) + ", "
					+ quote(p.getDescripcion()) + ", "
					+ (p.isDisponibilidad() ? "1" : "0") + ") "
					+ "ON DUPLICATE KEY UPDATE nombre=VALUES(nombre), "
					+ "descripcion=VALUES(descripcion), disponibilidad=VALUES(disponibilidad)";
			agente.insert(sql);
		} catch (Throwable t) {
			// ignorar si no hay base de datos
		}
	}

	private static String claveProducto(Producto p) {
		if (p.getId() != null && !p.getId().trim().isEmpty()) {
			return p.getId();
		}
		return null;
	}

	private static String str(Vector<?> fila, int i) {
		if (fila == null || i >= fila.size() || fila.get(i) == null) {
			return null;
		}
		return fila.get(i).toString();
	}

	private static boolean bool(Vector<?> fila, int i) {
		if (fila == null || i >= fila.size() || fila.get(i) == null) {
			return false;
		}
		Object v = fila.get(i);
		if (v instanceof Boolean) {
			return ((Boolean) v).booleanValue();
		}
		if (v instanceof Number) {
			return ((Number) v).intValue() != 0;
		}
		String s = v.toString().trim();
		return s.equals("1") || s.equalsIgnoreCase("true");
	}

	private static String quote(String s) {
		if (s == null) {
			return "NULL";
		}
		return "'" + s.replace("'", "''") + "'";
	}
}
