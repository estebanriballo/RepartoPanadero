package Dominio;

import java.util.*;

import Persistencia.AgenteBD;

/**
 * Gestor de usuarios. Valida credenciales contra un registro en memoria y,
 * si no hay coincidencia, contra la tabla {@code usuario(login, pass, rol)}
 * de la base de datos (a través de {@link AgenteBD}). Si la base de datos no
 * está disponible, solo se usa el registro en memoria.
 *
 * <p>Devuelve el usuario con su <b>tipo</b> adecuado según su rol:</p>
 * <ul>
 *   <li>{@code obrador} &rarr; {@link Obrador}</li>
 *   <li>{@code dependiente} &rarr; {@link Dependiente}</li>
 *   <li>{@code propietario} &rarr; {@link Propietario}</li>
 *   <li>{@code panadero} &rarr; {@link Panadero}</li>
 *   <li>resto (incl. {@code usuario}, {@code cliente}) &rarr; {@link Usuario}</li>
 * </ul>
 */
public class GestorUsuario {

	// Roles reconocidos.
	public static final String ROL_USUARIO = "usuario";
	public static final String ROL_PANADERO = "panadero";
	public static final String ROL_OBRADOR = "obrador";
	public static final String ROL_DEPENDIENTE = "dependiente";
	public static final String ROL_PROPIETARIO = "propietario";
	public static final String ROL_CLIENTE = "cliente";

	/**
	 * Roles que se pueden elegir al registrarse. <b>No incluye {@link #ROL_USUARIO}</b>.
	 */
	public static final List<String> ROLES_REGISTRO = Collections.unmodifiableList(Arrays.asList(
			ROL_PANADERO, ROL_OBRADOR, ROL_DEPENDIENTE, ROL_PROPIETARIO, ROL_CLIENTE));

	/** Registro en memoria de usuarios conocidos, indexado por login. */
	private static final Map<String, Usuario> USUARIOS =
			Collections.synchronizedMap(new HashMap<String, Usuario>());

	/**
	 * Autentica un usuario.
	 *
	 * @param login login del usuario
	 * @param contraseña contraseña del usuario
	 * @return el usuario autenticado (con su tipo según rol), o null si las credenciales no son válidas
	 */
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

	/**
	 * Registra un usuario en el registro en memoria y, si la base de datos
	 * está disponible, lo inserta/actualiza en la tabla {@code usuario}.
	 *
	 * @param usuario usuario a registrar (debe tener login no vacío)
	 * @return true si se registró
	 */
	public boolean registrarUsuario(Usuario usuario) {
		if (usuario == null || usuario.getLogin() == null || usuario.getLogin().trim().isEmpty()) {
			return false;
		}
		USUARIOS.put(usuario.getLogin(), usuario);
		insertarUsuarioBD(usuario);
		return true;
	}

	/**
	 * Elimina un usuario por login del registro en memoria y, si la base de
	 * datos está disponible, de la tabla {@code usuario}.
	 *
	 * @param login login del usuario a eliminar
	 * @return true si se eliminó (de memoria y/o de la base de datos)
	 */
	public boolean eliminarUsuario(String login) {
		if (login == null || login.trim().isEmpty()) {
			return false;
		}
		boolean enMemoria = USUARIOS.remove(login) != null;
		boolean enBD = eliminarUsuarioBD(login);
		return enMemoria || enBD;
	}

	/**
	 * Elimina todos los usuarios del registro en memoria. Principalmente para pruebas.
	 */
	public void limpiar() {
		USUARIOS.clear();
	}

	// ------------------------------------------------------------------
	// Tipo de usuario según rol
	// ------------------------------------------------------------------

	/**
	 * @param usuario usuario
	 * @return rol normalizado (minúsculas), o "" si no tiene
	 */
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

	/**
	 * @param usuario usuario a comprobar
	 * @param rol rol a comprobar (sin distinguir mayúsculas)
	 * @return true si el usuario tiene ese rol
	 */
	public static boolean esRol(Usuario usuario, String rol) {
		if (rol == null) return false;
		return rolDe(usuario).equals(rol.trim().toLowerCase(Locale.ROOT));
	}

	/**
	 * @param rol rol candidato
	 * @return true si el rol se puede elegir al registrarse
	 *         ({@link #ROLES_REGISTRO}); el rol {@link #ROL_USUARIO} no se permite
	 */
	public static boolean rolRegistroPermitido(String rol) {
		if (rol == null) return false;
		return ROLES_REGISTRO.contains(rol.trim().toLowerCase(Locale.ROOT));
	}

	/**
	 * Construye el usuario con el tipo concreto adecuado a su rol.
	 */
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
