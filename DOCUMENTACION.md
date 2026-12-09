# RepartoPanadero — Documentación

Aplicación de consola en Java para la **gestión y reparto de pedidos de una panadería**.
Cada clase del proyecto se documenta aquí: qué hace, qué campos tiene, qué métodos
ofrece, qué hace cada método y **cómo se relaciona con las demás clases**.

- Proyecto NetBeans (`build.xml`, Ant). `main.class=Dominio.RepartoPanadero`. Fuente `UTF-8`. Java (JDK 26 en este entorno).
- Punto de entrada: `Dominio.RepartoPanadero.main`. Menú interactivo por consola.
- Licencia/código original: esqueleto generado con métodos `throw new UnsupportedOperationException()`; **todos los métodos están ahora implementados**; no queda ningún `TODO`. Los nombres originales (incluidas erratas como `generearReferencia`, `mostraResultador`, `detDetallesPedido`, `nsert`) se conservan.
- **Nota**: en este documento, lo que no pertenece al esqueleto original se marca como *[añadido]*.

---

## 1. Arquitectura

Tres paquetes + un paquete de aplicación:

| Paquete | Capa | Responsabilidad |
|---|---|---|
| `Dominio` | Negocio / dominio | Clases del modelo, reglas (máquina de estados, validación), gestores `GestorPedidos`, `GestorUsuario`, `Catalogo`, aplicación `RepartoPanadero`. |
| `Persistencia` | Datos | `AgenteBD`, agente JDBC singleton contra MySQL. |
| `Presentación` | Interfaz de usuario | `IURealizarPedido`, `IUEnviarPedido`. (`Presentación` con tilde; el paquete original se llama así.) |

### Diagrama de relaciones

```mermaid
classDiagram
    class Usuario {
        -String login
        -String contraseña
        -String rol
        -boolean autenticado
        +autenticarse()
    }
    class Panadero {
        -String id
        +pedidos()
        +detDetallesPedido(referencia)
    }
    class Obrador {
        -String zonaTrabajo
        +obtenerPedidosPreparar()
        +preparacion(pedido)
    }
    class Dependiente {
        -String turno
        +actualizarEstado(pedido, estado)
        +cancelarPedido(pedido)
        +rechazarPedido(pedido)
    }
    class Propietario {
        -Date fechaCreacion
        +consultarActividad()
    }
    class Cliente {
        -String nombre
        -String teléfono
        -String email
        -String lugarEntrega
        +consultarEstado(referencia)
    }
    class GestorUsuario {
        +autenticarse(login, contraseña)
        +registrarUsuario(usuario)
        +eliminarUsuario(login)
    }
    class Pedido {
        -String referencia
        -Date fechaSol
        -Date fechaEntrega
        -String lugarEntrega
        -String alergenos
        -String notas
        -EstadoPedido estado
        -List~DetallesPedido~ detalles
        +generearReferencia()
        +validarPedido(nuevoEstado)
        +cambiarEstado(nuevoEstado)
    }
    class EstadoPedido {
        <<enumeration>>
        recibido
        confirmado
        enPreparacion
        listo
        enviado
        entregado
        cancelado
        rechazado
    }
    class DetallesPedido {
        -int cantidad
        -String observaciones
        -Producto producto
    }
    class Producto {
        -String id
        -String nombre
        -String descripcion
        -boolean disponibilidad
        +getProducto()
    }
    class Catalogo {
        -List~Producto~ productos
        +obtenerProductos()
    }
    class DatosEncargo {
        -String nombre
        -String telefono
        -String email
        -String lugarEntrega
        -Date fechaEntrega
        -String alergenos
        -String notas
        +validarEncargo()
    }
    class GestorPedidos {
        +crearPedido(datos)
        +crearPedido(datos, detalles)
        +consultarEstado(referencia)
        +cambiarEstado(referencia, nuevoEstado, usuario)
        +obtenerPedidosListos()
        +enviarPedido(referencia, usuario)
    }
    class AgenteBD {
        <<singleton>>
        +insert(sql)
        +nsert(sql)
        +update(sql)
        +delete(sql)
    }

    Panadero --|> Usuario
    Obrador --|> Panadero
    Dependiente --|> Panadero
    Propietario --|> Panadero

    GestorUsuario ..> Usuario : construye/valida
    GestorUsuario ..> Panadero : construye
    GestorUsuario ..> Obrador : construye
    GestorUsuario ..> Dependiente : construye
    GestorUsuario ..> Propietario : construye

    Cliente ..> GestorPedidos : consulta
    Panadero ..> GestorPedidos : consulta
    Obrador ..> GestorPedidos : opera
    GestorPedidos "1" o-- "*" Pedido : registra
    GestorPedidos ..> DatosEncargo : recibe
    GestorPedidos ..> Usuario : recibe
    Pedido "1" *-- "*" DetallesPedido : contiene
    DetallesPedido o-- Producto
    Catalogo o-- Producto
    Pedido --> EstadoPedido
    Pedido ..> AgenteBD : persiste
    GestorPedidos ..> AgenteBD : persiste
    Catalogo ..> AgenteBD : lee/inserta
    GestorUsuario ..> AgenteBD : consulta
```

### Diagrama del flujo de un pedido

```
DatosEncargo + [DetallesPedido(Producto, cantidad, observaciones)]
        │
        ▼  GestorPedidos.crearPedido(...)
   Pedido(referencia generada, estado=recibido, fechaSol=now, ...)
        │
        ├─ recibido ──(confirmado)──► confirmado ──(enPreparacion)──► enPreparacion ──(listo)──► listo
        │     │  rechazado                  │ cancelado                 cancelado         │
        │     ▼                             ▼                                            ▼
        │  rechazado                     cancelado                                 enviado / entregado
        │                                                                            │
        │                                                                       entregado
        │
        └─ (cancelado permitido desde cualquier estado no final)
```

---

## 2. Paquete `Dominio`

### `Usuario`
Usuario base de la aplicación. Tipo *no* `Cliente`; `Cliente` es independiente (no hereda de `Usuario`).

**Campos:** `login`, `contraseña`, `rol`, `autenticado` *[añadido]*.
*Roles reconocidos* (`GestorUsuario`): `usuario`, `panadero`, `obrador`, `dependiente`, `propietario`, `cliente`. Roles registrables: todos menos `usuario`.

| Constructor / Método | Descripción |
|---|---|
| `Usuario()` | Constructor vacío. |
| `Usuario(login, contraseña, rol)` | Constructor con credenciales y rol. *[añadido]* |
| `autenticarse()` | **[original]** Intenta autenticar con `login`/`contraseña` vía `GestorUsuario`. Si son válidas pone `autenticado=true` y rellena `rol`; si no, `autenticado=false`. No lanza. |
| `getLogin/setLogin`, `getContraseña/setContraseña`, `getContrasena/setContrasena`, `getRol/setRol`, `isAutenticado/setAutenticado` | Acceso a propiedades. *[añadido]* |

**Relaciones:** superclase de `Panadero`. `GestorUsuario` verifica y construye usuarios. Usado como `usuario` en `GestorPedidos.cambiarEstado` / `enviarPedido`, `IUEnviarPedido`, y sesión en `RepartoPanadero`. Persiste en tabla `usuario`.

### `Panadero extends Usuario`
Trabajador de la panadería; base de los roles operativos.

**Campos:** `id` + heredados.

| Constructor / Método | Descripción |
|---|---|
| `Panadero()`, `Panadero(id)` | Constructores. *[añadido]* |
| `pedidos()` | **[original]** Devuelve `List<Pedido>` con todos los pedidos conocidos (memoria + BD); nunca null. Delega en `GestorPedidos.obtenerTodos`. |
| `detDetallesPedido(referencia)` | **[original]** Devuelve el `Pedido` con esa referencia o `null`. Delega en `GestorPedidos.consultarEstado`. |
| `getId/setId` | Acceso a `id`. *[añadido]* |

**Relaciones:** superclase de `Obrador`, `Dependiente`, `Propietario`. Usa `GestorPedidos`.

### `Obrador extends Panadero`
Prepara los pedidos en obrador (horno/cocción).

**Campos:** `zonaTrabajo` + heredados.

| Constructor / Método | Descripción |
|---|---|
| `Obrador()`, `Obrador(zonaTrabajo)` | Constructores. *[añadido]* |
| `obtenerPedidosPreparar()` | **[original]** `List<Pedido>` con pedidos `recibido` + `confirmado` pendientes de preparar. |
| `preparacion(pedido)` | **[original]** Pasa un pedido a `enPreparacion`. Un pedido `recibido` se confirma implícitamente antes. `null` o pedidos en otro estado no se modifican. |
| `getZonaTrabajo/setZonaTrabajo` | Acceso a `zonaTrabajo`. *[añadido]* |

**Relaciones:** usa `GestorPedidos` + `Pedido`. Instanciado por `GestorUsuario` cuando `rol=obrador`. Menú **Obrador**. La operación `preparacion` sincroniza el estado en BD vía `Pedido.cambiarEstado`.

### `Dependiente extends Panadero`
Empleado que gestiona estados, envío, cancelación y rechazo.

**Campos:** `turno` + heredados.

| Constructor / Método | Descripción |
|---|---|
| `Dependiente()`, `Dependiente(turno)` | Constructores. *[añadido]* |
| `actualizarEstado(pedido, estado)` | **[original]** `pedido.cambiarEstado(estado)` si la transición es válida; `null` se ignora. |
| `cancelarPedido(pedido)` | **[original]** Pasa el pedido a `cancelado` si la transición es válida. |
| `rechazarPedido(pedido)` | **[original]** Pasa el pedido a `rechazado` si la transición es válida. |
| `getTurno/setTurno` | Acceso a `turno`. *[añadido]* |

**Relaciones:** instanciado por `GestorUsuario` cuando `rol=dependiente`. Menú **Dependiente**. El envío (`listo → enviado`) en el menú usa `Presentación.IUEnviarPedido` + `GestorPedidos.enviarPedido`.

### `Propietario extends Panadero`
Dueño de la panadería; supervisión.

**Campos:** `fechaCreacion` + heredados.

| Constructor / Método | Descripción |
|---|---|
| `Propietario()`, `Propietario(fechaCreacion)` | Constructores. *[añadido]* |
| `consultarActividad()` | **[original]** `List<Pedido>` con todos los pedidos registrados; nunca null. |
| `getFechaCreacion/setFechaCreacion` | Acceso a `fechaCreacion`. *[añadido]* |

**Relaciones:** instanciado por `GestorUsuario` cuando `rol=propietario`. Menú **Propietario** (consultar actividad + ver listos + ver pedidos + detalle).

### `Cliente`
Cliente de la panadería. **No hereda de `Usuario`.**

**Campos:** `nombre`, `teléfono`, `email`, `lugarEntrega`.

| Constructor / Método | Descripción |
|---|---|
| `Cliente()`, `Cliente(nombre, teléfono, email, lugarEntrega)` | Constructores. *[añadido]* |
| `consultarEstado(referencia)` | **[original]** Devuelve el `EstadoPedido` del pedido con esa referencia, o `null` si no existe / referencia vacía. Delega en `GestorPedidos`. |
| getters/setters (`nombre`, `teléfono`, `email`, `lugarEntrega`, + alias sin acento `getTelefono/setTelefono`, `getTeléfono/setTeléfono`) | *[añadido]* |

**Relaciones:** usa `GestorPedidos`. En el menú, los usuarios autenticados con **rol `cliente`** realizan el pedido; el rol `cliente` es un rol de `Usuario`, no un objeto `Cliente`. Los datos de contacto del pedido se pasan en `DatosEncargo`. (No hay cuenta automática `Cliente`.)

### `GestorUsuario`
Gestor de cuentas y autenticación. Servicio sin estado por instancia; el registro en memoria es **compartido (`static`)**. Los helpers de rol (`rolDe`, `esRol`, `rolRegistroPermitido`, constantes `ROL_*`, `ROLES_REGISTRO`) son `static`. Se instancia libremente.

**Registro:** `private static Map<String,Usuario> USUARIOS`.

**Constantes** *[añadido]*: `ROL_USUARIO`, `ROL_PANADERO`, `ROL_OBRADOR`, `ROL_DEPENDIENTE`, `ROL_PROPIETARIO`, `ROL_CLIENTE`, `ROLES_REGISTRO` (= `panadero, obrador, dependiente, propietario, cliente`; **no incluye `usuario`**).

| Método | Descripción |
|---|---|
| `autenticarse(login, contraseña)` | **[original]** Devuelve `Usuario` autenticado o `null`. Requiere login no vacío + contraseña no null. Busca primero en memoria; luego en tabla `usuario`. La contraseña en BD se compara con la columna `pass`. **Construye el subtipo según `rol`**: `obrador→Obrador`, `dependiente→Dependiente`, `propietario→Propietario`, `panadero→Panadero`, resto→`Usuario`. Si la BD no está disponible, no falla. |
| `registrarUsuario(usuario)` | *[añadido]* Registra en memoria + `INSERT ... ON DUPLICATE KEY UPDATE` en `usuario`. Requiere `login` no vacío. |
| `eliminarUsuario(login)` | *[añadido]* Elimina de memoria + `DELETE FROM usuario WHERE login=...`. `true` si se eliminó; null/vacío/inexistente→`false`. |
| `rolDe(usuario)` | *[añadido]* Rol normalizado; el **tipo concreto** (`Obrador`/`Dependiente`/`Propietario`/`Panadero`) prevalece. |
| `esRol(usuario, rol)`, `rolRegistroPermitido(rol)` | *[añadido]* Comprobaciones de rol (case-insensitive). `rolRegistroPermitido` solo admite `ROLES_REGISTRO`. |
| `limpiar()` | *[añadido]* Vacía el registro en memoria. |

**Relaciones:** usa `Persistencia.AgenteBD`; produce `Usuario` y subtipos. Usado por `Usuario.autenticarse`, `RepartoPanadero`, `Presentación`. Persiste en tabla `usuario`.

### `Pedido`
Un encargo de panadería. Unidad central del dominio.

**Campos:** `referencia`, `fechaSol`, `fechaEntrega`, `lugarEntrega`, `alergenos`, `notas`, `estado`, `detalles` (`List<DetallesPedido>` *[añadido]*).

**Constructores:** `Pedido()` (`estado=recibido`, `fechaSol=now`, `detalles=[]`); `Pedido(referencia, fechaSol, fechaEntrega, lugarEntrega, alergenos, notas, estado)` *[añadido]*.

| Método original | Descripción |
|---|---|
| `generearReferencia()` | **[original]** *(nombre original, con errata)* Genera una referencia única `PED-yyyymmdd-XXXXXXXX`, la **asigna** a `referencia` y la devuelve; nunca null/vacía. |
| `validarPedido(EstadoPedido nuevoEstado)` | **[original]** `true` si la transición `estado actual → nuevoEstado` es válida. `null`→false; auto-transición→false; estados finales no tienen salida. |
| `cambiarEstado(EstadoPedido nuevoEstado)` | **[original]** Si `validarPedido` es `true`, asigna `estado=nuevoEstado` y sincroniza con BD. Si no, **no cambia nada** (no lanza). |

**Máquina de estados** (`EstadoPedido`), `actual` = `estado` (o `recibido` si null):

| actual | destinos válidos |
|---|---|
| `recibido` | `confirmado`, `rechazado`, `cancelado` |
| `confirmado` | `enPreparacion`, `rechazado`, `cancelado` |
| `enPreparacion` | `listo`, `cancelado` |
| `listo` | `enviado`, `entregado`, `cancelado` |
| `enviado` | `entregado`, `cancelado` |
| `entregado`, `cancelado`, `rechazado` | *(ninguno; estados finales)* |
- `cancelado` permitido desde **cualquier** estado no final.

**Acceso a propiedades** *[añadido]*: getters/setters de todos los campos; `getDetalles()`; `addDetalle(DetallesPedido)`; `toString`. `setEstado` es acceso directo (no pasa por `validarPedido`); el flujo normal usa `cambiarEstado`.

**Relaciones:** contenido por `GestorPedidos`. Contiene `List<DetallesPedido>`. `EstadoPedido`. Estado sincronizado en tabla `pedido`. `cambiarEstado` es llamado por `Dependiente`, `Obrador`, `GestorPedidos`. `fechaSol/fechaEntrega` `java.util.Date`. `Pedido` (no-arg) no requiere `referencia`; `GestorPedidos` la genera al crear.

### `EstadoPedido`
Enumeración con los estados del ciclo de vida. Valores originales + `rechazado`, `enviado`:

```
recibido, confirmado, enPreparacion, listo, entregado, cancelado, rechazado, enviado
```
(Semántica: `recibido→confirmado→enPreparacion→listo→enviado→entregado`; `cancelado`, `rechazado`, `entregado` terminales.) `values()`, `valueOf(name)` estándar. Usado por `Pedido`, `GestorPedidos`, `Dependiente`, `Cliente`, `RepartoPanadero` (menú de estados).

### `DetallesPedido`
Línea de detalle de un pedido.

**Campos:** `cantidad`, `observaciones`, `producto` *[añadido]* (`Producto`).

**Constructores:** `DetallesPedido()` (`cantidad=1`); `DetallesPedido(cantidad, observaciones)` *[original params]*; `DetallesPedido(producto, cantidad, observaciones)` *[añadido]*.

**Métodos** *[añadido; el esqueleto no tenía métodos]*: `getCantidad/setCantidad`, `getObservaciones/setObservaciones`, `getProducto/setProducto`.

**Relaciones:** elementos de `Pedido.detalles`. `producto` referencia a `Producto`. Persiste en tabla `detalle_pedido`. Construido por `Presentación.IURealizarPedido.agregarSeleccion`.

### `Producto`
Producto del catálogo de la panadería.

**Campos:** `id`, `nombre`, `descripcion`, `disponibilidad`.

**Constructores:** `Producto()`; `Producto(id, nombre, descripcion, disponibilidad)` *[añadido]*.

| Método | Descripción |
|---|---|
| `getProducto()` | **[original]** Devuelve `nombre`; si no tiene, `id`; si tampoco, `""`. |
| `getId/setId`, `getNombre/setNombre`, `getDescripcion/setDescripcion`, `isDisponibilidad/setDisponibilidad`, `toString` | *[añadido]* |

**Relaciones:** contenido en `Catalogo`. Referenciado por `DetallesPedido.producto`. Persiste en tabla `producto`. `disponibilidad` indica si está disponible.

### `Catalogo`
Catálogo de productos.

**Campos:** `productos` (`List<Producto>`, memoria de la sesión).

| Método | Descripción |
|---|---|
| `obtenerProductos()` | **[original]** `List<Producto>` (copia; nunca null). **Combina** productos de tabla `producto` + añadidos en memoria, sin duplicar por `id`; los de memoria prevalecen. Si la BD no está disponible, solo memoria. |
| `agregarProducto(producto)` | *[añadido]* Añade a memoria + `INSERT ... ON DUPLICATE KEY UPDATE` en `producto` (si tiene `id`). `null`→false. |
| `limpiar()` | *[añadido]* Vacía memoria. |

**Relaciones:** contiene `Producto`. Usa `AgenteBD`. Usado por `Presentación.IURealizarPedido`. (Tabla `producto`, incl. 8 productos de ejemplo en `sql/repartopanadero.sql`.)

### `DatosEncargo`
Datos de entrada para crear un pedido (formulario de encargo).

**Campos:** `nombre`, `telefono`, `email`, `lugarEntrega`, `fechaEntrega`, `alergenos`, `notas`.

**Constructores:** `DatosEncargo()`; `DatosEncargo(...)` con todos los campos *[añadido]*.

| Método | Descripción |
|---|---|
| `validarEncargo()` | **[original]** `true` si: `nombre` no vacío; **al menos un contacto** (`telefono` o `email`); `lugarEntrega` no vacío; `fechaEntrega != null`; **si `email` informado, formato válido**. `alergenos`/`notas` opcionales. |
- `emailValido(...)` *[privado]*: un `@`, dominio con `.`, sin espacios, extremos correctos.

**Relaciones:** entrada de `GestorPedidos.crearPedido`. Construido por `Presentación.IURealizarPedido`. **No** contiene productos; los productos del pedido van aparte en `List<DetallesPedido>`. Distinta de `Pedido` (ésta valida el *encargo*, `Pedido.validarPedido` valida *transiciones*).

### `GestorPedidos`
Gestor central de pedidos; controla creación y ciclo de vida. Fachada sobre el registro + persistencia.

**Registro:** `private static Map<String,Pedido> PEDIDOS` (memoria compartida entre instancias); `FECHA_BD`. **Persistencia best-effort** en BD; respaldo en memoria.

| Método original | Descripción |
|---|---|
| `crearPedido(DatosEncargo datos)` | **[original]** Si `datos.validarEncargo()`, crea `Pedido` `recibido`, `fechaSol=now`, copia `fechaEntrega/lugarEntrega/alergenos/notas`, genera `referencia`, registra, persiste. Devuelve la **referencia**; `null` si datos inválidos. |
| `crearPedido(DatosEncargo datos, List<DetallesPedido> detalles)` | *[añadido]* Igual + adjunta líneas de detalle + persiste `detalle_pedido`. |
| `consultarEstado(referencia)` | **[original]** `Pedido` por referencia; memoria → BD read-through; `null` si no existe / referencia vacía. (Conserva el nombre `consultarEstado` aunque devuelve el pedido.) |
| `cambiarEstado(referencia, nuevoEstado, usuario)` | **[original]** `true` si encuentra el pedido y la transición es válida y la aplica. `usuario` aceptado (null-safe); referencia inexistente / transición no válida → `false`. |
| `obtenerPedidosListos()` | **[original]** `List<Pedido>` en estado `listo`. |
| `enviarPedido(referencia, usuario)` | **[original]** `cambiarEstado(referencia, enviado, usuario)`; `listo→enviado`. |

**[añadido]**: `obtenerTodos`, `obtenerPedidosPorEstado(estado)`, `registrarPedido`, `limpiar` (memoria + BD). Las listas combinan BD + memoria deduplicando por referencia; la memoria prevalece.

**Relaciones:** crea y guarda `Pedido`. Recibe `DatosEncargo`. `DetallesPedido`. `EstadoPedido`. `Usuario`. Usa `Persistencia.AgenteBD`. Usado por `Cliente`, `Panadero`, `Obrador`, `Dependiente`, `Propietario`, `Presentación`, `RepartoPanadero`. Tablas `pedido`, `detalle_pedido`.

### `RepartoPanadero`
Clase principal con `public static void main(String[] args)`. **Menú de consola funcional.** Entrada `Scanner(System.in, UTF-8)`.

#### Control de acceso
**No se puede hacer ninguna tarea sin autenticarse.** Menú *no autenticado*:
```
1. Autenticarse           → login + contraseña (no se ve lo que se escribe)
2. Registrar usuario      → login + contraseña (oculta) + rol
0. Salir
```
- **Autenticarse**: `GestorUsuario.autenticarse`. 
- **Registrar usuario** *(opción recuperada; el rol `usuario` no se puede elegir)*: roles permitidos `panadero | obrador | dependiente | propietario | cliente`. Rol `usuario`, roles inventados, `null`/vacío → rechazado. `GestorUsuario.rolRegistroPermitido`. Registro persistido en `usuario`.
- **Contraseña no se ve al escribir**: `leerContraseña` usa `java.io.Console.readPassword` en terminal interactivo; si no hay consola (IDE/entrada redirigida) lee una línea (no hay eco que ocultar); **nunca se imprime**. Se aplica a *autenticarse* y a *registrarse*.

#### Menús por tipo de usuario
Común a todos los usuarios autenticados: `cerrar` Cerrar sesión · `eliminar` Eliminar cuenta · `0` Salir.

**Cliente** (rol `cliente`)
```
1. Ver catálogo                 → IURealizarPedido.mostrarCatalogo
2. Realizar pedido              → IURealizarPedido + GestorPedidos.crearPedido(datos, detalles)
3. Consultar estado de un pedido
```
**Panadero** (rol `panadero`)
```
1. Ver mis pedidos              → Panadero.pedidos
2. Ver detalle de un pedido     → Panadero.detDetallesPedido
```
**Obrador** (rol `obrador`; incluye Panadero)
```
1. Ver mis pedidos
2. Ver detalle de un pedido
3. Ver pedidos a preparar       → Obrador.obtenerPedidosPreparar
4. Preparar pedido              → Obrador.preparacion
```
**Dependiente** (rol `dependiente`; incluye Panadero; `IUEnviarPedido`)
```
1. Ver pedidos
2. Ver detalle de un pedido
3. Ver pedidos listos para enviar  → IUEnviarPedido.mostrarPedidoListo
4. Actualizar estado de un pedido  → Dependiente.actualizarEstado (lista EstadoPedido)
5. Enviar pedido                    → IUEnviarPedido.enviarPedido (listo→enviado)
6. Cancelar pedido                  → Dependiente.cancelarPedido
7. Rechazar pedido                  → Dependiente.rechazarPedido
8. Marcar pedido como entregado     → GestorPedidos.cambiarEstado(...,entregado,...)
```
**Propietario** (rol `propietario`; incluye Panadero)
```
1. Consultar actividad (todos los pedidos)  → Propietario.consultarActividad
2. Ver mis pedidos
3. Ver detalle de un pedido
4. Ver pedidos listos para enviar
```
**Usuario base** sin rol válido: acceso + `cerrar` + `eliminar` + `0`; sin tareas.

#### Realizar pedido (flujo `Cliente`, reutiliza `Presentación.IURealizarPedido`)
1. `mostrarCatalogo`. 
2. Bucle: id de producto (`Catalogo`, comparación case-insensitive; vacío termina) + `cantidad [1]` + `observaciones`. Producto inexistente se rechaza. 
3. `DatosEncargo`: `nombre`, `telefono`, `email`, `lugarEntrega`, `fechaEntrega` (`yyyy-MM-dd` o `yyyy-MM-dd HH:mm`; vacío→null; inválida→aviso+null), `alergenos`, `notas`. 
4. `procesarPedidoConReferencia(datos)`. Si `validarEncargo`, crea pedido + detalles; imprime `referencia`.

#### Eliminar cuenta
Opción `eliminar` (autenticado): pide confirmación `s/n`. Si `s`, `GestorUsuario.eliminarUsuario(usuarioActual.getLogin())` borra cuenta (memoria + `usuario`); `usuarioActual=null`; vuelve al menú de acceso. Cancelar no hace nada.

#### `cerrar` / `0`
`cerrar`: `usuarioActual=null`, `IUEnviarPedido.setUsuario(null)`, `usuarioActual` vuelve a menú acceso. `0`/`salir`: termina (`Hasta pronto.`); `desconectar()` `AgenteBD`. Fin de entrada (EOF) termina. Entrada/salida toleran `null`. Errores por acción se capturan e imprimen sin romper el menú.

**Métodos privados** *[no API pública]*: `menu`, `despachar`, `tareas{Cliente,Panadero,Obrador,Dependiente,Propietario}`, `imprimirMenuAcceso`, `imprimirMenuUsuario`, `tituloRol`, `autenticarse`, `registrarUsuario`, `eliminarCuenta`, `realizarPedido`, `consultarEstado`, `verDetallePedido`, `prepararPedido`, `actualizarEstado`, `cambiarEstadoSimple`, `listarPedidos(...)`, `imprimirPedido`, `buscarProducto`, `parseEstado`, `safe`, `leerLinea`, `leerContraseña`, `leerEntero`, `leerFecha`.

---

## 3. Paquete `Persistencia`

### `AgenteBD`
Agente de acceso a base de datos **singleton** sobre JDBC. (El esqueleto original no compilaba: `AgenteDB`, `Agente`, `string`, `nsert`; **sintaxis corregida**; nombres conservados.)

**Campos:** `private static AgenteBD mInstancia`; `protected static Connection mBD`. Internos: `mBD`, `DRIVER_PRINCIPAL=com.mysql.cj.jdbc.Driver`, `DRIVER_RESPALDO=com.mysql.jdbc.Driver`, `URL_DEFECTO=jdbc:mysql://localhost:3306/uclm`, `USUARIO_DEFECTO=root`, `CLAVE_DEFECTO=1234`.

**Configuración** (propiedades de sistema, con valores por defecto):
- URL: `repartopanadero.db.url` o `db.url`. 
- Usuario: `repartopanadero.db.user` o `db.user`. 
- Contraseña: `repartopanadero.db.password`, `db.password`, `repartopanadero.db.clave`, `db.clave`.

**Constructores:** `AgenteBD()`.

| Método original | Descripción |
|---|---|
| `Agente()` | **[original]** Punto de entrada histórico; abre conexión (`conectar`). |
| `getAgenteBD()` | **[original]** Devuelve la instancia singleton (creándola); `conectar`. `synchronized`. |
| `insert(String SQL)` | **[original]** `executeUpdate`; filas afectadas; `-1` si error; `null`→-1. |
| `nsert(String SQL)` | **[original]** *(nombre conservado; probable errata por `select`)* `executeQuery`. `Vector<Object>`; cada fila es `Vector<Object>` con valores de columnas (`getObject`); vacío si no hay resultados o error. |
| `select(String SQL)` | *[añadido]* Alias de `nsert`. |
| `update(String SQL)` | **[original]** `executeUpdate`; `-1` si error. |
| `delete(String SQL)` | **[original]** `executeUpdate`; `-1` si error. |
| `conectar()` | **[original]** Abre `mBD` si no abierta; carga driver; **no lanza**; `mBD=null` si falla. |
| `desconectar()` | *[añadido]* Cierra `mBD`. |

**Notas:** cada `insert/update/delete/nsert/select` abre y cierra su **propia conexión** local (no exige `conectar` previo); `mBD` disponible para uso manual. `Class.forName` por reflexión; **no se requiere dependencia en tiempo de compilación**. **No se lanzan excepciones comprobadas**. Connector/J 8.0.26 incluido en `lib/`, cableado en `nbproject/project.properties` (`javac.classpath`); NetBeans `ant jar` lo copia a `dist/lib`; la clase se empaqueta en `dist/RepartoPanadero.jar` referenciando `lib/mysql-connector-java-8.0.26.jar`. 

**Relaciones:** usado por `GestorUsuario`, `GestorPedidos`, `Pedido`, `Catalogo`. SQL escapado con `''`. Fechas en `yyyy-MM-dd HH:mm:ss`. 

---

## 4. Paquete `Presentación`

### `IURealizarPedido`
Interfaz de usuario (consola) para **realizar un pedido**. (Paquete `Presentación`.)

**Campos:** `datosEncargo`, `catalogo`, `gestorPedidos`, `seleccion` (`List<DetallesPedido>`).

| Método original | Descripción |
|---|---|
| `mostrarCatalogo()` | **[original]** Imprime productos (`Catalogo.obtenerProductos`); id, nombre, no disponible, descripción. |
| `seleccionarProductos()` | **[original]** Instrucción para seleccionar productos. |
| `introducirDatos(DatosEncargo datos)` | **[original]** Guarda `datosEncargo`. |
| `procesarPedido(DatosEncargo datos)` | **[original]** Valida `datos.validarEncargo`; `GestorPedidos.crearPedido(datos, seleccion)`; `mostraResultador`. Datos inválidos → mensaje. (Incluye la selección actual; `null`→error.) |
| `mostraResultador(String mensaje)` | **[original]** *(nombre conservado, errata)* Imprime mensaje (vacío si `null`). |
- *[añadido]* `agregarSeleccion(producto, cantidad, observaciones)`, `getSeleccion`, `limpiarSeleccion`, `procesarPedidoConReferencia(datos)` (como `procesarPedido` pero **devuelve `referencia`** o null), `getDatosEncargo`, `getCatalogo`, `getGestorPedidos`.

**Relaciones:** usa `Catalogo`, `GestorPedidos`, `DatosEncargo`, `Producto`, `DetallesPedido`. Invocada por `RepartoPanadero` (menú Cliente).

### `IUEnviarPedido`
Interfaz de usuario (consola) para **enviar pedidos listos**. (`GestorPedidos`, `Pedido`, `EstadoPedido`.)

**Campos:** `referencia`, `usuario`, `gestorPedidos`.

| Método original | Descripción |
|---|---|
| `mostrarPedidoListo()` | **[original]** Imprime pedidos `listo` (`GestorPedidos.obtenerPedidosListos`); referencia + lugar. |
| `seleccionarPedido(String referencia)` | **[original]** Guarda `referencia`. |
| `enviarPedido(String referencia)` | **[original]** Guarda referencia; `GestorPedidos.enviarPedido(referencia, usuario)` (`listo→enviado`); `mostrarResultado`. |
| `mostrarResultado(String mensaje)` | **[original]** Imprime mensaje. |
- *[añadido]* `getReferencia`, `getUsuario`, `setUsuario`. 

**Relaciones:** usa `GestorPedidos` + `Usuario`. Invocada por `RepartoPanadero` (menú Dependiente). `usuario` se pasa a `GestorPedidos` (null-safe).

---

## 5. Persistencia en base de datos

Base **MySQL `uclm`**, `utf8mb4`. Conexión `jdbc:mysql://localhost:3306/uclm`, `root`, contraseña `1234` (configurable, ver `AgenteBD`). Esquema reproducible: **`sql/repartopanadero.sql`**.

### Tablas (`CREATE TABLE` + qué clase las usa + qué persiste)

| Tabla | Columnas | Clase(s) | Uso |
|---|---|---|---|
| `usuario` *(ya existía; + `rol` añadida)* | `login` PK(30); `pass`(30); `rol`(30) | `GestorUsuario`, `Usuario`, `RepartoPanadero` | Cuentas + rol. `GestorUsuario.autenticarse` `SELECT login,pass,rol`; `registrarUsuario` inserta; `eliminarUsuario` borra. `pass` = contraseña (`contraseña` en `Usuario`). Rol `usuario` existe pero **no se puede registrar desde el menú**. |
| `cliente` | `id` PK auto; `nombre`(100); `telefono`(30); `email`(100); `lugarEntrega`(200) | `Cliente` (dominio; no persiste automáticamente) | Tabla disponible para datos de contacto de cliente. Los datos de entrega del pedido se guardan *también* en `pedido` (`cliente`,`telefono`,`email`,`lugarEntrega`). |
| `producto` | `id` PK(30); `nombre`(100); `descripcion`(255); `disponibilidad` bool | `Producto`, `Catalogo` | Catálogo. `Catalogo.obtenerProductos` `SELECT id,nombre,descripcion,disponibilidad`; `agregarProducto` inserta. `detalle_pedido.producto` FK→`producto.id`. **8 productos de ejemplo**. |
| `pedido` | `referencia` PK(40); `fechaSol` DATETIME; `fechaEntrega` DATETIME; `lugarEntrega`(200); `alergenos`(255); `notas`(255); `estado`(20); `cliente`(100); `telefono`(30); `email`(100) | `Pedido`, `GestorPedidos` | Pedidos. `GestorPedidos.crearPedido` `INSERT`; `Pedido.cambiarEstado` `UPDATE pedido SET estado`; consultas por referencia / `estado`. `estado` ∈ `EstadoPedido`. Datos de contacto procedentes de `DatosEncargo`. `fechaSol=now`. |
| `detalle_pedido` | `id` PK auto; `referencia` FK→`pedido` (CASCADE); `producto` FK→`producto` (SET NULL); `cantidad` int=1; `observaciones`(255) | `DetallesPedido`, `GestorPedidos`, `Pedido` | Líneas. `crearPedido(...,detalles)` `INSERT`. `producto` = `Producto.id`. Lectura `SELECT producto,cantidad,observaciones`. |

**Productos de ejemplo:** `PAN-BARRA`, `PAN-MOLDE`, `PAN-INTEGRAL`, `CROISSANT`, `MAGDALENA`, `BOLLERIA`, `ENSAYMADA`, `TARTA` (`ON DUPLICATE KEY UPDATE`).

### Fallback en memoria
Si no hay BD, sin driver JDBC, sin conexión, sin tablas o error SQL, **nada lanza**: `GestorPedidos` usa el `Map PEDIDOS`, `Catalogo` usa su lista, `GestorUsuario` usa `USUARIOS`. `AgenteBD` devuelve `-1` / vector vacío. Aplica `catch (Throwable)` / `catch (SQLException)`. Si la columna `rol` no existe, `GestorUsuario` reintenta `SELECT login,pass`.

### Conciliación memoria + BD
- `GestorPedidos.consultarEstado`: memoria → BD → null. `obtenerTodos` / `obtenerPedidosPorEstado` / `obtenerPedidosListos`: unión BD + memoria, deduplicada por referencia; memoria prevalece. Escrituras van a ambos (memoria siempre; BD best-effort). `limpiar` vacía ambos.
- `Catalogo.obtenerProductos`: unión BD + memoria, deduplicada por `id`; memoria prevalece. 
- `GestorUsuario`: memoria primero; BD si no está en memoria; si la cuenta existe en memoria, no se consulta BD. Registro/eliminación escriben ambos.

---

## 6. Relaciones (resumen)

- **Herencia**: `Panadero extends Usuario`; `Obrador extends Panadero`; `Dependiente extends Panadero`; `Propietario extends Panadero`. `Cliente` independiente. `EstadoPedido` enum. `AgenteBD`, `Gestor*`, `Catalogo`, `Pedido`, `Producto`, `DatosEncargo`, `DetallesPedido`, `RepartoPanadero`, `IU*` resto sin herencia (`extends Object`).
- **Rol ↔ tipo**: `GestorUsuario` mapea `rol`→subtipo; el menú enruta por `rolDe`. Roles de `Usuario`, no de `Cliente`.
- **Composición / agregación**: `Pedido` *contiene* `List<DetallesPedido>`; `DetallesPedido` *referencia* `Producto`; `Catalogo` *contiene* `List<Producto>`; `GestorPedidos` *registra* `Pedido`; `GestorUsuario` *registra* `Usuario`.
- **Dependencia**: 
  - `GestorPedidos → DatosEncargo` (entrada), `→ EstadoPedido`, `→ Usuario`, `→ AgenteBD`, `→ Pedido`, `→ DetallesPedido`. 
  - `Pedido → EstadoPedido`, `→ DetallesPedido`, `→ AgenteBD`. 
  - `Cliente/Panadero/Obrador/Dependiente/Propietario → GestorPedidos`. `Dependiente → Pedido + EstadoPedido`. `Obrador → Pedido`. 
  - `Usuario.autenticarse → GestorUsuario`. 
  - `Catalogo → AgenteBD`. `GestorUsuario → AgenteBD`. 
  - `Presentación.IURealizarPedido → Catalogo + GestorPedidos + DatosEncargo + Producto + DetallesPedido`. 
  - `Presentación.IUEnviarPedido → GestorPedidos + Usuario`. 
  - `RepartoPanadero → GestorPedidos + GestorUsuario + Catalogo + Pedido + Producto + DetallesPedido + DatosEncargo + EstadoPedido + Usuario + (Panadero/Obrador/Dependiente/Propietario + roles) + IURealizarPedido + IUEnviarPedido + AgenteBD`.
- **Nombres originales preservados** (incl. erratas): `generearReferencia`, `validarPedido`, `cambiarEstado`, `detDetallesPedido`, `mostraResultador`, `nsert`, `Agente`, `teléfono`, `contraseña`, paquete `Presentación`. `Catalogo`, `Cliente`, `DatosEncargo`, `Dependiente`, `DetallesPedido`, `EstadoPedido`, `GestorPedidos`, `GestorUsuario`, `Obrador`, `Panadero`, `Pedido`, `Producto`, `Propietario`, `RepartoPanadero`, `Usuario`, `AgenteBD`, `IURealizarPedido`, `IUEnviarPedido`. `DetallesPedido` recibió métodos nuevos (no tenía); conserva sus campos. 

---

## 7. Ejecución

```bash
# (opcional) aplicar esquema + datos iniciales
mysql -u root -p uclm < sql/repartopanadero.sql      # contraseña por defecto 1234

ant clean jar
java -jar dist/RepartoPanadero.jar
# terminal UTF-8 para acentos:  java -Dstdout.encoding=UTF-8 -jar dist/RepartoPanadero.jar
```

`ant test` sobre `test/`. Construcción verificada (`ant clean jar`, BUILD SUCCESSFUL). Persistencia verificada contra MySQL (`uclm`); sin BD funciona en memoria.

**Sin autenticación no se puede hacer ninguna tarea.** Regístrate (opción 2) con un rol `panadero | obrador | dependiente | propietario | cliente` (no `usuario`), o inserta una cuenta en `usuario`, y **autentícate (opción 1)**. La contraseña no se muestra al escribirla. Puedes **cerrar sesión**, **eliminar cuenta**, o **salir**.
