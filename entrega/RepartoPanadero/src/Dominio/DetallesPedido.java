package Dominio;

public class DetallesPedido {

	private int cantidad;
	private String observaciones;
	private Producto producto;

	public DetallesPedido() {
		this.cantidad = 1;
	}

	public DetallesPedido(int cantidad, String observaciones) {
		this.cantidad = cantidad;
		this.observaciones = observaciones;
	}

	public DetallesPedido(Producto producto, int cantidad, String observaciones) {
		this.producto = producto;
		this.cantidad = cantidad;
		this.observaciones = observaciones;
	}

	// ------------------------------------------------------------------
	// Acceso a propiedades
	// ------------------------------------------------------------------

	public int getCantidad() {
		return cantidad;
	}

	public void setCantidad(int cantidad) {
		this.cantidad = cantidad;
	}

	public String getObservaciones() {
		return observaciones;
	}

	public void setObservaciones(String observaciones) {
		this.observaciones = observaciones;
	}

	public Producto getProducto() {
		return producto;
	}

	public void setProducto(Producto producto) {
		this.producto = producto;
	}
}
