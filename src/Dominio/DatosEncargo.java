package Dominio;

import java.util.*;

public class DatosEncargo {

	private String nombre;
	private String telefono;
	private String email;
	private String lugarEntrega;
	private Date fechaEntrega;
	private String alergenos;
	private String notas;

	public DatosEncargo() {
	}

	/**
	 *
	 * @param nombre
	 * @param telefono
	 * @param email
	 * @param lugarEntrega
	 * @param fechaEntrega
	 * @param alergenos
	 * @param notas
	 */
	public DatosEncargo(String nombre, String telefono, String email, String lugarEntrega,
			Date fechaEntrega, String alergenos, String notas) {
		this.nombre = nombre;
		this.telefono = telefono;
		this.email = email;
		this.lugarEntrega = lugarEntrega;
		this.fechaEntrega = (fechaEntrega != null) ? (Date) fechaEntrega.clone() : null;
		this.alergenos = alergenos;
		this.notas = notas;
	}

	/**
	 * Valida los datos del encargo. Un encargo es válido si:
	 * <ul>
	 *   <li>tiene nombre no vacío,</li>
	 *   <li>tiene al menos un medio de contacto (teléfono o email no vacío),</li>
	 *   <li>tiene lugar de entrega no vacío,</li>
	 *   <li>tiene fecha de entrega informada,</li>
	 *   <li>si el email está informado, tiene formato válido.</li>
	 * </ul>
	 * Los campos {@code alergenos} y {@code notas} son opcionales.
	 *
	 * @return true si los datos del encargo son válidos
	 */
	public boolean validarEncargo() {
		if (nombre == null || nombre.trim().isEmpty()) {
			return false;
		}
		boolean hayTelefono = telefono != null && !telefono.trim().isEmpty();
		boolean hayEmail = email != null && !email.trim().isEmpty();
		if (!hayTelefono && !hayEmail) {
			return false;
		}
		if (lugarEntrega == null || lugarEntrega.trim().isEmpty()) {
			return false;
		}
		if (fechaEntrega == null) {
			return false;
		}
		if (hayEmail && !emailValido(email.trim())) {
			return false;
		}
		return true;
	}

	private static boolean emailValido(String email) {
		int arroba = email.indexOf('@');
		if (arroba <= 0 || arroba != email.lastIndexOf('@') || arroba == email.length() - 1) {
			return false;
		}
		String dominio = email.substring(arroba + 1);
		if (dominio.indexOf('.') < 0 || dominio.startsWith(".") || dominio.endsWith(".")) {
			return false;
		}
		for (int i = 0; i < email.length(); i++) {
			if (Character.isWhitespace(email.charAt(i))) {
				return false;
			}
		}
		return true;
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

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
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

	public Date getFechaEntrega() {
		return (fechaEntrega != null) ? (Date) fechaEntrega.clone() : null;
	}

	public void setFechaEntrega(Date fechaEntrega) {
		this.fechaEntrega = (fechaEntrega != null) ? (Date) fechaEntrega.clone() : null;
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
}
