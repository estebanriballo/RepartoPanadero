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

	public void seleccionarProductos() {
		System.out.println("Seleccione los productos del catálogo indicando su id y cantidad.");
	}

	public void agregarSeleccion(Producto producto, int cantidad, String observaciones) {
		if (producto == null) {
			return;
		}
		seleccion.add(new DetallesPedido(producto, Math.max(1, cantidad), observaciones));
	}

	public List<DetallesPedido> getSeleccion() {
		return new ArrayList<DetallesPedido>(seleccion);
	}

	public void limpiarSeleccion() {
		seleccion.clear();
	}

	public void introducirDatos(DatosEncargo datos) {
		this.datosEncargo = datos;
	}

	public void procesarPedido(DatosEncargo datos) {
		procesarPedidoConReferencia(datos);
	}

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
