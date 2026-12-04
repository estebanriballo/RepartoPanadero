package Dominio;

import java.util.*;

public class GestorPedidos {

	/**
	 * 
	 * @param datos
	 */
	public String crearPedido(DatosEncargo datos) {
		// TODO - implement GestorPedidos.crearPedido
		throw new UnsupportedOperationException();
	}

	/**
	 * 
	 * @param referencia
	 */
	public Pedido consultarEstado(String referencia) {
		// TODO - implement GestorPedidos.consultarEstado
		throw new UnsupportedOperationException();
	}

	/**
	 * 
	 * @param referencia
	 * @param nuevoEstado
	 * @param usuario
	 */
	public boolean cambiarEstado(String referencia, EstadoPedido nuevoEstado, Usuario usuario) {
		// TODO - implement GestorPedidos.cambiarEstado
		throw new UnsupportedOperationException();
	}

	public List<Pedido> obtenerPedidosListos() {
		// TODO - implement GestorPedidos.obtenerPedidosListos
		throw new UnsupportedOperationException();
	}

	/**
	 * 
	 * @param referencia
	 * @param usuario
	 */
	public boolean enviarPedido(String referencia, Usuario usuario) {
		// TODO - implement GestorPedidos.enviarPedido
		throw new UnsupportedOperationException();
	}

}