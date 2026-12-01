# Sistema de Gestión de Turnos (SGT)

Proyecto final de la asignatura Construcción de Software. Es una aplicación de escritorio desarrollada en Java para gestionar una fila de turnos atendida por tres ventanillas (V01, V02 y V03). La fila funciona en orden FIFO: el primer turno registrado es el primero en ser atendido.

La aplicación permite:

- registrar turnos conforme llegan las personas;
- consultar la fila de espera, el estado de las ventanillas y el historial;
- asignar el siguiente turno desde una ventanilla;
- finalizar una atención;
- cancelar un turno que todavía se encuentra en espera.

La información se guarda en un archivo local, por lo que los turnos se conservan al cerrar y volver a abrir la aplicación.

## Requisitos

- **Java 17 o superior.** La versión instalada puede consultarse con `java -version`.
- **Maven 3.8 o superior.** Puede consultarse con `mvn -v`.
- Conexión a internet únicamente en la primera compilación, para que Maven descargue JUnit. Después, la aplicación funciona sin conexión.

## Ejecución

Desde la carpeta del proyecto (la que contiene el `pom.xml`):

```bash
mvn compile
java -cp target/classes aplicacion.Aplicacion
```

Los turnos se almacenan en `datos/turnos.sgt`. No es necesario crear este archivo, ya que se genera al registrar el primer turno. Para utilizar un archivo distinto, se indica su ruta como argumento:

```bash
java -cp target/classes aplicacion.Aplicacion ruta/a/otro-archivo.sgt
```

**Desde VS Code:** con la extensión *Extension Pack for Java*, se abre `src/main/java/aplicacion/Aplicacion.java` y se selecciona **Run** sobre el método `main`.

## Pruebas

```bash
mvn test
```

El resultado esperado es `Tests run: 95, Failures: 0, Errors: 0` y `BUILD SUCCESS`.

Las pruebas también pueden ejecutarse desde el panel **Testing** de VS Code.

Las pruebas que crean la ventana (`FormateadorYConfirmacionTest`) se omiten automáticamente en equipos sin entorno gráfico, por ejemplo en un servidor de integración continua.

Para ejecutar únicamente la prueba de rendimiento con 200 turnos:

```bash
mvn test -Dtest=PruebaRendimientoTest
```

## Uso

| Control | Función |
|---|---|
| **Registrar turno** | Crea un turno nuevo (T001, T002…) al final de la fila. Se utiliza una vez por cada persona que llega. |
| **Ventanilla V0X → Asignar siguiente** | El cajero de esa ventanilla solicita el siguiente turno. Se le asigna el que lleva más tiempo en espera. |
| **Ventanilla V0X → Finalizar** | El cajero indica que terminó la atención. El turno pasa a *Atendido* y la ventanilla queda libre. El siguiente turno **no** se asigna automáticamente: es necesario volver a seleccionar *Asignar siguiente*. |
| **ID Turno + Cancelar** | Cancela un turno que sigue en espera, previa confirmación. Acepta `T002`, `t2` o `2`. |

La pantalla muestra tres tablas que se actualizan después de cada operación:

- **Fila en espera:** únicamente los turnos pendientes, en orden de llegada.
- **Ventanillas:** si cada ventanilla está libre u ocupada y qué turno atiende.
- **Historial:** todos los turnos con su estado. El estado siempre aparece escrito; el color solo sirve de apoyo visual.

Cuando se intenta una operación no permitida (por ejemplo, asignar en una ventanilla ocupada, finalizar en una libre o cancelar un turno que ya está en atención), el área *Mensajes del sistema* explica la causa y los datos no se modifican.

## Estructura del proyecto

```
src/main/java/
├── dominio/        Reglas del negocio: Turno, EstadoTurno, Ventanilla, GestorTurnos y sus excepciones
├── validacion/     ValidadorEntradas: revisa lo que escribe el usuario antes de utilizarlo
├── persistencia/   RepositorioTurnos (interfaz), RepositorioArchivoTexto y ValidadorEstado
├── servicio/       ServicioTurnos (une el dominio con el guardado), ResultadoOperacion y CatalogoMensajes
├── interfaz/       PantallaPrincipal (Swing), Confirmador y FormateadorEstado
└── aplicacion/     Aplicacion (método main) y ConsultaTurnos (datos de consulta para la pantalla)
```

Las dependencias siguen un solo sentido: `interfaz → servicio → dominio` y `servicio → persistencia / validacion`. El paquete `dominio` no depende de la interfaz ni del archivo, por lo que sus reglas pueden probarse sin abrir la aplicación (RNF-M01).

## Pruebas por archivo

| Archivo | Pruebas | Qué verifica |
|---|---|---|
| `dominio/TurnoTest` | 12 | Cambios de estado permitidos y no permitidos |
| `dominio/EstadoTurnoTest` | 2 | Etiquetas de los estados y estados terminales |
| `dominio/GestorTurnosTest` | 26 | FIFO, asignación en varias ventanillas, rechazos sin cambios, cancelación, historial y restauración |
| `dominio/EscenariosVerificacionDominioTest` | 6 | Casos de referencia **CV-01 a CV-06** |
| `validacion/ValidadorEntradasTest` | 6 | IDs y ventanillas vacíos, mal escritos o demasiado largos |
| `persistencia/RepositorioArchivoTextoTest` | 8 | Guardado y carga, archivo dañado y error de escritura |
| `persistencia/ValidadorEstadoTest` | 7 | Datos guardados incoherentes (ids repetidos o que no corresponden a su secuencia, dos turnos en una ventanilla…) |
| `persistencia/CasosReferenciaCv07a09Test` | 3 | **CV-07 a CV-09**: reinicio, ids no reutilizados y fallo de guardado |
| `servicio/ServicioTurnosTest` | 16 | Guardado de cada operación y reversión cuando el guardado falla |
| `servicio/CatalogoMensajesTest` | 3 | Mensajes que incluyen el turno y la ventanilla |
| `interfaz/FormateadorYConfirmacionTest` | 4 | Estados visibles, confirmación antes de cancelar, cancelación sin ID y botones por ventanilla |
| `aplicacion/IntegracionFlujoCompletoTest` | 1 | Flujo completo con cierre y reapertura de la aplicación (**CV-10**) |
| `aplicacion/PruebaRendimientoTest` | 1 | Con 200 turnos, cada operación tarda menos de 2 segundos (RNF-P01) |

## Decisiones técnicas

- **Java 17 y Swing.** Elegimos Swing porque está incluido en Java y no requiere instalar dependencias adicionales para la interfaz. Descartamos JavaFX porque habría que agregar bibliotecas que varían según el sistema operativo, lo que complica la instalación.
- **El orden FIFO se basa en la secuencia, no en el ID ni en la hora** (RN-02). Cada turno recibe un número que siempre aumenta. Los IDs no se reutilizan, ni siquiera después de cancelar un turno o de reiniciar la aplicación.
- **La ocupación de las ventanillas no se guarda por separado.** Se calcula a partir del turno que está *En atención* en cada una, de modo que ambos datos no pueden quedar desincronizados.
- **Cada ventanilla tiene sus propios botones.** La asignación y la finalización se realizan desde una ventanilla concreta (RF-04, RF-06). En lugar de una lista desplegable, decidimos que cada ventanilla tuviera sus botones *Asignar siguiente* y *Finalizar*. El turno que pasa lo determina el sistema: siempre el que lleva más tiempo en espera. Los botones permanecen activos para que, si se intenta una operación inválida, el usuario vea el motivo del rechazo (RF-05, RF-07).
- **Finalizar no asigna el siguiente turno.** El cajero indica cuándo terminó y solicita el siguiente cuando está listo, por lo que la aplicación no realiza atenciones automáticas.
- **Un fallo de guardado no deja cambios aplicados** (RD-02). Antes de cada operación, el servicio conserva una copia del estado. Si la escritura del archivo falla, se restaura esa copia y se informa el error, sin indicar éxito. Además, el archivo se escribe primero en uno temporal que después reemplaza al original, para evitar que quede incompleto.
- **Un archivo dañado no se sobrescribe** (RD-03). Si al iniciar la aplicación el archivo no puede leerse o contiene datos incoherentes, se muestra el problema y la aplicación se cierra sin modificarlo, para no perder la información existente.
- **Formato de texto plano.** Optamos por un archivo de texto para no depender de bibliotecas externas y para poder revisarlo manualmente:

  ```
  SGT v1
  ultimaSecuencia=3
  T001;1;2026-11-30T10:00:05;ATENDIDO;V01
  T002;2;2026-11-30T10:01:10;EN_ATENCION;V02
  T003;3;2026-11-30T10:02:00;EN_ESPERA;
  ```

- **Las reglas se validan en el dominio** (RNF-S01). `GestorTurnos` verifica cada operación aunque se invoque sin la interfaz; la pantalla únicamente muestra la respuesta del servicio.

## Estándar de codificación

Seguimos **Google Java Style** con dos ajustes: sangría de 4 espacios y líneas de máximo 120 caracteres. Además:

- nombres en español que describen su propósito;
- clases con una sola responsabilidad;
- comentarios únicamente en las partes que no son evidentes;
- excepciones propias del dominio, con mensajes comprensibles para el usuario.

## Alcance

De forma intencional, la aplicación **no** incluye prioridades, alta o baja de ventanillas, usuarios o inicio de sesión, reportes, estadísticas, tiempos de espera ni atención automática.
