package Dominio;

public class Cliente {

	private String nombre;
	private String teléfono;
	private String email;
	private String lugarEntrega;

	public Cliente() {
	}

	/**
	 *
	 * @param nombre
	 * @param teléfono
	 * @param email
	 * @param lugarEntrega
	 */
	public Cliente(String nombre, String teléfono, String email, String lugarEntrega) {
		this.nombre = nombre;
		this.teléfono = teléfono;
		this.email = email;
		this.lugarEntrega = lugarEntrega;
	}

	/**
	 * Consulta el estado de un pedido por su referencia.
	 *
	 * @param referencia referencia del pedido
	 * @return el estado del pedido, o null si la referencia no existe o es null
	 */
	public EstadoPedido consultarEstado(String referencia) {
		if (referencia == null || referencia.trim().isEmpty()) {
			return null;
		}
		Pedido pedido = new GestorPedidos().consultarEstado(referencia);
		return (pedido != null) ? pedido.getEstado() : null;
	}

	// ------------------------------------------------------------------
	// Acceso a propiedades
	// ------------------------------------------------------------------

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getTeléfono() {
		return teléfono;
	}

	public void setTeléfono(String teléfono) {
		this.teléfono = teléfono;
	}

	/** Alias sin acento de {@link #getTeléfono()}. */
	public String getTelefono() {
		return teléfono;
	}

	/** Alias sin acento de {@link #setTeléfono(String)}. */
	public void setTelefono(String teléfono) {
		this.teléfono = teléfono;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getLugarEntrega() {
		return lugarEntrega;
	}

	public void setLugarEntrega(String lugarEntrega) {
		this.lugarEntrega = lugarEntrega;
	}
}
