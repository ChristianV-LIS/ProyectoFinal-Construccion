# Proceso de trabajo y contribuciones

**Proyecto:** Sistema de Gestión de Turnos (SGT)
**Repositorio:** https://github.com/ChristianV-LIS/ProyectoFinal-Construccion

## 1. Organización del trabajo

Al inicio dividimos el sistema en cuatro partes con una carga de programación y pruebas similar, de modo que cada integrante desarrollara una capa completa con sus pruebas unitarias:

| Parte | Responsabilidad | Paquetes |
|---|---|---|
| 1 | Dominio: turnos, estados, fila FIFO, ventanillas y reglas de negocio | `dominio` |
| 2 | Persistencia en archivo y validación de entradas | `persistencia`, `validacion` |
| 3 | Servicio: une el dominio con el guardado, reversión ante fallos y mensajes | `servicio` |
| 4 | Interfaz gráfica en Swing y punto de entrada de la aplicación | `interfaz`, `aplicacion` |

Cada integrante trabajó en su propia rama y entregó su parte mediante un *pull request* hacia `main`. Las tareas comunes (integración, README y documentación de la entrega) quedaron a cargo del integrante de la Parte 3, que tenía la parte de programación más ligera, para equilibrar la carga total.

## 2. Historial de control de versiones

El proyecto se versionó con Git y se alojó en GitHub. Las ramas utilizadas fueron:

| Rama | Uso |
|---|---|
| `main` | Rama principal, donde se integraron las cuatro partes |
| `samuel-cauich` | Parte 1 (dominio) |
| `oscar-delarosa` | Parte 2 (persistencia y validación) |
| `christian-vargas` | Parte 3 (servicio) |
| `feature/parte4-interfaz-aplicacion` | Parte 4 (interfaz y aplicación) |
| `AP-1-sumar`, `APP-1-sumar` | Práctica inicial del flujo de ramas y *pull requests* (noviembre) |

Commits por integrante en todas las ramas del repositorio:

| Integrante | Usuario de GitHub | Commits |
|---|---|---|
| Christian Vargas | ChristianV-LIS | 16 |
| Oscar de la Rosa | Lightz18 | 4 |
| Amauri Sandoval | Amaurisandovaf | 1 |
| Samuel Cauich | SamuelSalazar12 | 1 |

El número de commits no refleja por sí solo la cantidad de trabajo: algunos integrantes entregaron su parte completa en uno o dos commits, mientras que los commits de Christian incluyen la aceptación de los *pull requests* y la integración del proyecto.

## 3. Revisiones e integraciones

Cada parte se revisó antes de incorporarse a `main`. Las integraciones quedaron registradas en el historial:

| Fecha | Commit | Integración |
|---|---|---|
| 12/11/2026 | `fb85c5b` | Prueba del flujo de *pull requests* (`AP-1-sumar`) |
| 29/11/2026 | `327964d` | Se acepta el *pull request* de la Parte 1 (dominio) |
| 29/11/2026 | `a71ed39` | Se actualiza la rama de la Parte 3 con lo integrado en `main` |
| 30/11/2026 | `fbab74d` | Se acepta el *pull request* de la Parte 4 (interfaz) |
| 30/11/2026 | `0c832a6` | Se acepta el *pull request* de la Parte 3 (servicio) |
| 30/11/2026 | `fc21e64` | Se acepta la Parte 2 (persistencia y validación) |
| 30/11/2026 | `f96457a` | Corrección de errores de integración y creación del README |

**Problemas encontrados al integrar.** Al unir las cuatro partes el proyecto no compilaba. Las causas principales fueron:

- la Parte 3 se había escrito sobre una versión anterior del dominio;
- dos archivos tenían un nombre distinto al de su clase;
- la interfaz usaba métodos con otros nombres;
- dos archivos de `validacion` se subieron vacíos.

Corregimos estos puntos en el commit `f96457a` y verificamos que las pruebas de todas las partes pasaran juntas.

**Decisiones revisadas durante la integración.** También se discutió si un turno debía pasar automáticamente a la primera ventanilla libre. Lo descartamos porque contradice el caso CV-01 de la ERS y la aclaración del profesor de que el cajero indica cuándo termina la atención. En su lugar, cada ventanilla tiene sus propios botones *Asignar siguiente* y *Finalizar*.

## 4. Entorno de trabajo y cambios respecto a la ADA-08

Durante el desarrollo utilizamos las siguientes herramientas:

| Herramienta | Uso en el proyecto |
|---|---|
| Git y GitHub | Control de versiones, ramas por integrante y *pull requests* |
| Visual Studio Code con *Extension Pack for Java* | Desarrollo, ejecución de la aplicación y de las pruebas |
| Java 17 | Lenguaje del proyecto |
| Apache Maven | Compilación, gestión de dependencias y ejecución de `mvn test` |
| JUnit 5 | Pruebas unitarias y de integración |
| Swing | Interfaz gráfica (incluida en Java) |

**Cambios respecto a lo planeado en la ADA-08:**

- **Interfaz con Swing en lugar de JavaFX.** JavaFX requiere bibliotecas adicionales que dependen del sistema operativo, lo que complicaba la instalación en los equipos del equipo y la ejecución con las instrucciones del README.
- **Verificación manual del estándar de codificación.** No configuramos una herramienta automática (como Checkstyle); la uniformidad del código se revisó de forma manual. Esto queda registrado como oportunidad de mejora en `RevisionCalidad.md`.

## 5. Aportaciones de cada integrante

| Integrante | Parte | Aportaciones principales | Evidencia |
|---|---|---|---|
| Samuel Cauich | 1. Dominio | Clases `Turno`, `EstadoTurno`, `Ventanilla`, `GestorTurnos` y excepciones del dominio; pruebas de dominio y casos CV-01 a CV-03 | Commit `bca542d` (*archivos de dominio*), rama `samuel-cauich`, integración `327964d` |
| Oscar de la Rosa | 2. Persistencia y validación | `RepositorioArchivoTexto`, `ValidadorEstado`, `ValidadorEntradas` y sus pruebas | Commits `f625696`, `250240a`, `317f72f`, `484a40a`, rama `oscar-delarosa`, integración `fc21e64` |
| Christian Vargas | 3. Servicio y tareas del equipo | `ServicioTurnos`, `ResultadoOperacion`, `CatalogoMensajes` y sus pruebas; creación del repositorio; revisión y aceptación de los *pull requests*; integración y corrección de errores; README y documentación de la entrega | Commits `8eb76e2`, `acdd669`, `b0b2c47`, integraciones `327964d`, `fbab74d`, `0c832a6`, `fc21e64`, `f96457a` |
| Amauri Sandoval | 4. Interfaz y aplicación | `PantallaPrincipal` en Swing, `ConsultaTurnos`, `Confirmador`, `FormateadorEstado`, `Aplicacion` y pruebas de interfaz e integración | Commit `088ee71`, rama `feature/parte4-interfaz-aplicacion`, integración `fbab74d` |

## 6. Uso y validación de inteligencia artificial

Utilizamos un asistente de inteligencia artificial (Claude) como apoyo en varias etapas. La responsabilidad sobre el código y las pruebas fue del equipo, y cada aporte se revisó antes de incorporarlo.

| Tarea | Aporte de la IA | Cómo lo verificamos |
|---|---|---|
| Planeación | Propuesta de división del sistema en cuatro partes con carga similar | El equipo ajustó la propuesta y asignó las partes |
| Integración | Detección de los errores de compilación al unir las partes y adaptación de la capa de servicio y de persistencia a la versión final del dominio | Compilación del proyecto y ejecución de las pruebas de todas las partes juntas |
| Revisión contra la ERS | Identificación de una función de asignación automática que contradecía el caso CV-01, de un posible identificador repetido al cargar archivos modificados y de transiciones de `Turno` accesibles desde fuera del dominio | Revisión de la ERS por el equipo y pruebas agregadas para cada corrección |
| Pruebas | Propuesta de pruebas adicionales: casos CV-04 a CV-06, prueba de rendimiento con 200 turnos y validación de identificadores | Ejecución de `mvn test` con 95 pruebas aprobadas; revisión de que cada prueba falle si se elimina la regla que verifica |
| Documentación | Borradores del README, la matriz de cumplimiento, los resultados de pruebas y esta revisión | El equipo revisó y ajustó el contenido, y comprobó que las referencias a clases y pruebas existieran en el código |
