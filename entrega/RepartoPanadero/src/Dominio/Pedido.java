package Dominio;

import java.util.*;

import Persistencia.AgenteBD;

public class Pedido {

	private String referencia;
	private Date fechaSol;
	private Date fechaEntrega;
	private String lugarEntrega;
	private String alergenos;
	private String notas;
	private EstadoPedido estado;
	private final List<DetallesPedido> detalles = new ArrayList<DetallesPedido>();

	public Pedido() {
		this.estado = EstadoPedido.recibido;
		this.fechaSol = new Date();
	}

	public Pedido(String referencia, Date fechaSol, Date fechaEntrega, String lugarEntrega,
			String alergenos, String notas, EstadoPedido estado) {
		this.referencia = referencia;
		this.fechaSol = (fechaSol != null) ? (Date) fechaSol.clone() : new Date();
		this.fechaEntrega = (fechaEntrega != null) ? (Date) fechaEntrega.clone() : null;
		this.lugarEntrega = lugarEntrega;
		this.alergenos = alergenos;
		this.notas = notas;
		this.estado = (estado != null) ? estado : EstadoPedido.recibido;
	}

	public String generearReferencia() {
		String ref = "PED-"
				+ String.format(Locale.ROOT, "%1$tY%1$tm%1$td", new Date())
				+ "-"
				+ UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
		this.referencia = ref;
		return ref;
	}

	public boolean validarPedido(EstadoPedido nuevoEstado) {
		if (nuevoEstado == null) {
			return false;
		}
		EstadoPedido actual = (this.estado != null) ? this.estado : EstadoPedido.recibido;
		if (nuevoEstado == actual) {
			return false;
		}
		// Estados finales: no se puede salir de ellos.
		if (actual == EstadoPedido.entregado
				|| actual == EstadoPedido.cancelado
				|| actual == EstadoPedido.rechazado) {
			return false;
		}
		// Se puede cancelar desde cualquier estado no final.
		if (nuevoEstado == EstadoPedido.cancelado) {
			return true;
		}
		switch (actual) {
			case recibido:
				return nuevoEstado == EstadoPedido.confirmado
						|| nuevoEstado == EstadoPedido.rechazado;
			case confirmado:
				return nuevoEstado == EstadoPedido.enPreparacion
						|| nuevoEstado == EstadoPedido.rechazado;
			case enPreparacion:
				return nuevoEstado == EstadoPedido.listo;
			case listo:
				return nuevoEstado == EstadoPedido.enviado
						|| nuevoEstado == EstadoPedido.entregado;
			case enviado:
				return nuevoEstado == EstadoPedido.entregado;
			default:
				return false;
		}
	}

	public void cambiarEstado(EstadoPedido nuevoEstado) {
		if (validarPedido(nuevoEstado)) {
			this.estado = nuevoEstado;
			sincronizarEstadoBD();
		}
	}

	private void sincronizarEstadoBD() {
		if (referencia == null || referencia.trim().isEmpty() || estado == null) {
			return;
		}
		try {
			String sql = "UPDATE pedido SET estado = '" + estado.name()
					+ "' WHERE referencia = '" + referencia.replace("'", "''") + "'";
			AgenteBD.getAgenteBD().update(sql);
		} catch (Throwable t) {
			// sin base de datos: solo memoria
		}
	}

	// ------------------------------------------------------------------
	// Acceso a propiedades
	// ------------------------------------------------------------------

	public String getReferencia() {
		return referencia;
	}

	public void setReferencia(String referencia) {
		this.referencia = referencia;
	}

	public Date getFechaSol() {
		return (fechaSol != null) ? (Date) fechaSol.clone() : null;
	}

	public void setFechaSol(Date fechaSol) {
		this.fechaSol = (fechaSol != null) ? (Date) fechaSol.clone() : null;
	}

	public Date getFechaEntrega() {
		return (fechaEntrega != null) ? (Date) fechaEntrega.clone() : null;
	}

	public void setFechaEntrega(Date fechaEntrega) {
		this.fechaEntrega = (fechaEntrega != null) ? (Date) fechaEntrega.clone() : null;
	}

	public String getLugarEntrega() {
		return lugarEntrega;
	}

	public void setLugarEntrega(String lugarEntrega) {
		this.lugarEntrega = lugarEntrega;
	}

	public String getAlergenos() {
		return alergenos;
	}

	public void setAlergenos(String alergenos) {
		this.alergenos = alergenos;
	}

	public String getNotas() {
		return notas;
	}

	public void setNotas(String notas) {
		this.notas = notas;
	}

	public EstadoPedido getEstado() {
		return estado;
	}

	public void setEstado(EstadoPedido estado) {
		this.estado = estado;
	}

	public List<DetallesPedido> getDetalles() {
		return new ArrayList<DetallesPedido>(detalles);
	}

	public void addDetalle(DetallesPedido detalle) {
		if (detalle != null) {
			this.detalles.add(detalle);
		}
	}

	@Override
	public String toString() {
		return "Pedido{referencia=" + referencia
				+ ", fechaSol=" + fechaSol
				+ ", fechaEntrega=" + fechaEntrega
				+ ", lugarEntrega=" + lugarEntrega
				+ ", alergenos=" + alergenos
				+ ", notas=" + notas
				+ ", estado=" + estado
				+ "}";
	}
}
