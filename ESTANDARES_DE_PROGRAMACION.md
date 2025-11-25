# Estándares de Programación – SIGUELO

## 1. Objetivo (del documento)
- Definir reglas claras y uniformes para nombrar, declarar y estructurar el código del proyecto SIGUELO.
- Alinear prácticas de desarrollo para aumentar la legibilidad, reducir errores y facilitar el mantenimiento y la colaboración.
- Establecer convenciones de nomenclatura y formato, incluyendo el tratamiento específico para variables booleanas y arreglos.

Por qué y beneficios:
- Reduce la variabilidad del estilo y acelera las revisiones de código.
- Facilita la incorporación de nuevos desarrolladores y la comprensión transversal del sistema.
- Minimiza errores recurrentes (nombres ambiguos, estructuras inconsistentes, lógica en vistas).

## Alcance
- Aplica a código Java (controladores, servicios, DAOs y modelos) y JSP/JSTL del proyecto.
- Busca homogeneidad, legibilidad y facilidad de mantenimiento.

## Nomenclatura
- Clases: `CamelCase` iniciando en mayúscula (ej. `ControladorRepartidor`).
- Métodos y variables: `camelCase` iniciando en minúscula (ej. `listarRepartidores`).
- Paquetes: minúsculas sin guiones (ej. `Controlador`, `Servicios`, `ModeloDAO`).
- Constantes: `MAYUSCULAS_CON_GUION_BAJO` (ej. `ESTADO_DISPONIBLE`).

## 2. Declaración de variables (en general)
- Usar `camelCase` sin guion bajo para nombres de variables y campos.
- Prefijo obligatorio `es` para variables booleanas (ej. `esRegistrado`, `esValido`).
- Constantes con `MAYUSCULAS_CON_GUION_BAJO` y `final` cuando aplique.
- Nombres descriptivos, asociados al propósito de la variable y su contexto de uso.
- Inicializar variables cerca de su primer uso y con valores seguros por defecto cuando corresponda.
- Evitar abreviaturas crípticas; preferir vocablos completos y significativos.

Buenas prácticas y razones:
- Nombres claros disminuyen el tiempo de comprensión y evitan malinterpretaciones.
- El prefijo `es` en booleanos comunica inmediatamente que se trata de una condición o estado.
- Evitar `null` innecesario: preferir valores por defecto o colecciones vacías.
- Mantener el ámbito lo más reducido posible para facilitar pruebas y refactorización.

### 2.1 Descripción de la variable
- El nombre debe identificar claramente el motivo por el cual se declara la variable.
- Debe reflejar el contenido o estado que representa y su uso dentro del método o clase.
- Ejemplos:
  - `totalPedidosDelDia`: total acumulado de pedidos para la fecha actual.
  - `esActualizado`: indica si una operación de actualización se completó correctamente.
  - `fechaOrdenFormateada`: representación formateada de la fecha de la orden.

Errores comunes:
- Nombres genéricos (`data`, `info`, `tmp`) que no revelan intención.
- Mezclar idiomas: mantener consistencia en español para identificadores del dominio.
- Sobrecargar una variable para múltiples propósitos (prefiera variables separadas por responsabilidad).

### 2.2 Variables de tipo arreglo
- Para definiciones de arreglos/listas, declarar la variable con el prefijo `lista` para indicar que contendrá de cero a más elementos.
- Preferir `List<T>` sobre arreglos nativos cuando sea posible, por flexibilidad y compatibilidad con colecciones.
- Ejemplos:
  - `List<ClsPedido> listaPedidos`
  - `List<ClsRepartidor> listaRepartidores`
  - `String[] listaEtiquetas`
- Reglas prácticas:
  - El nombre posterior a `lista` describe claramente el tipo de elementos: `listaClientes`, `listaOrdenes`.
  - Mantener inmutabilidad cuando sea posible: exponer colecciones como no modificables si solo son de lectura.
  - Evitar `null`: preferir listas vacías para simplificar el consumo.

Por qué `lista`:
- Hace visible la cardinalidad (0..N) y el tipo de elementos del contenedor.
- Ayuda a mantener estructuras predecibles en servicios y controladores.

## Llaves y formato
- Llaves de clases y métodos en líneas separadas:
  ```java
  public class Ejemplo
  {
      public void hacerAlgo()
      {
      }
  }
  ```
- Estructuras de control (`if`, `for`, `while`, `switch`): llaves siempre en líneas separadas:
  ```java
  if (esValido)
  {
      // ...
  }
  else
  {
      // ...
  }
  ```

Razones:
- Mejora el dif y la revisión: los bloques son evidentes y comparables.
- Evita errores por bloques de una sola línea sin llaves (antipatrón propenso a bugs).

## Espaciado y líneas en blanco
- Una línea en blanco para separar métodos dentro de una clase.
- Una línea en blanco para separar dos grupos lógicos de código dentro de un método.
- Evitar líneas en blanco múltiples consecutivas.

Razones:
- Las separaciones visuales marcan “unidades de pensamiento” dentro del método.
- Reduce la densidad visual y la fatiga al leer funciones extensas.

## Comentarios
- Comentarios puntuales, alineados y explicativos del “por qué” más que del “qué”.
- Usar JavaDoc en métodos públicos o con lógica relevante:
  ```java
  /**
   * Lista repartidores disponibles
   * @param session sesión actual para validación
   * @param model modelo de datos para la vista
   * @return vista a renderizar
   */
  ```
- No saturar con comentarios redundantes.

Buenas prácticas:
- Explicar el “por qué” de decisiones (reglas de negocio, restricciones externas).
- Evitar comentar obviedades del lenguaje; preferir código autoexplicativo.
- Usar JavaDoc en servicios, controladores y métodos públicos con lógica relevante.

## Secciones lógicas (regiones)
- Usar marcadores de región mediante comentarios:
  ```java
  // region Dependencias
  // ... imports/campos
  // endregion

  // region Acciones
  // ... métodos CRUD
  // endregion
  ```

Uso recomendado:
- Agrupar dependencias, constantes y bloques de acción para facilitar el plegado en IDE.
- No abusar: regiones demasiadas pueden dificultar la navegación.

## Controladores (MVC)
- Validar autenticación al inicio del método; redirigir si no hay `usuario` en `session`.
- Verificar rol antes de operaciones restringidas (ej. `CENTRAL`, `ADMINISTRADOR`).
- Retornar vistas con nombres consistentes con la estructura `WEB-INF/Vistas/...`.

Guía práctica:
- Controladores delgados: mover lógica de negocio a servicios.
- Estandarizar flujos de acceso: autenticación → autorización → ejecución → respuesta.
- Usar nombres de rutas declarativos (`/repartidor/listar`, `/orden/registrar`).

## Servicios
- Métodos con responsabilidades claras y mensajes de error seguros (sin detalles sensibles).
- Documentar integración externa (ej. Telegram) y sanitizar contenido (Markdown seguro).

Guía práctica:
- Métodos idempotentes cuando sea posible (especialmente en notificaciones).
- Validar entradas y manejar errores con mensajes para usuario y logs mínimos técnicos.
- No acoplar servicios a vistas; devolver DTOs o tipos simples.

## DAOs
- Acceso a datos mediante `ConexionUtil`.
- Manejo de excepciones controlado; no exponer información sensible.
- Métodos con nombres de acción claros: `listar...`, `obtener...`, `registrar...`, `actualizar...`.

Buenas prácticas:
- `try-with-resources` para liberar recursos (`Connection`, `PreparedStatement`, `ResultSet`).
- Consultas parametrizadas para prevenir inyección SQL.
- Mapear explícitamente columnas a atributos del POJO; evitar “select *”.

## JSP/JSTL
- Usar expresiones JSTL claras y clases de estado consistentes:
  ```jsp
  <c:choose>
      <c:when test="${orden.estado == 'RECIBIDO'}">
          <span class="status status-recibido">${orden.estado}</span>
      </c:when>
      <!-- otras condiciones -->
  </c:choose>
  ```
- Evitar lógica compleja en JSP; reservar para controladores/servicios.

Buenas prácticas:
- Separación de responsabilidades: JSP para presentación; lógica en controladores/servicios.
- Escapar salida cuando corresponda (`<c:out>`); no mezclar HTML generado en controladores.
- Estandarizar clases CSS de estado:
  - `RECIBIDO` → `status-recibido`
  - `EN_PROCESO` → `status-en-proceso`
  - `COMPLETADO` → `status-completado`
  - `CANCELADO` → `status-cancelado`

## Seguridad
- No registrar tokens ni datos sensibles en logs.
- Validar y sanitizar entradas de usuario.

Buenas prácticas:
- Parametrizar SQL y evitar concatenación de strings en consultas.
- No exponer datos personales en mensajes de error.
- Manejar sesiones con cuidado; invalidar sesión al cerrar sesión.

## Convenciones adoptadas recientemente
- `ConexionUtil` reemplaza `clsConexion` en todos los DAOs.
- Controladores formateados con JavaDoc, llaves separadas y comentarios puntuales.
- Servicios de Telegram documentados y con manejo de errores seguro.

## 3. Definición de Controles

Para nombrar controles en aplicaciones visuales (JSP/HTML y componentes de formularios), se identifica el tipo del control y la función que cumple dentro de la interfaz.

### 3.1 Tipos de datos en Java

- Primitivos: `byte`, `short`, `int`, `long`, `char`, `boolean`, `float`, `double`.
- Envoltorio (permite `null`, útil en colecciones/ORM): `Byte`, `Short`, `Integer`, `Long`, `Character`, `Boolean`, `Float`, `Double`.
- Texto: `String`.
- Fecha/Hora: `java.time.LocalDate`, `java.time.LocalDateTime`, `java.time.Instant` (evitar `java.util.Date` en código nuevo).
- Monetario: `java.math.BigDecimal` (evitar `float`/`double` para montos).
- Colecciones: `List<T>`, `Set<T>`, `Map<K,V>` (preferir interfaces y tipos genéricos).

Reglas:
- Usar envoltorios cuando el campo pueda ser `null` (por ejemplo, IDs no asignados).
- Usar `BigDecimal` para totales, precios y cálculos financieros.
- Formatear fechas solo en capa de presentación; almacenar tipos `LocalDate/LocalDateTime` en dominio.

Errores comunes:
- Usar `double` para montos monetarios (provoca errores de precisión).
- Convertir fechas a `String` demasiado pronto; perder semántica y zona horaria.

### 3.2 Prefijo para el control

Usar prefijos representativos en atributos `id`/`name` de los elementos HTML utilizados en nuestras vistas:

- Label (`<label>`): `lbl`
- Input texto/teléfono/email/número (`<input>`): `txt`
- Textarea (`<textarea>`): `txa`
- Button (`<button>`): `btn`
- RadioButton (`<input type="radio">`): `rdo`
- CheckBox (`<input type="checkbox">`): `chk`
- Select (`<select>`): `cmb`
- Hidden (`<input type="hidden">`): `hid`
- Anchor (`<a>`): `lnk`
- Form (`<form>`): `frm`
- Span informativo (`<span>`): `spn`

Ejemplos basados en nuestras vistas:

- Login (`login.jsp`):
  - `id="txtNickname"` (actual: `nickname`)
  - `id="txtPassword"` (actual: `password`)
  - `id="btnLogin"` para el botón “Ingresar”
- Registrar Repartidor (`repartidores/registro.jsp`):
  - `id="txtNombres"`, `id="txtApellidos"`, `id="txtDni"`, `id="txtCelular"`
  - `id="btnRegistrarRepartidor"` para “Registrar Repartidor”
- Registrar Orden (`ordenes/registro.jsp`):
  - `id="txtCelular"`, `id="txtNombreCliente"`
  - `id="txaDescripcion-1"` (actual: `descripcion-1`)
  - `id="txtDireccionRecojo-1"` (actual: `recojo-1`)
  - `id="txtDireccionEntrega-1"` (actual: `entrega-1`)
  - `id="btnCalcularRuta-1"` (actual: `btn-calcular-1`)
  - `id="txtPrecio-1"` (actual: `precio-1`)
  - `id="hidRutaPolyline-1"` (actual: `ruta-1`)
  - `id="frmRegistrarOrden"` para el formulario principal
  - `id="lnkVolverLista"` para enlaces de navegación

Razones:
- Nomenclatura consistente mejora selectores CSS/JS y pruebas automatizadas.
- Facilita búsqueda y mantenimiento en vistas grandes.

### 3.3 Nombre descriptivo del control

Formado por: `prefijo` + `DescripciónClara`, opcionalmente con sufijos para ítems dinámicos.

Reglas prácticas:
- Descripción específica del propósito del control (qué dato captura/muestra o qué acción ejecuta).
- Para colecciones dinámicas (ej. pedidos), usar sufijo `-N` para indicar el índice del ítem.
- Mantener consistencia entre `id` y `name` cuando corresponda.

Ejemplos alineados con nuestras vistas:

- Login:
  - `txtNickname`, `txtPassword`, `btnLogin`
- Registrar Repartidor:
  - `txtNombres`, `txtApellidos`, `txtDni`, `txtCelular`, `btnRegistrarRepartidor`
- Registrar Orden (ítems dinámicos):
  - `txaDescripcion-1`, `txtDireccionRecojo-1`, `txtDireccionEntrega-1`
  - `btnCalcularRuta-1`, `txtPrecio-1`, `hidRutaPolyline-1`
  - Para el segundo pedido: `txaDescripcion-2`, `txtDireccionRecojo-2`, etc.

Estados y visualización:
- Para mostrar estado de la orden en vistas (ej. `ordenes/detalle.jsp`), usar `spnEstado` junto con clases CSS estandarizadas: `status-recibido`, `status-en-proceso`, `status-completado`, `status-cancelado`.

Evitar:
- Nombres vagos: `btn1`, `labelA`.
- Duplicidades: prefiera nombres únicos por vista.

### 3.4 Declaración de variables, atributos y objetos

1) Declarar una variable por línea.

- Sintaxis: `[TipoVariable] [NombreDeLaVariable]`
- Longitud máxima recomendada: 30 caracteres.
- El nombre puede incluir más de un sustantivo escrito en `camelCase`.
- Si se requieren nombres iguales en distinto contexto, agregar un número correlativo dentro del mismo método.
- Evitar caracteres no permitidos: `Ñ/ñ`, caracteres especiales `¡ ^ # $ % & / ( ) ¿ ‘ + - * { } [ ]`, y tildes `á é í ó ú`.

Ejemplo:

- `public String nombre` — guarda un nombre.

### 3.5 Declaración de clases

- Sintaxis: `[Tipo] class [NombreDeClase]`
- Longitud máxima recomendada: 30 caracteres.
- Mayúscula inicial en cada palabra del nombre (CamelCase).
- Tipo: `public`, `protected`, `private` según el alcance.
- Evitar `Ñ/ñ`, caracteres especiales y tildes.

Ejemplo:

- `public class Empleado`

### 3.6 Declaración de métodos

- Sintaxis: `[modificador] [tipoRetorno] nombreMetodo([listaParametros])`
- Longitud máxima recomendada: 25 caracteres.
- `camelCase` para el nombre del método; parámetros descriptivos.
- Evitar `Ñ/ñ`, caracteres especiales, tildes y `_` en identificadores.

Ejemplos:

```java
protected BigDecimal calcularSueldo(String empleado)
{
    // ...
}

public List<ClsPedido> listarPedidosPorOrden(int idorden)
{
    // ...
}
```

Recomendaciones:
- Usar verbos de acción en nombres (`listar`, `registrar`, `actualizar`, `obtener`).
- Retornos claros; evitar side-effects inesperados.

### 3.7 Métodos con retorno

- En Java no existen funciones globales; todo son métodos dentro de clases.
- Sintaxis: `[modificador] [tipoRetorno] nombreMetodo([listaParametros])`.
- El tipo de retorno es obligatorio (usar `void` si no retorna valor).
- `camelCase` para el nombre.

Ejemplo:

```java
public int sumar(int a, int b)
{
    return a + b;
}
```

Notas:
- Si una operación puede fallar, documentar excepciones o usar tipos resultado claros.

### 3.8 Control de versiones de código fuente

- Uso principal: Git (branches, PRs, tags) para todo el ciclo de vida del código.
- Commits con mensajes claros: acción + módulo + resumen (ej. `feat(repartidor): registrar y listar`).
- Etiquetar versiones con `tags` semánticos (ej. `v1.2.0`).
- Artefactos `.zip/.rar` solo como respaldo externo, no como mecanismo habitual de versionado.

Buenas prácticas adicionales:
- Ramas: `feat/`, `fix/`, `refactor/` + módulo (ej. `feat/orden-telegram`).
- Revisiones por pares obligatorias en cambios de controladores/servicios/DAO.

### 3.9 Componentes Java Web/JDBC

Convenciones para acceso a datos y nomenclatura en Java Web con JDBC (sin ADO.NET):

- DataSource: `dataSource` — provisto por el contenedor (JNDI) o configuración de Spring.
- Connection: `conn` — obtenido vía `ConexionUtil.getConexion()`.
- PreparedStatement: `ps` — consultas parametrizadas; evitar `Statement`.
- CallableStatement: `cs` — procedimientos almacenados (si aplica).
- ResultSet: `rs` — recorrido y mapeo a POJOs.
- SQLException: capturar y manejar sin exponer detalles sensibles.

Buenas prácticas DAO:

- Usar `try-with-resources` para cerrar `Connection`, `PreparedStatement` y `ResultSet` automáticamente.
- Parametrizar todas las consultas para evitar inyección SQL.
- Mapear filas de `rs` a objetos de dominio (POJOs) en métodos claros (`listar`, `obtener`, `registrar`, `actualizar`).
- Centralizar la obtención de conexiones en `ConexionUtil`.

Errores comunes:
- Olvidar cerrar `ResultSet`/`PreparedStatement`/`Connection` (evitar con `try-with-resources`).
- Concatenar parámetros en SQL (riesgo de inyección).
- Usar `select *` y depender del orden de columnas.

Ejemplo (JDBC con `ConexionUtil`):

```java
String sql = "SELECT idpedido, descripcion FROM pedido WHERE idorden = ?";

try (Connection conn = ConexionUtil.getConexion();
     PreparedStatement ps = conn.prepareStatement(sql))
{
    ps.setInt(1, idorden);

    try (ResultSet rs = ps.executeQuery())
    {
        List<ClsPedido> listaPedidos = new ArrayList<>();
        while (rs.next())
        {
            ClsPedido p = new ClsPedido();
            p.setIdpedido(rs.getInt("idpedido"));
            p.setDescripcion(rs.getString("descripcion"));
            listaPedidos.add(p);
        }
        return listaPedidos;
    }
}
```

UI Web (JSP/JSTL):

- Usar prefijos de control (`lbl`, `txt`, `btn`, `rdo`, `chk`, `cmb`) en atributos `id`/`name` para consistencia.
- Mantener la lógica en controladores/servicios; en JSP, utilizar JSTL (`<c:choose>`, `<c:when>`, `<c:forEach>`) para presentación.
- Estandarizar clases CSS de estado, por ejemplo: `status-recibido`, `status-en-proceso`, `status-completado`.

## 4. Clases

El nombre de las clases debe ser auto descriptivo para identificar su responsabilidad sin necesidad de leer su implementación.

Reglas:
- Usar `CamelCase` con mayúscula inicial en todas las palabras: `ControladorRepartidor`, `ConexionUtil`.
- En este proyecto, los modelos de dominio usan prefijo `Cls` por consistencia histórica: `ClsCuenta`, `ClsEmpleado`, `ClsFactura`, `ClsPedido`, `ClsOrden`, `ClsRepartidor`.
- No usar espacios ni guion bajo en nombres de clase.

Ejemplos:
- `ClsCuenta`, `ClsEmpleado`, `ClsFactura` (modelos de dominio)
- `ControladorOrden`, `ControladorUsuario` (controladores)
- `TelegramBotService`, `TelegramLinkBot` (servicios)

## 5. Métodos definidos por el usuario

El nombre de los métodos debe ser auto descriptivo. Se recomienda la estructura verbo–sustantivo en `camelCase`.

Reglas:
- Verbo en infinitivo seguido del objeto: `registrarCuenta`, `modificarCliente`, `obtenerOrden`, `listarRepartidores`.
- Ser consistente en el orden de palabras y los verbos elegidos: si se usa `asignarNombre`, no alternar con `colocarNombre`.
- Evitar espacios, guion bajo y caracteres especiales en nombres de métodos.
- La nomenclatura de parámetros y valores de retorno sigue las reglas de variables de la sección 2.

Ejemplo:
- Acción “modificar cuentas del cliente” → `modificarCuenta` (`verbo: modificar`, `sustantivo: Cuenta`).

## 6. Beneficios

- La documentación hace más legible un programa y acelera su mantenimiento.
- Evita redescubrir lógica no documentada cuando otros desarrolladores realizan cambios.
- Facilita la reutilización de módulos desde otras partes del sistema.
- Ayuda a decidir cuándo refactorizar: si es difícil explicar el código con un comentario, probablemente necesite reescritura.

## 7. Conclusiones

- Una implementación legible se logra siguiendo un buen estándar/patrón de programación.
- Es importante que los desarrolladores conozcan o consulten este documento para evitar divergencias.
- La documentación proporciona un artefacto legible y una base sólida para el mantenimiento futuro del código.