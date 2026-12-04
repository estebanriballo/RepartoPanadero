package Presentación;

import java.util.*;

import Dominio.*;

public class IURealizarPedido {

	private DatosEncargo datosEncargo;
	private final Catalogo catalogo;
	private final GestorPedidos gestorPedidos;
	private final List<DetallesPedido> seleccion;

	public IURealizarPedido() {
		this.catalogo = new Catalogo();
		this.gestorPedidos = new GestorPedidos();
		this.seleccion = new ArrayList<DetallesPedido>();
	}

	/**
	 * Muestra el catálogo de productos disponibles.
	 */
	public void mostrarCatalogo() {
		List<Producto> productos = catalogo.obtenerProductos();
		System.out.println("Catálogo de productos:");
		if (productos.isEmpty()) {
			System.out.println("  (sin productos)");
			return;
		}
		for (Producto p : productos) {
			if (p != null) {
				System.out.println("  - [" + safe(p.getId()) + "] " + p.getProducto()
						+ (p.isDisponibilidad() ? "" : " (no disponible)")
						+ (p.getDescripcion() != null && !p.getDescripcion().trim().isEmpty()
								? " — " + p.getDescripcion() : ""));
			}
		}
	}

	/**
	 * Permite seleccionar productos del catálogo para el pedido.
	 */
	public void seleccionarProductos() {
		System.out.println("Seleccione los productos del catálogo indicando su id y cantidad.");
	}

	/**
	 * Añade un producto a la selección del pedido actual.
	 *
	 * @param producto producto (null se ignora)
	 * @param cantidad cantidad (mínimo 1)
	 * @param observaciones observaciones de la línea
	 */
	public void agregarSeleccion(Producto producto, int cantidad, String observaciones) {
		if (producto == null) {
			return;
		}
		seleccion.add(new DetallesPedido(producto, Math.max(1, cantidad), observaciones));
	}

	/**
	 * @return copia de la selección actual de productos
	 */
	public List<DetallesPedido> getSeleccion() {
		return new ArrayList<DetallesPedido>(seleccion);
	}

	/** Vacía la selección actual de productos. */
	public void limpiarSeleccion() {
		seleccion.clear();
	}

	/**
	 * Recoge los datos del encargo introducidos por el cliente.
	 *
	 * @param datos datos del encargo
	 */
	public void introducirDatos(DatosEncargo datos) {
		this.datosEncargo = datos;
	}

	/**
	 * Procesa un pedido: valida los datos, crea el pedido y muestra el
	 * resultado al usuario.
	 *
	 * @param datos datos del encargo
	 */
	public void procesarPedido(DatosEncargo datos) {
		procesarPedidoConReferencia(datos);
	}

	/**
	 * Como {@link #procesarPedido(DatosEncargo)} pero devuelve la referencia
	 * del pedido creado (null si no se pudo crear).
	 *
	 * @param datos datos del encargo
	 * @return referencia del pedido creado o null
	 */
	public String procesarPedidoConReferencia(DatosEncargo datos) {
		this.datosEncargo = datos;
		if (datos == null || !datos.validarEncargo()) {
			mostraResultador("Datos del encargo no válidos.");
			return null;
		}
		String referencia = gestorPedidos.crearPedido(datos, getSeleccion());
		if (referencia == null) {
			mostraResultador("No se ha podido crear el pedido.");
		} else {
			mostraResultador("Pedido creado. Referencia: " + referencia);
		}
		return referencia;
	}

	/**
	 * Muestra un mensaje de resultado al usuario.
	 *
	 * @param mensaje mensaje a mostrar
	 */
	public void mostraResultador(String mensaje) {
		System.out.println(mensaje != null ? mensaje : "");
	}

	// ------------------------------------------------------------------
	// Acceso a propiedades
	// ------------------------------------------------------------------

	public DatosEncargo getDatosEncargo() {
		return datosEncargo;
	}

	public Catalogo getCatalogo() {
		return catalogo;
	}

	public GestorPedidos getGestorPedidos() {
		return gestorPedidos;
	}

	private static String safe(String s) {
		return (s != null) ? s : "";
	}
}
