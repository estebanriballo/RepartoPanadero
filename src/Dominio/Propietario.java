package Dominio;

import java.util.*;

public class Propietario extends Panadero {

	private Date fechaCreacion;

	public Propietario() {
		this.fechaCreacion = new Date();
	}

	public Propietario(Date fechaCreacion) {
		this.fechaCreacion = (fechaCreacion != null) ? (Date) fechaCreacion.clone() : new Date();
	}

	public List<Pedido> consultarActividad() {
		return new GestorPedidos().obtenerTodos();
	}

	// ------------------------------------------------------------------
	// Acceso a propiedades
	// ------------------------------------------------------------------

	public Date getFechaCreacion() {
		return (fechaCreacion != null) ? (Date) fechaCreacion.clone() : null;
	}

	public void setFechaCreacion(Date fechaCreacion) {
		this.fechaCreacion = (fechaCreacion != null) ? (Date) fechaCreacion.clone() : null;
	}
}
