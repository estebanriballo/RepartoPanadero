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

	/**
	 * Muestra los pedidos listos para enviar.
	 */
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

	/**
	 * Selecciona un pedido por su referencia.
	 *
	 * @param referencia referencia del pedido
	 */
	public void seleccionarPedido(String referencia) {
		this.referencia = referencia;
	}

	/**
	 * Envía un pedido listo, marcándolo como {@link EstadoPedido#enviado},
	 * y muestra el resultado.
	 *
	 * @param referencia referencia del pedido
	 */
	public void enviarPedido(String referencia) {
		this.referencia = referencia;
		boolean ok = gestorPedidos.enviarPedido(referencia, usuario);
		if (ok) {
			mostrarResultado("Pedido " + referencia + " enviado.");
		} else {
			mostrarResultado("No se ha podido enviar el pedido " + referencia + ".");
		}
	}

	/**
	 * Muestra un mensaje de resultado al usuario.
	 *
	 * @param mensaje mensaje a mostrar
	 */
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
