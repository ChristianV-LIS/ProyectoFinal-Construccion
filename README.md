# Sistema de Gestión de Turnos (SGT)

Este repositorio contiene el proyecto final de la asignatura Construcción de Software (Actividad 9). El equipo desarrolló una aplicación de escritorio en Java que administra una fila única de turnos atendida por tres ventanillas (V01, V02 y V03). La fila opera bajo el criterio FIFO: el primer turno registrado es el primero en ser atendido.

La aplicación permite:

- registrar turnos conforme llegan las personas;
- consultar la fila de espera, el estado de las ventanillas y el historial;
- asignar el siguiente turno desde una ventanilla;
- finalizar una atención;
- cancelar un turno que todavía se encuentra en espera.

La información se almacena en un archivo local, de modo que los turnos se conservan al cerrar y volver a abrir la aplicación.

## Requisitos de ejecución

- **Java 17 o superior.** La versión instalada se consulta con `java -version`.
- **Maven 3.8 o superior.** La versión instalada se consulta con `mvn -v`.
- **Conexión a internet** solo durante la primera compilación, para que Maven descargue JUnit. A partir de ese momento la aplicación funciona sin conexión.

## Ejecución

Desde la carpeta raíz del proyecto (la que contiene el archivo `pom.xml`) se ejecutan los siguientes comandos:

```bash
mvn compile
java -cp target/classes aplicacion.Aplicacion
```

Los turnos se almacenan en `datos/turnos.sgt`. No es necesario crear este archivo, ya que la aplicación lo genera al registrar el primer turno. Si se desea trabajar con un archivo distinto, su ruta se indica como argumento:

```bash
java -cp target/classes aplicacion.Aplicacion ruta/a/otro-archivo.sgt
```

**Desde Visual Studio Code:** con la extensión *Extension Pack for Java* instalada, se abre el archivo `src/main/java/aplicacion/Aplicacion.java` y se selecciona la opción **Run** ubicada sobre el método `main`.

## Ejecución de las pruebas

```bash
mvn test
```

El resultado esperado es `Tests run: 95, Failures: 0, Errors: 0` seguido de `BUILD SUCCESS`. Las pruebas también pueden ejecutarse desde el panel **Testing** de Visual Studio Code.

Las pruebas que crean la ventana de la aplicación (`FormateadorYConfirmacionTest`) se omiten de manera automática en equipos sin entorno gráfico, como un servidor de integración continua.

Para ejecutar únicamente la prueba de rendimiento con 200 turnos se utiliza:

```bash
mvn test -Dtest=PruebaRendimientoTest
```

## Uso de la aplicación

| Control | Función |
|---|---|
| **Registrar turno** | Crea un turno nuevo (T001, T002…) y lo coloca al final de la fila. Se utiliza una vez por cada persona que llega. |
| **Ventanilla V0X → Asignar siguiente** | El cajero de esa ventanilla solicita el siguiente turno; el sistema le asigna el que lleva más tiempo en espera. |
| **Ventanilla V0X → Finalizar** | El cajero indica que concluyó la atención. El turno pasa al estado *Atendido* y la ventanilla queda libre. El siguiente turno **no** se asigna de forma automática: es necesario seleccionar nuevamente *Asignar siguiente*. |
| **ID Turno + Cancelar** | Cancela un turno que permanece en espera, previa confirmación del usuario. El campo acepta `T002`, `t2` o `2`. |

La pantalla presenta tres tablas que se actualizan después de cada operación:

- **Fila en espera:** muestra únicamente los turnos pendientes, en orden de llegada.
- **Ventanillas:** indica si cada ventanilla está libre u ocupada y qué turno atiende.
- **Historial:** reúne todos los turnos con su estado. El estado siempre aparece escrito; el color funciona solo como apoyo visual.

Cuando se intenta una operación no permitida, por ejemplo asignar en una ventanilla ocupada, finalizar en una ventanilla libre o cancelar un turno que ya está en atención, el área *Mensajes del sistema* explica la causa y los datos no se modifican.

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

El equipo organizó las dependencias en un solo sentido: `interfaz → servicio → dominio` y `servicio → persistencia / validacion`. El paquete `dominio` no depende de la interfaz ni del archivo de datos, lo que permite probar sus reglas sin abrir la aplicación (RNF-M01).

## Pruebas por archivo

| Archivo | Pruebas | Aspectos que verifica |
|---|---|---|
| `dominio/TurnoTest` | 12 | Transiciones de estado permitidas y no permitidas |
| `dominio/EstadoTurnoTest` | 2 | Etiquetas de los estados y estados terminales |
| `dominio/GestorTurnosTest` | 26 | Orden FIFO, asignación en varias ventanillas, rechazos sin cambios, cancelación, historial y restauración |
| `dominio/EscenariosVerificacionDominioTest` | 6 | Casos de referencia **CV-01 a CV-06** |
| `validacion/ValidadorEntradasTest` | 6 | Identificadores y ventanillas vacíos, mal escritos o demasiado largos |
| `persistencia/RepositorioArchivoTextoTest` | 8 | Guardado y carga, archivo dañado y error de escritura |
| `persistencia/ValidadorEstadoTest` | 7 | Datos guardados incoherentes (identificadores repetidos o que no corresponden a su secuencia, dos turnos en una ventanilla, entre otros) |
| `persistencia/CasosReferenciaCv07a09Test` | 3 | **CV-07 a CV-09**: reinicio, identificadores no reutilizados y fallo de guardado |
| `servicio/ServicioTurnosTest` | 16 | Guardado de cada operación y reversión cuando el guardado falla |
| `servicio/CatalogoMensajesTest` | 3 | Mensajes que incluyen el turno y la ventanilla implicados |
| `interfaz/FormateadorYConfirmacionTest` | 4 | Estados visibles, confirmación antes de cancelar, cancelación sin identificador y botones por ventanilla |
| `aplicacion/IntegracionFlujoCompletoTest` | 1 | Flujo completo con cierre y reapertura de la aplicación (**CV-10**) |
| `aplicacion/PruebaRendimientoTest` | 1 | Tiempo de respuesta de cada operación con 200 turnos almacenados (RNF-P01) |

La relación completa entre requisitos, componentes y pruebas se encuentra en `docs/MatrizCumplimiento.md`.

## Decisiones técnicas

- **Java 17 y Swing.** El equipo eligió Swing porque forma parte de Java y no requiere dependencias adicionales para la interfaz. Se descartó JavaFX porque exige agregar bibliotecas que varían según el sistema operativo, lo que dificulta la instalación.
- **El orden FIFO se determina por la secuencia, no por el identificador ni por la hora** (RN-02). Cada turno recibe un número que siempre aumenta, y los identificadores no se reutilizan, ni siquiera después de cancelar un turno o de reiniciar la aplicación.
- **La ocupación de las ventanillas no se almacena por separado.** Se calcula a partir del turno que se encuentra *En atención* en cada ventanilla, de manera que ambos datos no pueden quedar desincronizados.
- **Cada ventanilla cuenta con sus propios botones.** La asignación y la finalización se realizan desde una ventanilla concreta (RF-04, RF-06). En lugar de una lista desplegable, el equipo decidió que cada ventanilla tuviera los botones *Asignar siguiente* y *Finalizar*. El turno que pasa lo determina el sistema: siempre el que lleva más tiempo en espera. Los botones permanecen activos para que, ante una operación inválida, el usuario conozca el motivo del rechazo (RF-05, RF-07).
- **La finalización no asigna el siguiente turno.** El cajero indica cuándo concluyó la atención y solicita el siguiente turno cuando está listo; por ello, la aplicación no realiza atenciones automáticas.
- **Un fallo de guardado no deja cambios aplicados** (RD-02). Antes de cada operación, el servicio conserva una copia del estado. Si la escritura del archivo falla, se restaura dicha copia y se informa el error sin indicar éxito. Además, el archivo se escribe primero en un archivo temporal que posteriormente reemplaza al original, con el fin de evitar que quede incompleto.
- **Un archivo dañado no se sobrescribe** (RD-03). Si al iniciar la aplicación el archivo no puede leerse o contiene datos incoherentes, se muestra el problema y la aplicación se cierra sin modificarlo, para no perder la información existente.
- **Formato de texto plano.** El equipo optó por un archivo de texto para no depender de bibliotecas externas y para que su contenido pueda revisarse manualmente:

  ```
  SGT v1
  ultimaSecuencia=3
  T001;1;2026-11-30T10:00:05;ATENDIDO;V01
  T002;2;2026-11-30T10:01:10;EN_ATENCION;V02
  T003;3;2026-11-30T10:02:00;EN_ESPERA;
  ```

- **Las reglas se validan en el dominio** (RNF-S01). `GestorTurnos` verifica cada operación aunque se invoque sin la interfaz; la pantalla únicamente muestra la respuesta del servicio.

## Estándar de codificación

El equipo adoptó **Google Java Style** con dos ajustes: sangría de 4 espacios y una longitud máxima de 120 caracteres por línea. Adicionalmente, se establecieron los siguientes criterios:

- nombres en español que describen el propósito de cada elemento;
- clases con una sola responsabilidad;
- comentarios únicamente en las secciones cuyo funcionamiento no es evidente;
- excepciones propias del dominio, con mensajes comprensibles para el usuario.

## Documentación de la entrega

| Documento | Contenido |
|---|---|
| `docs/MatrizCumplimiento.md` | Relación de los requisitos RF, RN y RNF con su componente y su evidencia de verificación |
| `docs/ResultadosPruebas.md` | Ejecución de `mvn test`, clasificación de casos normales, inválidos y límite, y capturas |
| `docs/RevisionCalidad.md` | Revisión final de calidad con hallazgos y oportunidades de refactorización |
| `docs/ProcesoYContribuciones.md` | Historial de versiones, integraciones, cambios al entorno, aportaciones y uso de IA |

## Alcance

De forma intencional, la aplicación **no** incluye prioridades, alta o baja de ventanillas, usuarios o inicio de sesión, reportes, estadísticas, tiempos de espera ni atención automática.
