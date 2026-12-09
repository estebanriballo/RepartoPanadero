package Persistencia;

import java.sql.*;
import java.util.*;

public class AgenteBD {

	private static AgenteBD mInstancia;

	/** Conexión gestionada manualmente con {@link #conectar()}. */
	protected static Connection mBD;

	private static final String DRIVER_PRINCIPAL = "com.mysql.cj.jdbc.Driver";
	private static final String DRIVER_RESPALDO = "com.mysql.jdbc.Driver";

	private static final String URL_DEFECTO = "jdbc:mysql://localhost:3306/uclm";
	private static final String USUARIO_DEFECTO = "root";
	private static final String CLAVE_DEFECTO = "1234";

	public AgenteBD() {
	}

	public void Agente() {
		conectar();
	}

	public static synchronized AgenteBD getAgenteBD() {
		if (mInstancia == null) {
			mInstancia = new AgenteBD();
		}
		mInstancia.conectar();
		return mInstancia;
	}

	public synchronized void conectar() {
		try {
			if (mBD != null && !mBD.isClosed()) {
				return;
			}
		} catch (SQLException e) {
			mBD = null;
		}
		cargarDriver();
		try {
			mBD = DriverManager.getConnection(urlBD(), usuarioBD(), claveBD());
		} catch (SQLException e) {
			mBD = null;
		}
	}

	public synchronized void desconectar() {
		try {
			if (mBD != null && !mBD.isClosed()) {
				mBD.close();
			}
		} catch (SQLException e) {
			// ignorar
		} finally {
			mBD = null;
		}
	}

	public int insert(String SQL) {
		return ejecutarUpdate(SQL);
	}

	public Vector<Object> nsert(String SQL) {
		return ejecutarQuery(SQL);
	}

	public Vector<Object> select(String SQL) {
		return ejecutarQuery(SQL);
	}

	public int update(String SQL) {
		return ejecutarUpdate(SQL);
	}

	public int delete(String SQL) {
		return ejecutarUpdate(SQL);
	}

	// ------------------------------------------------------------------
	// Interno
	// ------------------------------------------------------------------

	private int ejecutarUpdate(String SQL) {
		if (SQL == null) {
			return -1;
		}
		Connection c = abrirConexion();
		if (c == null) {
			return -1;
		}
		Statement stmt = null;
		try {
			stmt = c.createStatement();
			return stmt.executeUpdate(SQL);
		} catch (SQLException e) {
			return -1;
		} finally {
			cerrar(stmt);
			cerrar(c);
		}
	}

	private Vector<Object> ejecutarQuery(String SQL) {
		Vector<Object> resultado = new Vector<Object>();
		if (SQL == null) {
			return resultado;
		}
		Connection c = abrirConexion();
		if (c == null) {
			return resultado;
		}
		Statement stmt = null;
		ResultSet rs = null;
		try {
			stmt = c.createStatement();
			rs = stmt.executeQuery(SQL);
			ResultSetMetaData rsmd = rs.getMetaData();
			int numCol = rsmd.getColumnCount();
			while (rs.next()) {
				Vector<Object> fila = new Vector<Object>();
				for (int i = 1; i <= numCol; i++) {
					fila.add(rs.getObject(i));
				}
				resultado.add(fila);
			}
		} catch (SQLException e) {
			// devolver lo acumulado hasta el error
		} finally {
			cerrar(rs);
			cerrar(stmt);
			cerrar(c);
		}
		return resultado;
	}

	private Connection abrirConexion() {
		cargarDriver();
		try {
			return DriverManager.getConnection(urlBD(), usuarioBD(), claveBD());
		} catch (SQLException e) {
			return null;
		}
	}

	private static void cargarDriver() {
		try {
			Class.forName(DRIVER_PRINCIPAL);
			return;
		} catch (ClassNotFoundException e) {
			// probar respaldo
		}
		try {
			Class.forName(DRIVER_RESPALDO);
		} catch (ClassNotFoundException e) {
			// sin driver JDBC disponible
		}
	}

	private static String urlBD() {
		String v = System.getProperty("repartopanadero.db.url");
		if (v == null || v.isEmpty()) v = System.getProperty("db.url");
		return (v == null || v.isEmpty()) ? URL_DEFECTO : v;
	}

	private static String usuarioBD() {
		String v = System.getProperty("repartopanadero.db.user");
		if (v == null || v.isEmpty()) v = System.getProperty("db.user");
		return (v == null || v.isEmpty()) ? USUARIO_DEFECTO : v;
	}

	private static String claveBD() {
		String v = System.getProperty("repartopanadero.db.password");
		if (v == null) v = System.getProperty("db.password");
		if (v == null) v = System.getProperty("repartopanadero.db.clave");
		if (v == null) v = System.getProperty("db.clave");
		return (v == null) ? CLAVE_DEFECTO : v;
	}

	private static void cerrar(ResultSet rs) {
		if (rs != null) {
			try { rs.close(); } catch (SQLException e) { /* ignorar */ }
		}
	}

	private static void cerrar(Statement stmt) {
		if (stmt != null) {
			try { stmt.close(); } catch (SQLException e) { /* ignorar */ }
		}
	}

	private static void cerrar(Connection c) {
		if (c != null) {
			try { c.close(); } catch (SQLException e) { /* ignorar */ }
		}
	}
}
