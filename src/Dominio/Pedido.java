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

	/**
	 * Crea un pedido vacío. El estado inicial es {@link EstadoPedido#recibido}
	 * y la fecha de solicitud es el momento actual.
	 */
	public Pedido() {
		this.estado = EstadoPedido.recibido;
		this.fechaSol = new Date();
	}

	/**
	 *
	 * @param referencia
	 * @param fechaSol
	 * @param fechaEntrega
	 * @param lugarEntrega
	 * @param alergenos
	 * @param notas
	 * @param estado
	 */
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

	/**
	 * Genera una referencia única para el pedido, la asigna al campo
	 * {@code referencia} y la devuelve.
	 *
	 * @return la referencia generada (nunca null ni vacía)
	 */
	public String generearReferencia() {
		String ref = "PED-"
				+ String.format(Locale.ROOT, "%1$tY%1$tm%1$td", new Date())
				+ "-"
				+ UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
		this.referencia = ref;
		return ref;
	}

	/**
	 * Comprueba si el pedido puede pasar del estado actual al estado
	 * {@code nuevoEstado}.
	 *
	 * <p>Ciclo de vida admitido:</p>
	 * <ul>
	 *   <li>recibido &rarr; confirmado | rechazado | cancelado</li>
	 *   <li>confirmado &rarr; enPreparacion | rechazado | cancelado</li>
	 *   <li>enPreparacion &rarr; listo | cancelado</li>
	 *   <li>listo &rarr; enviado | entregado | cancelado</li>
	 *   <li>enviado &rarr; entregado | cancelado</li>
	 *   <li>entregado, cancelado, rechazado: estados finales, sin salida</li>
	 * </ul>
	 * Una transición al mismo estado no se considera válida y un
	 * {@code nuevoEstado} null nunca es válido.
	 *
	 * @param nuevoEstado estado al que se quiere pasar
	 * @return true si la transición es válida
	 */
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

	/**
	 * Cambia el estado del pedido a {@code nuevoEstado} si la transición es
	 * válida (ver {@link #validarPedido(EstadoPedido)}). Si no es válida, el
	 * estado no cambia.
	 *
	 * @param nuevoEstado estado al que se quiere pasar
	 */
	public void cambiarEstado(EstadoPedido nuevoEstado) {
		if (validarPedido(nuevoEstado)) {
			this.estado = nuevoEstado;
			sincronizarEstadoBD();
		}
	}

	/**
	 * Best-effort: refleja el estado en la tabla {@code pedido} si la base de
	 * datos está disponible. Nunca lanza.
	 */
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

	/**
	 * @return líneas de detalle del pedido (nunca null)
	 */
	public List<DetallesPedido> getDetalles() {
		return new ArrayList<DetallesPedido>(detalles);
	}

	/**
	 * Añade una línea de detalle al pedido.
	 *
	 * @param detalle detalle a añadir (null se ignora)
	 */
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
