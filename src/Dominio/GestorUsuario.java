package Dominio;

import java.util.*;

import Persistencia.AgenteBD;

public class GestorUsuario {

	// Roles reconocidos.
	public static final String ROL_USUARIO = "usuario";
	public static final String ROL_PANADERO = "panadero";
	public static final String ROL_OBRADOR = "obrador";
	public static final String ROL_DEPENDIENTE = "dependiente";
	public static final String ROL_PROPIETARIO = "propietario";
	public static final String ROL_CLIENTE = "cliente";

	public static final List<String> ROLES_REGISTRO = Collections.unmodifiableList(Arrays.asList(
			ROL_PANADERO, ROL_OBRADOR, ROL_DEPENDIENTE, ROL_PROPIETARIO, ROL_CLIENTE));

	private static final Map<String, Usuario> USUARIOS =
			Collections.synchronizedMap(new HashMap<String, Usuario>());

	public Usuario autenticarse(String login, String contraseña) {
		if (login == null || login.trim().isEmpty() || contraseña == null) {
			return null;
		}

		// 1) Registro en memoria.
		Usuario enMemoria = USUARIOS.get(login);
		if (enMemoria != null) {
			if (credencialesValidas(enMemoria.getContraseña(), contraseña)) {
				return construirUsuario(login, contraseña, rolDe(enMemoria));
			}
			return null;
		}

		// 2) Base de datos (tabla usuario: login, pass, rol).
		try {
			AgenteBD agente = AgenteBD.getAgenteBD();
			String filtro = "login = '" + escaparSQL(login) + "'";
			Vector<Object> filas = agente.nsert("SELECT login, pass, rol FROM usuario WHERE " + filtro);
			if (filas == null || filas.isEmpty()) {
				// respaldo por si la columna rol aún no existe
				filas = agente.nsert("SELECT login, pass FROM usuario WHERE " + filtro);
			}
			if (filas != null) {
				for (Object filaObj : filas) {
					Vector<?> fila = (Vector<?>) filaObj;
					String loginBD = (fila.size() > 0 && fila.get(0) != null) ? fila.get(0).toString() : null;
					String passBD = (fila.size() > 1 && fila.get(1) != null) ? fila.get(1).toString() : null;
					String rolBD = (fila.size() > 2 && fila.get(2) != null) ? fila.get(2).toString() : null;
					if (login.equals(loginBD) && credencialesValidas(passBD, contraseña)) {
						return construirUsuario(loginBD, contraseña, rolBD);
					}
				}
			}
		} catch (Throwable t) {
			// Base de datos no disponible: no se puede validar contra ella.
		}
		return null;
	}

	// ------------------------------------------------------------------
	// Registro
	// ------------------------------------------------------------------

	public boolean registrarUsuario(Usuario usuario) {
		if (usuario == null || usuario.getLogin() == null || usuario.getLogin().trim().isEmpty()) {
			return false;
		}
		USUARIOS.put(usuario.getLogin(), usuario);
		insertarUsuarioBD(usuario);
		return true;
	}

	public boolean eliminarUsuario(String login) {
		if (login == null || login.trim().isEmpty()) {
			return false;
		}
		boolean enMemoria = USUARIOS.remove(login) != null;
		boolean enBD = eliminarUsuarioBD(login);
		return enMemoria || enBD;
	}

	public void limpiar() {
		USUARIOS.clear();
	}

	// ------------------------------------------------------------------
	// Tipo de usuario según rol
	// ------------------------------------------------------------------

	public static String rolDe(Usuario usuario) {
		if (usuario == null) {
			return "";
		}
		// El tipo concreto de la clase prevalece como señal de rol.
		if (usuario instanceof Propietario) return ROL_PROPIETARIO;
		if (usuario instanceof Obrador) return ROL_OBRADOR;
		if (usuario instanceof Dependiente) return ROL_DEPENDIENTE;
		String rol = usuario.getRol();
		if (rol != null && !rol.trim().isEmpty()) {
			return rol.trim().toLowerCase(Locale.ROOT);
		}
		if (usuario instanceof Panadero) return ROL_PANADERO;
		return "";
	}

	public static boolean esRol(Usuario usuario, String rol) {
		if (rol == null) return false;
		return rolDe(usuario).equals(rol.trim().toLowerCase(Locale.ROOT));
	}

	public static boolean rolRegistroPermitido(String rol) {
		if (rol == null) return false;
		return ROLES_REGISTRO.contains(rol.trim().toLowerCase(Locale.ROOT));
	}

	private static Usuario construirUsuario(String login, String contraseña, String rol) {
		String r = (rol != null) ? rol.trim().toLowerCase(Locale.ROOT) : "";
		Usuario u;
		switch (r) {
			case ROL_OBRADOR:     u = new Obrador(); break;
			case ROL_DEPENDIENTE: u = new Dependiente(); break;
			case ROL_PROPIETARIO: u = new Propietario(); break;
			case ROL_PANADERO:    u = new Panadero(); break;
			default:              u = new Usuario(); break;
		}
		u.setLogin(login);
		u.setContraseña(contraseña);
		u.setRol(rol);
		u.setAutenticado(true);
		return u;
	}

	private void insertarUsuarioBD(Usuario u) {
		try {
			AgenteBD agente = AgenteBD.getAgenteBD();
			String rol = u.getRol();
			String sql = "INSERT INTO usuario (login, pass, rol) VALUES ("
					+ quote(u.getLogin()) + ", " + quote(u.getContraseña()) + ", " + quote(rol) + ") "
					+ "ON DUPLICATE KEY UPDATE pass = VALUES(pass), rol = VALUES(rol)";
			agente.insert(sql);
		} catch (Throwable t) {
			// sin base de datos: solo memoria
		}
	}

	private boolean eliminarUsuarioBD(String login) {
		try {
			AgenteBD agente = AgenteBD.getAgenteBD();
			int n = agente.delete("DELETE FROM usuario WHERE login = " + quote(login));
			return n > 0;
		} catch (Throwable t) {
			return false;
		}
	}

	private static boolean credencialesValidas(String esperada, String recibida) {
		return esperada != null && esperada.equals(recibida);
	}

	private static String escaparSQL(String s) {
		return s.replace("'", "''");
	}

	private static String quote(String s) {
		if (s == null) return "NULL";
		return "'" + s.replace("'", "''") + "'";
	}
}
