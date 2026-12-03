package repartopanadero;

import java.util.*;

public class Pedido {

	private String referencia;
	private Date fechaSol;
	private Date fechaEntrega;
	private String lugarEntrega;
	private String alergenos;
	private String notas;
	private EstadoPedido estado;

	public String generearReferencia() {
		// TODO - implement Pedido.generearReferencia
		throw new UnsupportedOperationException();
	}

	/**
	 * 
	 * @param nuevoEstado
	 */
	public boolean validarPedido(EstadoPedido nuevoEstado) {
		// TODO - implement Pedido.validarPedido
		throw new UnsupportedOperationException();
	}

	/**
	 * 
	 * @param nuevoEstado
	 */
	public void cambiarEstado(EstadoPedido nuevoEstado) {
		// TODO - implement Pedido.cambiarEstado
		throw new UnsupportedOperationException();
	}

}