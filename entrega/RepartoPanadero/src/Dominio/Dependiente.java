package Dominio;

public class Dependiente extends Panadero {

	private String turno;

	public Dependiente() {
	}

	public Dependiente(String turno) {
		this.turno = turno;
	}

	public void actualizarEstado(Pedido pedido, EstadoPedido estado) {
		if (pedido == null) {
			return;
		}
		pedido.cambiarEstado(estado);
	}

	public void cancelarPedido(Pedido pedido) {
		if (pedido == null) {
			return;
		}
		pedido.cambiarEstado(EstadoPedido.cancelado);
	}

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
