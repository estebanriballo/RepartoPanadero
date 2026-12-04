package Dominio;

public class Dependiente extends Panadero {

	private String turno;

	public Dependiente() {
	}

	public Dependiente(String turno) {
		this.turno = turno;
	}

	/**
	 * Actualiza el estado de un pedido si la transición es válida
	 * (ver {@link Pedido#validarPedido(EstadoPedido)}).
	 *
	 * @param pedido pedido a actualizar (null se ignora)
	 * @param estado nuevo estado
	 */
	public void actualizarEstado(Pedido pedido, EstadoPedido estado) {
		if (pedido == null) {
			return;
		}
		pedido.cambiarEstado(estado);
	}

	/**
	 * Cancela un pedido si la transición a {@link EstadoPedido#cancelado} es válida.
	 *
	 * @param pedido pedido a cancelar (null se ignora)
	 */
	public void cancelarPedido(Pedido pedido) {
		if (pedido == null) {
			return;
		}
		pedido.cambiarEstado(EstadoPedido.cancelado);
	}

	/**
	 * Rechaza un pedido si la transición a {@link EstadoPedido#rechazado} es válida.
	 *
	 * @param pedido pedido a rechazar (null se ignora)
	 */
	public void rechazarPedido(Pedido pedido) {
		if (pedido == null) {
			return;
		}
		pedido.cambiarEstado(EstadoPedido.rechazado);
	}

	// ------------------------------------------------------------------
	// Acceso a propiedades
	// ------------------------------------------------------------------

	public String getTurno() {
		return turno;
	}

	public void setTurno(String turno) {
		this.turno = turno;
	}
}
