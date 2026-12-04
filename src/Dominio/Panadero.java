package Dominio;

import java.util.*;

public class Panadero extends Usuario {

	private String id;

	public Panadero() {
	}

	public Panadero(String id) {
		this.id = id;
	}

	/**
	 * @return lista de pedidos conocidos (nunca null)
	 */
	public List<Pedido> pedidos() {
		return new GestorPedidos().obtenerTodos();
	}

	/**
	 * Devuelve el detalle de un pedido por su referencia.
	 *
	 * @param referencia referencia del pedido
	 * @return el pedido, o null si no existe
	 */
	public Pedido detDetallesPedido(String referencia) {
		return new GestorPedidos().consultarEstado(referencia);
	}

	// ------------------------------------------------------------------
	// Acceso a propiedades
	// ------------------------------------------------------------------

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}
}
