package Dominio;

import java.text.SimpleDateFormat;
import java.util.*;

import Persistencia.AgenteBD;

/**
 * Gestor de pedidos. Mantiene el registro de pedidos y controla su ciclo de
 * vida.
 *
 * <p>El registro se guarda en memoria (compartido entre instancias) y, si la
 * base de datos está disponible, se sincroniza con la tabla {@code pedido}
 * (y las líneas con {@code detalle_pedido}) a través de {@link AgenteBD}. Si
 * la base de datos no está disponible, funciona solo con la memoria.</p>
 */
public class GestorPedidos {

	/** Registro en memoria de pedidos, indexado por referencia. */
	private static final Map<String, Pedido> PEDIDOS =
			Collections.synchronizedMap(new LinkedHashMap<String, Pedido>());

	private static final SimpleDateFormat FECHA_BD = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	/**
	 * Crea un pedido a partir de los datos del encargo.
	 *
	 * @param datos datos del encargo; deben pasar {@link DatosEncargo#validarEncargo()}
	 * @return la referencia única del pedido creado, o null si los datos no son válidos
	 */
	public String crearPedido(DatosEncargo datos) {
		return crearPedido(datos, null);
	}

	/**
	 * Crea un pedido con líneas de detalle.
	 *
	 * @param datos datos del encargo; deben pasar {@link DatosEncargo#validarEncargo()}
	 * @param detalles líneas de detalle (producto + cantidad + observaciones); puede ser null
	 * @return la referencia única del pedido creado, o null si los datos no son válidos
	 */
	public String crearPedido(DatosEncargo datos, List<DetallesPedido> detalles) {
		if (datos == null || !datos.validarEncargo()) {
			return null;
		}
		Pedido pedido = new Pedido();
		pedido.setFechaSol(new Date());
		pedido.setFechaEntrega(datos.getFechaEntrega());
		pedido.setLugarEntrega(datos.getLugarEntrega());
		pedido.setAlergenos(datos.getAlergenos());
		pedido.setNotas(datos.getNotas());
		pedido.setEstado(EstadoPedido.recibido);
		if (detalles != null) {
			for (DetallesPedido d : detalles) {
				pedido.addDetalle(d);
			}
		}
		String referencia = pedido.generearReferencia();
		PEDIDOS.put(referencia, pedido);
		insertarPedidoBD(pedido, datos);
		return referencia;
	}

	/**
	 * Busca un pedido por su referencia.
	 *
	 * @param referencia referencia del pedido
	 * @return el pedido, o null si no existe
	 */
	public Pedido consultarEstado(String referencia) {
		if (referencia == null || referencia.trim().isEmpty()) {
			return null;
		}
		Pedido p = PEDIDOS.get(referencia);
		if (p != null) {
			return p;
		}
		// read-through a la base de datos (p. ej. tras reiniciar la app)
		Pedido bd = cargarPedidoBD(referencia);
		if (bd != null) {
			PEDIDOS.put(bd.getReferencia(), bd);
		}
		return bd;
	}

	/**
	 * Cambia el estado de un pedido si la transición es válida.
	 *
	 * @param referencia referencia del pedido
	 * @param nuevoEstado estado destino
	 * @param usuario usuario que realiza el cambio (puede ser null)
	 * @return true si el estado cambió
	 */
	public boolean cambiarEstado(String referencia, EstadoPedido nuevoEstado, Usuario usuario) {
		Pedido pedido = consultarEstado(referencia);
		if (pedido == null) {
			return false;
		}
		if (!pedido.validarPedido(nuevoEstado)) {
			return false;
		}
		pedido.cambiarEstado(nuevoEstado);
		return true;
	}

	/**
	 * @return lista de pedidos en estado {@link EstadoPedido#listo}
	 */
	public List<Pedido> obtenerPedidosListos() {
		return obtenerPedidosPorEstado(EstadoPedido.listo);
	}

	/**
	 * Marca un pedido listo como enviado.
	 *
	 * @param referencia referencia del pedido
	 * @param usuario usuario que realiza el envío (puede ser null)
	 * @return true si el pedido pasó a {@link EstadoPedido#enviado}
	 */
	public boolean enviarPedido(String referencia, Usuario usuario) {
		return cambiarEstado(referencia, EstadoPedido.enviado, usuario);
	}

	// ------------------------------------------------------------------
	// Utilidades adicionales
	// ------------------------------------------------------------------

	/**
	 * @return copia de la lista de todos los pedidos conocidos (memoria + BD)
	 */
	public List<Pedido> obtenerTodos() {
		Map<String, Pedido> merged = new LinkedHashMap<String, Pedido>();
		for (Pedido p : cargarListaBD(null)) {
			if (p != null && p.getReferencia() != null) {
				merged.put(p.getReferencia(), p);
			}
		}
		synchronized (PEDIDOS) {
			merged.putAll(PEDIDOS);
		}
		return new ArrayList<Pedido>(merged.values());
	}

	/**
	 * @param estado estado a filtrar
	 * @return lista de pedidos en el estado indicado (memoria + BD)
	 */
	public List<Pedido> obtenerPedidosPorEstado(EstadoPedido estado) {
		List<Pedido> resultado = new ArrayList<Pedido>();
		if (estado == null) {
			return resultado;
		}
		Map<String, Pedido> merged = new LinkedHashMap<String, Pedido>();
		for (Pedido p : cargarListaBD(estado)) {
			if (p != null && p.getReferencia() != null) {
				merged.put(p.getReferencia(), p);
			}
		}
		synchronized (PEDIDOS) {
			for (Pedido p : PEDIDOS.values()) {
				if (p != null && p.getReferencia() != null) {
					merged.put(p.getReferencia(), p); // memoria prevalece
				}
			}
		}
		for (Pedido p : merged.values()) {
			if (p.getEstado() == estado) {
				resultado.add(p);
			}
		}
		return resultado;
	}

	/**
	 * Registra un pedido ya creado.
	 *
	 * @param pedido pedido a registrar (debe tener referencia no vacía)
	 * @return true si se registró
	 */
	public boolean registrarPedido(Pedido pedido) {
		if (pedido == null || pedido.getReferencia() == null || pedido.getReferencia().trim().isEmpty()) {
			return false;
		}
		PEDIDOS.put(pedido.getReferencia(), pedido);
		return true;
	}

	/**
	 * Elimina todos los pedidos registrados (memoria y base de datos).
	 */
	public void limpiar() {
		PEDIDOS.clear();
		try {
			AgenteBD agente = AgenteBD.getAgenteBD();
			agente.delete("DELETE FROM detalle_pedido");
			agente.delete("DELETE FROM pedido");
		} catch (Throwable t) {
			// ignorar si no hay base de datos
		}
	}

	// ------------------------------------------------------------------
	// Persistencia (best-effort; siempre con respaldo en memoria)
	// ------------------------------------------------------------------

	private void insertarPedidoBD(Pedido p, DatosEncargo datos) {
		try {
			AgenteBD agente = AgenteBD.getAgenteBD();
			String sql = "INSERT INTO pedido "
					+ "(referencia, fechaSol, fechaEntrega, lugarEntrega, alergenos, notas, estado, cliente, telefono, email) "
					+ "VALUES ("
					+ quote(p.getReferencia()) + ", "
					+ quote(fecha(p.getFechaSol())) + ", "
					+ quote(fecha(p.getFechaEntrega())) + ", "
					+ quote(p.getLugarEntrega()) + ", "
					+ quote(p.getAlergenos()) + ", "
					+ quote(p.getNotas()) + ", "
					+ quote(estadoStr(p.getEstado())) + ", "
					+ quote(datos != null ? datos.getNombre() : null) + ", "
					+ quote(datos != null ? datos.getTelefono() : null) + ", "
					+ quote(datos != null ? datos.getEmail() : null)
					+ ")";
			agente.insert(sql);
			for (DetallesPedido d : p.getDetalles()) {
				insertarDetalleBD(agente, p.getReferencia(), d);
			}
		} catch (Throwable t) {
			// ignorar si no hay base de datos
		}
	}

	private void insertarDetalleBD(AgenteBD agente, String referencia, DetallesPedido d) {
		try {
			String productoId = null;
			if (d.getProducto() != null && d.getProducto().getId() != null) {
				productoId = d.getProducto().getId();
			}
			String sql = "INSERT INTO detalle_pedido (referencia, producto, cantidad, observaciones) VALUES ("
					+ quote(referencia) + ", "
					+ quote(productoId) + ", "
					+ d.getCantidad() + ", "
					+ quote(d.getObservaciones()) + ")";
			agente.insert(sql);
		} catch (Throwable t) {
			// ignorar línea individual
		}
	}

	private Pedido cargarPedidoBD(String referencia) {
		try {
			AgenteBD agente = AgenteBD.getAgenteBD();
			Vector<Object> filas = agente.nsert(
					"SELECT referencia, fechaSol, fechaEntrega, lugarEntrega, alergenos, notas, estado "
							+ "FROM pedido WHERE referencia = " + quote(referencia));
			if (filas != null && !filas.isEmpty()) {
				Pedido p = pedidoDeFila((Vector<?>) filas.get(0));
				cargarDetallesBD(agente, p);
				return p;
			}
		} catch (Throwable t) {
			// ignorar si no hay base de datos
		}
		return null;
	}

	private List<Pedido> cargarListaBD(EstadoPedido estado) {
		List<Pedido> resultado = new ArrayList<Pedido>();
		try {
			AgenteBD agente = AgenteBD.getAgenteBD();
			String sql = "SELECT referencia, fechaSol, fechaEntrega, lugarEntrega, alergenos, notas, estado FROM pedido";
			if (estado != null) {
				sql += " WHERE estado = " + quote(estadoStr(estado));
			}
			Vector<Object> filas = agente.nsert(sql);
			if (filas != null) {
				for (Object f : filas) {
					resultado.add(pedidoDeFila((Vector<?>) f));
				}
			}
		} catch (Throwable t) {
			// ignorar si no hay base de datos
		}
		return resultado;
	}

	private void cargarDetallesBD(AgenteBD agente, Pedido pedido) {
		try {
			Vector<Object> filas = agente.nsert(
					"SELECT producto, cantidad, observaciones FROM detalle_pedido WHERE referencia = "
							+ quote(pedido.getReferencia()));
			if (filas == null) {
				return;
			}
			for (Object f : filas) {
				Vector<?> fila = (Vector<?>) f;
				Producto prod = null;
				String prodId = str(fila, 0);
				if (prodId != null) {
					prod = new Producto(prodId, null, null, true);
				}
				int cantidad = 1;
				Object c = val(fila, 1);
				if (c instanceof Number) {
					cantidad = ((Number) c).intValue();
				} else if (c != null) {
					try { cantidad = Integer.parseInt(c.toString()); } catch (NumberFormatException e) { /* 1 */ }
				}
				pedido.addDetalle(new DetallesPedido(prod, cantidad, str(fila, 2)));
			}
		} catch (Throwable t) {
			// ignorar
		}
	}

	private static Pedido pedidoDeFila(Vector<?> fila) {
		Pedido p = new Pedido();
		p.setReferencia(str(fila, 0));
		p.setFechaSol(fechaDeBD(val(fila, 1)));
		p.setFechaEntrega(fechaDeBD(val(fila, 2)));
		p.setLugarEntrega(str(fila, 3));
		p.setAlergenos(str(fila, 4));
		p.setNotas(str(fila, 5));
		String estado = str(fila, 6);
		p.setEstado(estadoDesdeStr(estado));
		return p;
	}

	// ------------------------------------------------------------------
	// Helpers
	// ------------------------------------------------------------------

	private static String estadoStr(EstadoPedido e) {
		return (e != null) ? e.name() : EstadoPedido.recibido.name();
	}

	private static EstadoPedido estadoDesdeStr(String s) {
		if (s != null) {
			try { return EstadoPedido.valueOf(s.trim()); } catch (IllegalArgumentException e) { /* */ }
		}
		return EstadoPedido.recibido;
	}

	private static String fecha(Date d) {
		if (d == null) {
			return null;
		}
		synchronized (FECHA_BD) {
			return FECHA_BD.format(d);
		}
	}

	private static Date fechaDeBD(Object o) {
		if (o == null) {
			return null;
		}
		if (o instanceof java.sql.Timestamp) {
			return new Date(((java.sql.Timestamp) o).getTime());
		}
		if (o instanceof java.sql.Date) {
			return new Date(((java.sql.Date) o).getTime());
		}
		if (o instanceof Date) {
			return (Date) o;
		}
		String s = o.toString();
		String[] formatos = { "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd'T'HH:mm:ss", "yyyy-MM-dd" };
		for (String fmt : formatos) {
			try {
				return new SimpleDateFormat(fmt).parse(s);
			} catch (java.text.ParseException e) { /* probar siguiente */ }
		}
		return null;
	}

	private static Object val(Vector<?> fila, int i) {
		if (fila == null || i >= fila.size()) {
			return null;
		}
		return fila.get(i);
	}

	private static String str(Vector<?> fila, int i) {
		Object o = val(fila, i);
		return (o != null) ? o.toString() : null;
	}

	private static String quote(String s) {
		if (s == null) {
			return "NULL";
		}
		return "'" + s.replace("'", "''") + "'";
	}
}
