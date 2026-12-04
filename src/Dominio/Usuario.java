package Dominio;

public class Usuario {

	private String login;
	private String contraseña;
	private String rol;
	private boolean autenticado;

	public Usuario() {
	}

	/**
	 *
	 * @param login
	 * @param contraseña
	 * @param rol
	 */
	public Usuario(String login, String contraseña, String rol) {
		this.login = login;
		this.contraseña = contraseña;
		this.rol = rol;
	}

	/**
	 * Intenta autenticar al usuario con su {@code login} y {@code contraseña}
	 * a través de {@link GestorUsuario}. Si las credenciales son válidas marca
	 * el usuario como autenticado (y rellena el rol si el gestor lo aporta);
	 * en caso contrario lo deja como no autenticado. No lanza excepciones.
	 */
	public void autenticarse() {
		Usuario u = null;
		try {
			u = new GestorUsuario().autenticarse(this.login, this.contraseña);
		} catch (Throwable t) {
			u = null;
		}
		this.autenticado = (u != null);
		if (u != null) {
			if (u.getLogin() != null) {
				this.login = u.getLogin();
			}
			if (u.getRol() != null && !u.getRol().trim().isEmpty()) {
				this.rol = u.getRol();
			}
		}
	}

	// ------------------------------------------------------------------
	// Acceso a propiedades
	// ------------------------------------------------------------------

	public String getLogin() {
		return login;
	}

	public void setLogin(String login) {
		this.login = login;
	}

	public String getContraseña() {
		return contraseña;
	}

	public void setContraseña(String contraseña) {
		this.contraseña = contraseña;
	}

	/** Alias sin acento de {@link #getContraseña()}. */
	public String getContrasena() {
		return contraseña;
	}

	/** Alias sin acento de {@link #setContraseña(String)}. */
	public void setContrasena(String contraseña) {
		this.contraseña = contraseña;
	}

	public String getRol() {
		return rol;
	}

	public void setRol(String rol) {
		this.rol = rol;
	}

	public boolean isAutenticado() {
		return autenticado;
	}

	public void setAutenticado(boolean autenticado) {
		this.autenticado = autenticado;
	}
}
