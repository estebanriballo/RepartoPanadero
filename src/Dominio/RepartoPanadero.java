package Dominio;

import java.util.*;

import Persistencia.AgenteBD;
import Presentación.IUEnviarPedido;
import Presentación.IURealizarPedido;

/**
 * Punto de entrada de la aplicación de reparto de panadería.
 *
 * <p>Ofrece un menú por consola que utiliza la capa de Presentación
 * ({@link IURealizarPedido}, {@link IUEnviarPedido}) sobre la lógica de
 * dominio ({@link GestorPedidos}, {@link GestorUsuario}, {@link Catalogo})
 * y la persistencia ({@link AgenteBD}).</p>
 *
 * <p><b>Es necesario autenticarse antes</b>: hasta que no haya un usuario
 * autenticado, las únicas opciones son <i>autenticarse</i>, <i>registrar
 * usuario</i> y <i>salir</i>. Una vez autenticado, el menú muestra
 * <b>únicamente las tareas del tipo de usuario</b>:</p>
 * <ul>
 *   <li><b>Cliente</b> (rol {@code cliente}): ver catálogo, realizar pedido, consultar estado.</li>
 *   <li><b>Panadero</b> (rol {@code panadero}): ver pedidos, ver detalle.</li>
 *   <li><b>Obrador</b> (rol {@code obrador}): + ver pedidos a preparar, preparar.</li>
 *   <li><b>Dependiente</b> (rol {@code dependiente}): + ver listos, actualizar estado, enviar, cancelar, rechazar, entregar.</li>
 *   <li><b>Propietario</b> (rol {@code propietario}): + consultar actividad.</li>
 * </ul>
 */
public class RepartoPanadero {

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in, "UTF-8");
        try {
            new RepartoPanadero().menu(in);
        } finally {
            in.close();
            try {
                AgenteBD.getAgenteBD().desconectar();
            } catch (Throwable t) {
                // ignorar al cerrar
            }
        }
    }

    // ------------------------------------------------------------------
    // Menú principal con control de acceso
    // ------------------------------------------------------------------

    private void menu(Scanner in) {
        IURealizarPedido iuRealizar = new IURealizarPedido();
        IUEnviarPedido iuEnviar = new IUEnviarPedido();
        GestorPedidos gestorPedidos = new GestorPedidos();
        GestorUsuario gestorUsuario = new GestorUsuario();
        Usuario usuarioActual = null;

        boolean salir = false;
        while (!salir) {
            try {
                if (usuarioActual == null) {
                    // --- No autenticado: solo acceso ---
                    imprimirMenuAcceso();
                    String opcion = leerLinea(in, "Opción: ");
                    if (opcion == null) break; // fin de entrada
                    switch (opcion.trim()) {
                        case "1":
                            usuarioActual = autenticarse(in, gestorUsuario);
                            if (usuarioActual != null) {
                                iuEnviar.setUsuario(usuarioActual);
                            }
                            break;
                        case "2":
                            registrarUsuario(in, gestorUsuario);
                            break;
                        case "0":
                            salir = true;
                            break;
                        default:
                            System.out.println("Debes autenticarte para realizar tareas. Opción no válida.");
                    }
                } else {
                    // --- Autenticado: tareas según el tipo de usuario ---
                    imprimirMenuUsuario(usuarioActual);
                    String opcion = leerLinea(in, "Opción: ");
                    if (opcion == null) break; // fin de entrada
                    if (ELIMINAR_CUENTA.equals(opcion.trim())) {
                        if (eliminarCuenta(in, usuarioActual, gestorUsuario)) {
                            usuarioActual = null;
                            iuEnviar.setUsuario(null);
                        }
                    } else {
                        despachar(in, opcion.trim(), usuarioActual, iuRealizar, iuEnviar, gestorPedidos);
                        // cerrar sesión / salir
                        if (CERRAR_SESION.equals(opcion.trim())) {
                            usuarioActual = null;
                            iuEnviar.setUsuario(null);
                            System.out.println("Sesión cerrada.");
                        } else if (SALIR.equals(opcion.trim()) || "0".equals(opcion.trim())) {
                            salir = true;
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Se ha producido un error: " + e.getMessage());
            }
            System.out.println();
        }
        System.out.println("Hasta pronto.");
    }

    private static final String CERRAR_SESION = "cerrar";
    private static final String SALIR = "salir";
    private static final String ELIMINAR_CUENTA = "eliminar";

    /**
     * Despacha la tarea elegida según el tipo/rol del usuario autenticado.
     */
    private void despachar(Scanner in, String opcion, Usuario u,
            IURealizarPedido iuRealizar, IUEnviarPedido iuEnviar, GestorPedidos gestorPedidos) {

        String rol = GestorUsuario.rolDe(u);

        // Opciones comunes a todos los usuarios autenticados.
        if (CERRAR_SESION.equals(opcion) || SALIR.equals(opcion) || "0".equals(opcion)) {
            return;
        }

        if (GestorUsuario.ROL_PROPIETARIO.equals(rol)) {
            tareasPropietario(in, opcion, u, gestorPedidos);
        } else if (GestorUsuario.ROL_DEPENDIENTE.equals(rol)) {
            tareasDependiente(in, opcion, u, iuEnviar, gestorPedidos);
        } else if (GestorUsuario.ROL_OBRADOR.equals(rol)) {
            tareasObrador(in, opcion, u, gestorPedidos);
        } else if (GestorUsuario.ROL_PANADERO.equals(rol)) {
            tareasPanadero(in, opcion, u, gestorPedidos);
        } else if (GestorUsuario.ROL_CLIENTE.equals(rol)) {
            tareasCliente(in, opcion, u, iuRealizar, gestorPedidos);
        } else {
            // Usuario base sin rol específico: sin tareas propias.
            System.out.println("Tu usuario no tiene tareas asignadas.");
        }
    }

    // ------------------------------------------------------------------
    // Tareas por tipo de usuario
    // ------------------------------------------------------------------

    /** Cliente: catálogo, realizar pedido, consultar estado. */
    private void tareasCliente(Scanner in, String opcion, Usuario u,
            IURealizarPedido iuRealizar, GestorPedidos gestorPedidos) {
        switch (opcion) {
            case "1":
                iuRealizar.mostrarCatalogo();
                break;
            case "2":
                realizarPedido(in, iuRealizar);
                break;
            case "3":
                consultarEstado(in, gestorPedidos);
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }

    /** Panadero: ver pedidos y detalle. */
    private void tareasPanadero(Scanner in, String opcion, Usuario u, GestorPedidos gestorPedidos) {
        Panadero panadero = (u instanceof Panadero) ? (Panadero) u : new Panadero();
        switch (opcion) {
            case "1":
                listarPedidos(panadero.pedidos());
                break;
            case "2":
                verDetallePedido(in, panadero);
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }

    /** Obrador: tareas de panadero + preparar. */
    private void tareasObrador(Scanner in, String opcion, Usuario u, GestorPedidos gestorPedidos) {
        Obrador obrador = (u instanceof Obrador) ? (Obrador) u : new Obrador();
        switch (opcion) {
            case "1":
                listarPedidos(obrador.pedidos());
                break;
            case "2":
                verDetallePedido(in, obrador);
                break;
            case "3":
                listarPedidos(obrador.obtenerPedidosPreparar(), "Pedidos a preparar");
                break;
            case "4":
                prepararPedido(in, gestorPedidos, obrador);
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }

    /** Dependiente: tareas de panadero + gestión de estado/envío. */
    private void tareasDependiente(Scanner in, String opcion, Usuario u,
            IUEnviarPedido iuEnviar, GestorPedidos gestorPedidos) {
        Dependiente dependiente = (u instanceof Dependiente) ? (Dependiente) u : new Dependiente();
        switch (opcion) {
            case "1":
                listarPedidos(dependiente.pedidos());
                break;
            case "2":
                verDetallePedido(in, dependiente);
                break;
            case "3":
                iuEnviar.setUsuario(dependiente);
                iuEnviar.mostrarPedidoListo();
                break;
            case "4":
                actualizarEstado(in, gestorPedidos, dependiente);
                break;
            case "5":
                String refEnvio = leerLinea(in, "Referencia del pedido a enviar: ");
                if (refEnvio != null && !refEnvio.trim().isEmpty()) {
                    iuEnviar.setUsuario(dependiente);
                    iuEnviar.seleccionarPedido(refEnvio.trim());
                    iuEnviar.enviarPedido(refEnvio.trim());
                }
                break;
            case "6":
                cambiarEstadoSimple(in, gestorPedidos, dependiente, EstadoPedido.cancelado, "cancelar");
                break;
            case "7":
                cambiarEstadoSimple(in, gestorPedidos, dependiente, EstadoPedido.rechazado, "rechazar");
                break;
            case "8":
                cambiarEstadoSimple(in, gestorPedidos, dependiente, EstadoPedido.entregado, "entregar");
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }

    /** Propietario: tareas de panadero + consultar actividad. */
    private void tareasPropietario(Scanner in, String opcion, Usuario u, GestorPedidos gestorPedidos) {
        Propietario propietario = (u instanceof Propietario) ? (Propietario) u : new Propietario();
        switch (opcion) {
            case "1":
                listarPedidos(propietario.consultarActividad(), "Actividad");
                break;
            case "2":
                listarPedidos(propietario.pedidos());
                break;
            case "3":
                verDetallePedido(in, propietario);
                break;
            case "4":
                listarPedidos(gestorPedidos.obtenerPedidosListos(), "Pedidos listos");
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }

    // ------------------------------------------------------------------
    // Menús
    // ------------------------------------------------------------------

    private void imprimirMenuAcceso() {
        System.out.println("==========================================");
        System.out.println("   RepartoPanadero — Menú principal");
        System.out.println("==========================================");
        System.out.println("Debes autenticarte para realizar tareas.");
        System.out.println("  1. Autenticarse");
        System.out.println("  2. Registrar usuario");
        System.out.println("  0. Salir");
    }

    private void imprimirMenuUsuario(Usuario u) {
        String rol = GestorUsuario.rolDe(u);
        System.out.println("==========================================");
        System.out.println("   RepartoPanadero — " + tituloRol(rol));
        System.out.println("==========================================");
        System.out.println("(sesión: " + safe(u.getLogin()) + (rol.isEmpty() ? "" : ", rol=" + rol) + ")");

        if (GestorUsuario.ROL_PROPIETARIO.equals(rol)) {
            System.out.println("  1. Consultar actividad (todos los pedidos)");
            System.out.println("  2. Ver mis pedidos");
            System.out.println("  3. Ver detalle de un pedido");
            System.out.println("  4. Ver pedidos listos para enviar");
        } else if (GestorUsuario.ROL_DEPENDIENTE.equals(rol)) {
            System.out.println("  1. Ver pedidos");
            System.out.println("  2. Ver detalle de un pedido");
            System.out.println("  3. Ver pedidos listos para enviar");
            System.out.println("  4. Actualizar estado de un pedido");
            System.out.println("  5. Enviar pedido");
            System.out.println("  6. Cancelar pedido");
            System.out.println("  7. Rechazar pedido");
            System.out.println("  8. Marcar pedido como entregado");
        } else if (GestorUsuario.ROL_OBRADOR.equals(rol)) {
            System.out.println("  1. Ver mis pedidos");
            System.out.println("  2. Ver detalle de un pedido");
            System.out.println("  3. Ver pedidos a preparar");
            System.out.println("  4. Preparar pedido");
        } else if (GestorUsuario.ROL_PANADERO.equals(rol)) {
            System.out.println("  1. Ver mis pedidos");
            System.out.println("  2. Ver detalle de un pedido");
        } else if (GestorUsuario.ROL_CLIENTE.equals(rol)) {
            System.out.println("  1. Ver catálogo");
            System.out.println("  2. Realizar pedido");
            System.out.println("  3. Consultar estado de un pedido");
        } else {
            System.out.println("  (tu usuario no tiene tareas asignadas)");
        }
        System.out.println("  cerrar. Cerrar sesión");
        System.out.println("  eliminar. Eliminar cuenta");
        System.out.println("  0. Salir");
    }

    private static String tituloRol(String rol) {
        if (GestorUsuario.ROL_PROPIETARIO.equals(rol)) return "Propietario";
        if (GestorUsuario.ROL_DEPENDIENTE.equals(rol)) return "Dependiente";
        if (GestorUsuario.ROL_OBRADOR.equals(rol)) return "Obrador";
        if (GestorUsuario.ROL_PANADERO.equals(rol)) return "Panadero";
        if (GestorUsuario.ROL_CLIENTE.equals(rol)) return "Cliente";
        return "Usuario";
    }

    // ------------------------------------------------------------------
    // Acceso: autenticarse / registrar / cerrar sesión
    // ------------------------------------------------------------------

    private Usuario autenticarse(Scanner in, GestorUsuario gestorUsuario) {
        String login = leerLinea(in, "Login: ");
        String contraseña = leerContraseña(in, "Contraseña: "); // no se muestra al escribir
        Usuario u = gestorUsuario.autenticarse(login, contraseña);
        if (u != null) {
            System.out.println("Autenticado como " + u.getLogin()
                    + (GestorUsuario.rolDe(u).isEmpty() ? "" : " (" + GestorUsuario.rolDe(u) + ")") + ".");
        } else {
            System.out.println("Credenciales no válidas.");
        }
        return u;
    }

    /**
     * Registra un nuevo usuario. El rol se elige entre {@link GestorUsuario#ROLES_REGISTRO}
     * (<b>no se puede elegir el rol {@code usuario}</b>). La contraseña no se muestra al escribirla.
     */
    private void registrarUsuario(Scanner in, GestorUsuario gestorUsuario) {
        String login = leerLinea(in, "Login: ");
        if (login == null || login.trim().isEmpty()) {
            System.out.println("Login vacío; no se registra.");
            return;
        }
        String contraseña = leerContraseña(in, "Contraseña: "); // no se muestra al escribir
        System.out.println("Tipo de usuario: " + String.join(" | ", GestorUsuario.ROLES_REGISTRO)
                + "   (el rol 'usuario' no se puede elegir)");
        String rol = leerLinea(in, "Rol: ");
        if (!GestorUsuario.rolRegistroPermitido(rol)) {
            System.out.println("Rol no válido. Elige uno de: " + String.join(", ", GestorUsuario.ROLES_REGISTRO)
                    + ". No se puede elegir el rol 'usuario'.");
            return;
        }
        Usuario u = new Usuario(login.trim(), contraseña, rol.trim().toLowerCase(Locale.ROOT));
        if (gestorUsuario.registrarUsuario(u)) {
            System.out.println("Usuario '" + u.getLogin() + "' registrado con rol '" + u.getRol() + "'.");
        } else {
            System.out.println("No se ha podido registrar el usuario.");
        }
    }

    /**
     * Elimina la cuenta del usuario autenticado (con confirmación).
     * @return true si la cuenta se eliminó (la sesión debe cerrarse)
     */
    private boolean eliminarCuenta(Scanner in, Usuario usuario, GestorUsuario gestorUsuario) {
        String login = usuario.getLogin();
        String confirma = leerLinea(in, "¿Seguro que quieres eliminar la cuenta '" + safe(login) + "'? (s/n): ");
        if (confirma == null || !confirma.trim().equalsIgnoreCase("s")) {
            System.out.println("Operación cancelada.");
            return false;
        }
        boolean ok = gestorUsuario.eliminarUsuario(login);
        if (ok) {
            System.out.println("Cuenta '" + safe(login) + "' eliminada. Sesión cerrada.");
        } else {
            System.out.println("No se ha podido eliminar la cuenta.");
        }
        return ok;
    }

    // ------------------------------------------------------------------
    // Realizar pedido (Presentación.IURealizarPedido)
    // ------------------------------------------------------------------

    private void realizarPedido(Scanner in, IURealizarPedido iu) {
        iu.limpiarSeleccion();
        iu.mostrarCatalogo();
        iu.seleccionarProductos();

        Catalogo catalogo = iu.getCatalogo();
        while (true) {
            String id = leerLinea(in, "Id de producto a añadir (vacío para terminar): ");
            if (id == null || id.trim().isEmpty()) {
                break;
            }
            Producto producto = buscarProducto(catalogo, id.trim());
            if (producto == null) {
                System.out.println("  No existe el producto con id '" + id.trim() + "'.");
                continue;
            }
            int cantidad = leerEntero(in, "Cantidad [1]: ", 1);
            String observaciones = leerLinea(in, "Observaciones de la línea (vacío para ninguna): ");
            iu.agregarSeleccion(producto, cantidad, observaciones == null ? "" : observaciones.trim());
        }

        System.out.println("Datos del encargo:");
        String nombre = leerLinea(in, "Nombre: ");
        String telefono = leerLinea(in, "Teléfono: ");
        String email = leerLinea(in, "Email: ");
        String lugarEntrega = leerLinea(in, "Lugar de entrega: ");
        Date fechaEntrega = leerFecha(in, "Fecha de entrega (yyyy-MM-dd [HH:mm]): ");
        String alergenos = leerLinea(in, "Alérgenos (vacío para ninguno): ");
        String notas = leerLinea(in, "Notas (vacío para ninguna): ");

        DatosEncargo datos = new DatosEncargo(nombre, telefono, email, lugarEntrega, fechaEntrega, alergenos, notas);

        String referencia = iu.procesarPedidoConReferencia(datos);
        if (referencia != null) {
            System.out.println("Guarde su referencia: " + referencia);
        }
    }

    // ------------------------------------------------------------------
    // Tareas comunes de panadería
    // ------------------------------------------------------------------

    private void consultarEstado(Scanner in, GestorPedidos gestorPedidos) {
        String referencia = leerLinea(in, "Referencia del pedido: ");
        if (referencia == null || referencia.trim().isEmpty()) return;
        Pedido pedido = gestorPedidos.consultarEstado(referencia.trim());
        if (pedido == null) {
            System.out.println("No existe ningún pedido con referencia " + referencia.trim() + ".");
            return;
        }
        imprimirPedido(pedido);
    }

    private void verDetallePedido(Scanner in, Panadero panadero) {
        String referencia = leerLinea(in, "Referencia del pedido: ");
        if (referencia == null || referencia.trim().isEmpty()) return;
        Pedido pedido = panadero.detDetallesPedido(referencia.trim());
        if (pedido == null) {
            System.out.println("No existe ningún pedido con referencia " + referencia.trim() + ".");
            return;
        }
        imprimirPedido(pedido);
    }

    private void prepararPedido(Scanner in, GestorPedidos gestorPedidos, Obrador obrador) {
        String referencia = leerLinea(in, "Referencia del pedido a preparar: ");
        if (referencia == null || referencia.trim().isEmpty()) return;
        Pedido pedido = gestorPedidos.consultarEstado(referencia.trim());
        if (pedido == null) {
            System.out.println("No existe ningún pedido con referencia " + referencia.trim() + ".");
            return;
        }
        obrador.preparacion(pedido);
        System.out.println("Pedido " + pedido.getReferencia() + " -> estado " + pedido.getEstado());
    }

    private void actualizarEstado(Scanner in, GestorPedidos gestorPedidos, Dependiente dependiente) {
        String referencia = leerLinea(in, "Referencia del pedido: ");
        if (referencia == null || referencia.trim().isEmpty()) return;
        System.out.println("Estados disponibles:");
        for (EstadoPedido e : EstadoPedido.values()) {
            System.out.println("  - " + e.name());
        }
        String estadoStr = leerLinea(in, "Nuevo estado: ");
        EstadoPedido nuevoEstado = parseEstado(estadoStr);
        if (nuevoEstado == null) {
            System.out.println("Estado no válido.");
            return;
        }
        boolean ok = gestorPedidos.cambiarEstado(referencia.trim(), nuevoEstado, dependiente);
        System.out.println(ok
                ? "Estado actualizado a " + nuevoEstado.name() + "."
                : "No se ha podido cambiar el estado (pedido inexistente o transición no válida).");
    }

    private void cambiarEstadoSimple(Scanner in, GestorPedidos gestorPedidos, Usuario usuario,
            EstadoPedido estado, String verbo) {
        String referencia = leerLinea(in, "Referencia del pedido a " + verbo + ": ");
        if (referencia == null || referencia.trim().isEmpty()) return;
        boolean ok = gestorPedidos.cambiarEstado(referencia.trim(), estado, usuario);
        System.out.println(ok
                ? "Pedido " + referencia.trim() + " -> " + estado.name()
                : "No se ha podido " + verbo + " el pedido (inexistente o transición no válida).");
    }

    // ------------------------------------------------------------------
    // Impresión / lectura / helpers
    // ------------------------------------------------------------------

    private void listarPedidos(List<Pedido> pedidos) {
        listarPedidos(pedidos, "Pedidos");
    }

    private void listarPedidos(List<Pedido> pedidos, String titulo) {
        if (pedidos == null) pedidos = new ArrayList<Pedido>();
        System.out.println(titulo + " (" + pedidos.size() + "):");
        if (pedidos.isEmpty()) {
            System.out.println("  (ninguno)");
        }
        for (Pedido p : pedidos) {
            imprimirPedido(p);
        }
    }

    private void imprimirPedido(Pedido p) {
        if (p == null) return;
        System.out.println("  " + p.getReferencia()
                + " | estado=" + p.getEstado()
                + " | entrega=" + (p.getFechaEntrega() != null ? p.getFechaEntrega() : "-")
                + " | lugar=" + safe(p.getLugarEntrega()));
        for (DetallesPedido d : p.getDetalles()) {
            String prod = (d.getProducto() != null)
                    ? safe(d.getProducto().getId()) + " " + safe(d.getProducto().getNombre())
                    : "(producto)";
            System.out.println("      · " + d.getCantidad() + " x " + prod.trim()
                    + (d.getObservaciones() != null && !d.getObservaciones().isEmpty()
                            ? " (" + d.getObservaciones() + ")" : ""));
        }
    }

    private Producto buscarProducto(Catalogo catalogo, String id) {
        for (Producto p : catalogo.obtenerProductos()) {
            if (p != null && id.equalsIgnoreCase(p.getId())) {
                return p;
            }
        }
        return null;
    }

    private static EstadoPedido parseEstado(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        try {
            return EstadoPedido.valueOf(s.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String safe(String s) {
        return (s != null) ? s : "";
    }

    private static String leerLinea(Scanner in, String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) return null;
        return in.nextLine();
    }

    /**
     * Lee una contraseña <b>sin mostrarla</b> mientras se escribe. En una
     * consola interactiva usa {@link java.io.Console#readPassword}; si no hay
     * consola (IDE, entrada redirigida) recurre a leer una línea normal, ya
     * que no hay eco de terminal que ocultar. La contraseña nunca se imprime.
     */
    private static String leerContraseña(Scanner in, String prompt) {
        java.io.Console console = System.console();
        if (console != null) {
            char[] pwd = console.readPassword("%s", prompt);
            return (pwd != null) ? new String(pwd) : "";
        }
        return leerLinea(in, prompt);
    }

    private static int leerEntero(Scanner in, String prompt, int defecto) {
        String linea = leerLinea(in, prompt);
        if (linea == null || linea.trim().isEmpty()) return defecto;
        try {
            int v = Integer.parseInt(linea.trim());
            return v > 0 ? v : defecto;
        } catch (NumberFormatException e) {
            return defecto;
        }
    }

    private static Date leerFecha(Scanner in, String prompt) {
        String linea = leerLinea(in, prompt);
        if (linea == null || linea.trim().isEmpty()) return null;
        String s = linea.trim();
        String[] formatos = { "yyyy-MM-dd HH:mm", "yyyy-MM-dd'T'HH:mm", "yyyy-MM-dd" };
        for (String fmt : formatos) {
            try {
                return new java.text.SimpleDateFormat(fmt).parse(s);
            } catch (java.text.ParseException e) {
                // probar siguiente formato
            }
        }
        System.out.println("  Fecha no reconocida; se deja sin fecha.");
        return null;
    }
}
