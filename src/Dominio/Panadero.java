package Dominio;

import java.util.*;

public class Panadero extends Usuario {

	private String id;

	public Panadero() {
	}

	public Panadero(String id) {
		this.id = id;
	}

	public List<Pedido> pedidos() {
		return new GestorPedidos().obtenerTodos();
	}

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
