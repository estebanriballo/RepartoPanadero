package Dominio;

import java.util.*;

public class Obrador extends Panadero {

	private String zonaTrabajo;

	public Obrador() {
	}

	public Obrador(String zonaTrabajo) {
		this.zonaTrabajo = zonaTrabajo;
	}

	public List<Pedido> obtenerPedidosPreparar() {
		GestorPedidos gestor = new GestorPedidos();
		List<Pedido> resultado = new ArrayList<Pedido>();
		resultado.addAll(gestor.obtenerPedidosPorEstado(EstadoPedido.recibido));
		resultado.addAll(gestor.obtenerPedidosPorEstado(EstadoPedido.confirmado));
		return resultado;
	}

	public void preparacion(Pedido pedido) {
		if (pedido == null) {
			return;
		}
		if (pedido.getEstado() == EstadoPedido.recibido) {
			pedido.cambiarEstado(EstadoPedido.confirmado);
		}
		pedido.cambiarEstado(EstadoPedido.enPreparacion);
	}

	// ------------------------------------------------------------------
	// Acceso a propiedades
	// ------------------------------------------------------------------

	public String getZonaTrabajo() {
		return zonaTrabajo;
	}

	public void setZonaTrabajo(String zonaTrabajo) {
		this.zonaTrabajo = zonaTrabajo;
	}
}
