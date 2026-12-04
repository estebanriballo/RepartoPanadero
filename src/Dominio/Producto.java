package Dominio;

public class Producto {

	private String id;
	private String nombre;
	private String descripcion;
	private boolean disponibilidad;

	public Producto() {
	}

	/**
	 *
	 * @param id
	 * @param nombre
	 * @param descripcion
	 * @param disponibilidad
	 */
	public Producto(String id, String nombre, String descripcion, boolean disponibilidad) {
		this.id = id;
		this.nombre = nombre;
		this.descripcion = descripcion;
		this.disponibilidad = disponibilidad;
	}

	/**
	 * Devuelve el nombre del producto. Si no tiene nombre, devuelve su id;
	 * si tampoco tiene id, devuelve una cadena vacía.
	 *
	 * @return identificación legible del producto
	 */
	public String getProducto() {
		if (nombre != null && !nombre.trim().isEmpty()) {
			return nombre;
		}
		if (id != null && !id.trim().isEmpty()) {
			return id;
		}
		return "";
	}

	// ------------------------------------------------------------------
	// Acceso a propiedades
	// ------------------------------------------------------------------

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public boolean isDisponibilidad() {
		return disponibilidad;
	}

	public void setDisponibilidad(boolean disponibilidad) {
		this.disponibilidad = disponibilidad;
	}

	@Override
	public String toString() {
		return "Producto{id=" + id + ", nombre=" + nombre + ", disponibilidad=" + disponibilidad + "}";
	}
}
