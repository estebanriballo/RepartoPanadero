# RepartoPanadero — Instalación y pruebas

**Entrega**: Aplicación desarrollada · código fuente · ejecutables · base de datos.
**Descripción**: aplicación de consola Java para la gestión y reparto de pedidos de una panadería.
La documentación detallada de **clases, métodos y relaciones** está en `DOCUMENTACION.md`.

---

## 1. Requisitos

| Requisito | Versión | Notas |
|---|---|---|
| **Java** | **JDK/JRE 26** (mín. 26; proyecto `javac.source/target=26`) | Verificar `java -version`. **Ojo**: en algunos equipos `java` del PATH es Java 8; los lanzadores `ejecutar`/`probar` buscan JDK 26 (`JAVA_HOME`, JDK de NetBeans) y avisan. Para recompilar: `javac`, **Apache Ant 1.10+**. |
| **MySQL Server** | 8.0+ (probado con **MySQL 26.7**) | Puerto `3306`. |
| **Connector/J** | MySQL Connector/J 8.0.26 | **Incluido**: `lib/mysql-connector-java-8.0.26.jar` (también `dist/lib/...`). |
| Codificación | UTF-8 | Consola UTF-8 recomendada (`chcp 65001` en Windows). Los lanzadores ponen `-Dstdout.encoding=UTF-8`. |

No se necesita Maven/Gradle. Proyecto **Apache Ant** (NetBeans J2SE); también abrible en NetBeans.

---

## 2. Contenido de la entrega

```
RepartoPanadero/
├── src/                          Código fuente Java
│   ├── Dominio/                  Lógica de negocio + menú (RepartoPanadero.main)
│   ├── Persistencia/             AgenteBD (JDBC singleton)
│   └── Presentación/             IURealizarPedido, IUEnviarPedido   (tilde en 'Presentación')
├── test/                         Pruebas + entrada scripted (entrada-probar.txt)
├── lib/                          Connector/J (jar JDBC)
│   └── mysql-connector-java-8.0.26.jar
├── dist/                         EJECUTABLES
│   ├── RepartoPanadero.jar       Jar ejecutable (Main-Class: Dominio.RepartoPanadero)
│   └── lib/mysql-connector-java-8.0.26.jar   Driver JDBC (Class-Path del manifest)
├── sql/
│   └── repartopanadero.sql       ESQUEMA + datos iniciales (reproducible, `CREATE TABLE IF NOT EXISTS`)
├── database/
│   └── uclm.sql                  VOLCADO mysqldump completo de la BD inicial (DROP + CREATE + INSERT; 8 productos)
├── ejecutar.bat / ejecutar.sh    Lanzadores (Windows / Linux-macOS)
├── probar.bat   / probar.sh      Prueba scripted del menú (smoke test)
├── build.xml, manifest.mf, nbproject/   Proyecto Ant/NetBeans
├── DOCUMENTACION.md              Clases, métodos, relaciones, menú, persistencia
└── INSTALACION.md                (este fichero)
```

---

## 3. Instalación

### 3.1 Base de datos

1. **Arrancar MySQL**. Credenciales **por defecto** (cambiables, ver §3.2):
   - URL `jdbc:mysql://localhost:3306/uclm`
   - usuario `root`
   - contraseña `1234`
   - base `uclm`, `utf8mb4`.

2. **Crear la base** (si no existe):
   ```sql
   CREATE DATABASE IF NOT EXISTS uclm
     CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
   ```bash
   mysql -u root -p            # introducir contraseña del servidor
   ```

3. **Cargar la base**. Elige **una** opción:

   **A) Esquema + datos iniciales** (reproducible; no borra tablas no creadas, no limpia datos previos):
   ```bash
   mysql -u root -p uclm < sql/repartopanadero.sql
   ```
   Windows PowerShell (no usar `<`; usar `cmd` o `mysql ... -e`):
   ```powershell
   cmd /c "mysql -u root -p uclm < sql/repartopanadero.sql"
   ```

   **B) Volcado completo** (`mysqldump`; incluye `DROP TABLE`, `CREATE TABLE`, `INSERT`; **borra/recrea** las tablas `usuario`, `cliente`, `producto`, `pedido`, `detalle_pedido`; `producto` con 8 ejemplos; resto vacío):
   ```bash
   mysql -u root -p uclm < database/uclm.sql
   ```

   Verificar:
   ```sql
   USE uclm; SHOW TABLES; SELECT * FROM producto; DESCRIBE usuario;
   ```

   **Tablas**: `usuario(login, pass, rol)`, `cliente`, `producto`, `pedido`, `detalle_pedido`.
   Si la base `uclm` ya existe con una versión anterior de `usuario`, añadir el rol:
   ```sql
   ALTER TABLE usuario ADD COLUMN rol varchar(30) DEFAULT NULL;
   ```

### 3.2 Configuración de conexión (opcional)

Sin nada, se usa `root` / `1234` en `localhost:3306/uclm`. **Propiedades de sistema** Java (`-D...`):

| Propiedad | Alternativa | Defecto |
|---|---|---|
| `repartopanadero.db.url` | `db.url` | `jdbc:mysql://localhost:3306/uclm` |
| `repartopanadero.db.user` | `db.user` | `root` |
| `repartopanadero.db.password` | `db.password`, `repartopanadero.db.clave`, `db.clave` | `1234` |

Ejemplo:
```bash
java -Drepartopanadero.db.url=jdbc:mysql://localhost:3306/uclm \
     -Drepartopanadero.db.user=root -Drepartopanadero.db.password=SECRETO \
     -jar dist/RepartoPanadero.jar
```
(Edítese el lanzador para añadir estos `-D`.)

**Si la BD no está disponible**, la aplicación **no falla**: funciona en memoria (pedidos/productos/cuentas de la sesión) con `AgenteBD` devolviendo vacío / `-1`. Requiere que el driver Connector/J esté en el *classpath* (`dist/lib`) y MySQL accesible para persistencia.

### 3.3 (Solo para recompilar) Construir

Desde la raíz del proyecto:

```bash
ant clean jar
```
- Compila `src/` a `build/classes`, crea `dist/RepartoPanadero.jar` + `dist/lib/`.
- `javac.classpath=lib/mysql-connector-java-8.0.26.jar` (Connector/J incluido).
- O abrir en **NetBeans** y *Clean and Build*.

---

## 4. Ejecución

### Con los ejecutables ya compilados (`dist/`)

**Windows:** doble clic `ejecutar.bat`, o
```bat
ejecutar.bat
```
**Linux/macOS:**
```bash
chmod +x ejecutar.sh probar.sh
./ejecutar.sh
```
**Directo con Java** (desde la raíz; `lib/` va *junto al jar* en `dist/lib`, y el manifest referencia `lib/...`):
```bash
java -Dstdout.encoding=UTF-8 -jar dist/RepartoPanadero.jar
```
Terminal UTF-8 recomendado para acentos. `Ctrl+C` / `0` / `salir` / EOF termina; `0`. 

### Uso rápido

1. **No se puede hacer ninguna tarea sin autenticarse.**
   - Menú inicial: `1` Autenticarse · `2` Registrar usuario · `0` Salir.
   - **Registrarse**: login + contraseña (**no se ve al escribir**) + rol. Roles permitidos:
     `panadero`, `obrador`, `dependiente`, `propietario`, `cliente`. **No `usuario`.**
   - O insertar una cuenta de prueba:
     ```sql
     USE uclm;
     INSERT INTO usuario(login,pass,rol) VALUES('maria','clave123','cliente')
       ON DUPLICATE KEY UPDATE pass='clave123', rol='cliente';
     -- roles: panadero | obrador | dependiente | propietario | cliente
     ```
   - **Autenticarse**: `1`, login, contraseña. La contraseña **no se muestra** (`Console.readPassword`).
2. **Menús por tipo de usuario** (+ `cerrar`, `eliminar`, `0`):
   - **Cliente**: ver catálogo · realizar pedido · consultar estado.
   - **Panadero**: ver pedidos · ver detalle.
   - **Obrador**: + ver pedidos a preparar · preparar.
   - **Dependiente**: + ver listos · actualizar estado · enviar · cancelar · rechazar · entregar.
   - **Propietario**: + consultar actividad · ver listos.
3. **Realizar pedido (Cliente)**: ver catálogo → añadir productos (`id`, `cantidad`, `observaciones`; vacío termina) → datos del encargo (`nombre`, `teléfono`, `email`, `lugarEntrega`, `fechaEntrega` `yyyy-MM-dd [HH:mm]`, `alergenos`, `notas`). `DatosEncargo.validarEncargo`. Devuelve **referencia** `PED-...`. Requisitos: nombre; al menos teléfono **o** email; lugar; fecha; email con formato si se informa.
4. **Ciclo de pedido**: `recibido → confirmado → enPreparacion → listo → enviado → entregado`; `cancelado` (desde no final); `rechazado` (desde `recibido`/`confirmado`); `entregado`/`cancelado`/`rechazado` finales. **Dependiente** actualiza; **Obrador** prepara; **Enviar** `listo→enviado`. Transiciones inválidas no cambian nada.
5. **Eliminar cuenta**: `eliminar` + confirmación `s`. Borra cuenta (memoria + `usuario`); cierra sesión. `cerrar` solo cierra sesión.

---

## 5. Pruebas

### 5.1 Prueba scripted rápida (sin teclear)

Requiere solo la base `uclm` cargada. **Ejecutar:**
```bash
./probar.sh        # Linux/macOS
```
```bat
probar.bat         # Windows
```
Entrada scripted: `test/entrada-probar.txt`. La prueba:
1. **Registra** `maria` / `clave123`, rol `cliente` (si ya existe, reinicia pass+rol). 
2. **Autentica** `maria`. 
3. **Realiza un pedido** `PAN-BARRA x2`. 
4. `cerrar`, `0`. 

Salida esperada: `Usuario 'maria' registrado con rol 'cliente'.`, `Autenticado como maria (cliente).`, `Pedido creado. Referencia: PED-...`. 

**Comprobar BD:**
```sql
USE uclm; SELECT * FROM pedido; SELECT * FROM detalle_pedido;
```
**Limpiar datos de prueba:**
```sql
USE uclm;
DELETE FROM pedido;            -- cascadea detalle_pedido
DELETE FROM usuario WHERE login='maria';
```

### 5.2 Recompilar + probar con Ant

```bash
ant clean jar
ant test          # JUnit en test/ (estructura NetBeans; añadir tests JUnit; test/ incluye la entrada scripted)
```
- `ant test` compila `test/` y ejecuta JUnit; si no hay tests JUnit, pasa sin ejecutar nada. 
- **Prueba scripted** (no JUnit): `probar` (§5.1).
- La **prueba manual** (§4) cubre todos los menús por rol.

**Checklist de pruebas recomendado** (ver `DOCUMENTACION.md` §6 para el mapa):
- [ ] Sin autenticar no se permite ninguna tarea; solo `1`, `2`, `0`.
- [ ] Registro rechaza rol `usuario` y roles no listados; contraseña no se muestra.
- [ ] Login correcto/incorrecto. Login vacío. Contraseña incorrecta.
- [ ] Cliente: catálogo (BD + memoria); realizar pedido válido/inválido; referencia devuelta; `pedido` + `detalle_pedido` en BD; consultar estado.
- [ ] Panadero: listar pedidos; detalle por referencia; referencia inexistente → null.
- [ ] Obrador: `recibido/confirmado`→enPreparacion; no permite saltar estados; pedidos a preparar.
- [ ] Dependiente: confirmado→enPreparacion→listo→enviado→entregado; `listo→entregado`; `cancelado`; `rechazado`; transición inválida no cambia; `listo`; enviar.
- [ ] Propietario: consultar actividad; listos.
- [ ] `EstadoPedido`: transiciones de `Pedido.validarPedido` (tabla en `DOCUMENTACION.md`); estados finales; `null`.
- [ ] `DatosEncargo`: nombre; contacto; lugar; fecha; email válido; opcionales `alergenos`,`notas`.
- [ ] `AgenteBD`: `insert`, `nsert`, `update`, `delete`, `conectar`, `desconectar`, `getAgenteBD`, `Agente`, `select`; `-1` / vacío si error; singleton.
- [ ] `Catalogo`, `Producto`, `DetallesPedido`, `Cliente`, `Usuario`, `DatosEncargo`, `GestorUsuario`, `GestorPedidos`, `RepartoPanadero`, `IURealizarPedido`, `IUEnviarPedido`: todos los métodos.
- [ ] Persistencia: pedidos + líneas + estados + productos + usuarios/roles persisten; read-through tras reiniciar.
- [ ] Fallback en memoria sin BD; sin driver.
- [ ] `eliminar cuenta`, `cerrar sesión`, `salir`, EOF.
- [ ] `sql/repartopanadero.sql` re-aplicable; `database/uclm.sql` restaurable en BD limpia.
- [ ] Recompilar `ant clean jar`; ejecutar `ejecutar` / `java -jar`; `dist/lib` incluido.

### 5.3 Pruebas automatizadas propias

Añadir tests JUnit bajo `test/`, p. ej. `Dominio/PedidoTest.java`:
```java
import Dominio.*; import org.junit.*; import static org.junit.Assert.*;
public class PedidoTest {
    @Test public void transicionValida() {
        Pedido p = new Pedido();                    // estado recibido
        assertTrue(p.validarPedido(EstadoPedido.confirmado));
        assertFalse(p.validarPedido(EstadoPedido.listo));
        p.cambiarEstado(EstadoPedido.confirmado);
        assertEquals(EstadoPedido.confirmado, p.getEstado());
    }
}
```
Usar `GestorPedidos.limpiar()` / `GestorUsuario.limpiar()` y base de datos de test (`-Drepartopanadero.db.url=jdbc:mysql://localhost:3306/uclm_test`) para aislamiento.

---

## 6. Solución de problemas

| Síntoma | Causa / solución |
|---|---|
| `No se reconoce java` / `javac` | Instalar JDK 26; `JAVA_HOME`; PATH. `java -version`. |
| `UnsupportedClassVersionError` (class file version 70.0 vs 52.0, etc.) | `java` del PATH es **Java 8** u otra versión < 26. Los lanzadores `ejecutar`/`probar` intentan localizar JDK 26; si no, apunta `JAVA_HOME` a JDK 26 (p. ej. `C:\Program Files\Apache NetBeans\jdk`) o pon `java` de JDK 26 en el PATH. Comprueba `where java` / `which java` y `java -version`. Recompilar exige `javac` de JDK 26. |
| Al pulsar una tecla la ventana se cierra ("Presione una tecla...") | En Windows `ejecutar.bat` termina con `pause`. Si antes salió un error (p. ej. Java 8, BD, etc.), **lee el mensaje**; `pause` solo mantiene la ventana. Soluciona el error (Java 26, BD) o ejecuta `java -jar ...` en una consola para ver la salida. |
| `Main class not found` | Ejecutar `java -jar dist/RepartoPanadero.jar`; `ant clean jar`. |
| `ClassNotFoundException com.mysql.cj.jdbc.Driver` | `dist/lib/mysql-connector-java-8.0.26.jar` debe estar junto a `dist/RepartoPanadero.jar`; `lib/` incluido; `javac.classpath`. Si no, app funciona en memoria. |
| `Communications link failure` / BD no disponible | Arrancar MySQL; puerto 3306; credenciales (`root`/`1234` o `-Drepartopanadero.db.*`); `uclm` creada + `sql/repartopanadero.sql`. Sin BD, memoria. |
| `Table 'uclm.usuario' doesn't exist` / `Unknown column 'rol'` | `mysql uclm < sql/repartopanadero.sql`; `ALTER TABLE usuario ADD COLUMN rol...`. |
| No puedo registrar rol `usuario` | Correcto: `usuario` no es registrable. Elige `panadero/obrador/dependiente/propietario/cliente`. |
| La contraseña no se ve | Correcto: `Console.readPassword`. |
| Acentos mangled | Consola UTF-8 (`chcp 65001`); `-Dstdout.encoding=UTF-8`; verificar `source.encoding=UTF-8`. |
| No se ha podido enviar/cancelar/... | La transición no es válida en la máquina de estados, o referencia inexistente. Ver estados. |
| `ant test` no encuentra JUnit | Los tests propios necesitan JUnit en classpath; NetBeans lo aporta; test/ inicial no contiene tests JUnit. |

---

## 7. Base de datos (resumen)

- `usuario(login PK, pass, rol)` — cuentas; roles registrables `panadero/obrador/dependiente/propietario/cliente`. 
- `cliente(id, nombre, telefono, email, lugarEntrega)`. 
- `producto(id PK, nombre, descripcion, disponibilidad)` — 8 productos de ejemplo. 
- `pedido(referencia PK, fechaSol, fechaEntrega, lugarEntrega, alergenos, notas, estado, cliente, telefono, email)`. 
- `detalle_pedido(id, referencia FK→pedido ON DELETE CASCADE, producto FK→producto ON DELETE SET NULL, cantidad, observaciones)`. 
- `estado` ∈ `recibido, confirmado, enPreparacion, listo, enviado, entregado, cancelado, rechazado`. 
- Reversible: `sql/repartopanadero.sql`, `database/uclm.sql`. 
- Esquema completo + mapping clase↔tabla en `DOCUMENTACION.md`.
