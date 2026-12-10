package Presentación;

import java.util.*;

import Dominio.*;

public class IUEnviarPedido {

	private String referencia;
	private Usuario usuario;
	private final GestorPedidos gestorPedidos;

	public IUEnviarPedido() {
		this.gestorPedidos = new GestorPedidos();
	}

	public void mostrarPedidoListo() {
		List<Pedido> listos = gestorPedidos.obtenerPedidosListos();
		System.out.println("Pedidos listos para enviar:");
		if (listos.isEmpty()) {
			System.out.println("  (ninguno)");
			return;
		}
		for (Pedido p : listos) {
			if (p != null) {
				System.out.println("  - " + p.getReferencia()
						+ " -> " + p.getLugarEntrega());
			}
		}
	}

	public void seleccionarPedido(String referencia) {
		this.referencia = referencia;
	}

	public void enviarPedido(String referencia) {
		this.referencia = referencia;
		boolean ok = gestorPedidos.enviarPedido(referencia, usuario);
		if (ok) {
			mostrarResultado("Pedido " + referencia + " enviado.");
		} else {
			mostrarResultado("No se ha podido enviar el pedido " + referencia + ".");
		}
	}

	public void mostrarResultado(String mensaje) {
		System.out.println(mensaje != null ? mensaje : "");
	}

	// ------------------------------------------------------------------
	// Acceso a propiedades
	// ------------------------------------------------------------------

	public String getReferencia() {
		return referencia;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}
}
