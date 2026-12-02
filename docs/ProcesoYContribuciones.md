# Proceso de trabajo y contribuciones

**Proyecto:** Sistema de Gestión de Turnos (SGT)
**Repositorio:** https://github.com/ChristianV-LIS/ProyectoFinal-Construccion

## 1. Organización del trabajo

Al comenzar el proyecto dividimos el sistema en cuatro partes, procurando que cada una tuviera una cantidad parecida de código y de pruebas. A cada integrante le correspondió una capa completa junto con sus pruebas unitarias:

| Parte | Responsabilidad | Paquetes |
|---|---|---|
| 1 | Dominio: turnos, estados, fila FIFO, ventanillas y reglas de negocio | `dominio` |
| 2 | Persistencia en archivo y validación de entradas | `persistencia`, `validacion` |
| 3 | Servicio: une el dominio con el guardado, reversión ante fallos y mensajes | `servicio` |
| 4 | Interfaz gráfica en Swing y punto de entrada de la aplicación | `interfaz`, `aplicacion` |

Cada quien trabajó en su propia rama y entregó su parte con un *pull request* hacia `main`. Christian, además de la Parte 3, se encargó de integrar las partes y de preparar el README y la documentación de la entrega.

## 2. Historial de control de versiones

El control de versiones se llevó con Git y el repositorio se alojó en GitHub. Las ramas que utilizamos fueron las siguientes:

| Rama | Uso |
|---|---|
| `main` | Rama principal, donde se integraron las cuatro partes |
| `samuel-cauich` | Parte 1 (dominio) |
| `oscar-delarosa` | Parte 2 (persistencia y validación) |
| `christian-vargas` | Parte 3 (servicio) |
| `feature/parte4-interfaz-aplicacion` | Parte 4 (interfaz y aplicación) |
| `AP-1-sumar`, `APP-1-sumar` | Práctica inicial del flujo de ramas y *pull requests* (noviembre) |

En la siguiente tabla se muestra el número de commits de cada integrante en todas las ramas, contados hasta la integración final (`f96457a`):

| Integrante | Usuario de GitHub | Commits |
|---|---|---|
| Christian Alexander Vargas Llanes | ChristianV-LIS | 16 |
| Oscar de la Rosa García | Lightz18 | 4 |
| Amauri Yael Sandoval Fuentes | Amaurisandovaf | 1 |
| Samuel Abraham Cauich Salazar | SamuelSalazar12 | 1 |

## 3. Revisiones e integraciones

Antes de incorporar cada parte a `main` revisamos su código. Las integraciones quedaron registradas en el historial del repositorio:

| Fecha | Commit | Integración |
|---|---|---|
| 12/11/2026 | `fb85c5b` | Prueba del flujo de *pull requests* (`AP-1-sumar`) |
| 29/11/2026 | `327964d` | Se acepta el *pull request* de la Parte 1 (dominio) |
| 29/11/2026 | `a71ed39` | Se actualiza la rama de la Parte 3 con lo integrado en `main` |
| 30/11/2026 | `fbab74d` | Se acepta el *pull request* de la Parte 4 (interfaz) |
| 30/11/2026 | `0c832a6` | Se acepta el *pull request* de la Parte 3 (servicio) |
| 30/11/2026 | `fc21e64` | Se acepta la Parte 2 (persistencia y validación) |
| 30/11/2026 | `f96457a` | Corrección de errores de integración y creación del README |

### Problemas durante la integración

Cuando unimos las cuatro partes el proyecto no compilaba. La Parte 3 se había programado con una versión anterior del dominio, dos archivos tenían un nombre distinto al de su clase, la interfaz llamaba a métodos que en el dominio tenían otro nombre y dos archivos del paquete `validacion` se habían subido vacíos. Estos errores se corrigieron en el commit `f96457a`, y después ejecutamos las pruebas de las cuatro partes juntas para confirmar que todo funcionara.

### Asignación automática de turnos

En esta etapa también consideramos que un turno nuevo pasara directamente a la primera ventanilla libre. Al revisar la ERS vimos que esto contradice el caso CV-01 y lo que aclaró el profesor: es el cajero quien indica cuándo termina una atención y cuándo recibe al siguiente. Por ello mantuvimos los botones *Asignar siguiente* y *Finalizar* en cada ventanilla.

## 4. Entorno de trabajo y cambios respecto a la ADA-08

Las herramientas que usamos durante el desarrollo fueron las siguientes:

| Herramienta | Uso en el proyecto |
|---|---|
| Git y GitHub | Control de versiones, ramas por integrante y *pull requests* |
| Visual Studio Code con *Extension Pack for Java* | Desarrollo, ejecución de la aplicación y de las pruebas |
| Java 17 | Lenguaje del proyecto |
| Apache Maven | Compilación, gestión de dependencias y ejecución de `mvn test` |
| JUnit 5 | Pruebas unitarias y de integración |
| Swing | Interfaz gráfica (incluida en Java) |
| Asistentes de IA (Claude, ChatGPT y Gemini) | Apoyo para el código, las pruebas y la documentación (sección 6) |

### Cambios respecto a la ADA-08

El entorno final no fue exactamente el que planeamos en la ADA-08. En aquella actividad elegimos IntelliJ IDEA como entorno principal y VS Code solo para la documentación y los cambios rápidos; sin embargo, todos terminamos programando en VS Code con el *Extension Pack for Java*, ya que con él pudimos compilar con Maven y correr las pruebas de JUnit sin problemas. Por eso el README y las capturas de las pruebas se hicieron en VS Code.

Tampoco utilizamos Jira. Como cada integrante tenía asignada una parte completa del sistema, el seguimiento lo llevamos con las ramas y los *pull requests* de GitHub. Esa es la razón de que las ramas tengan el nombre de cada integrante y no la clave de una tarea, como se había propuesto (por ejemplo, `APP-12-login`).

Asimismo, no configuramos GitHub Actions ni CodeQL. Las partes se entregaron entre el 29 y el 30 de noviembre, y el proyecto compiló completo en `main` hasta el commit `f96457a`, al final del 30 de noviembre. Antes de ese punto, un flujo automático habría fallado en cada *pull request* por los errores de integración descritos en la sección 3, y después ya no quedaba tiempo para configurarlo y probarlo antes de la fecha de entrega. Por ello decidimos dedicar ese tiempo a corregir la integración y a verificar el proyecto de forma local con `mvn test`, cuyos resultados se documentan en `ResultadosPruebas.md`.

En el caso de Astah, en la ADA-08 planeamos elaborar los diagramas antes de programar y guardarlos en `docs`. Al iniciar el proyecto definimos la división en capas directamente a partir de la ERS (sección 1), y cada integrante desarrolló su parte con base en esa división y en los requisitos asignados. Como los paquetes y sus responsabilidades quedaron claros de esa forma, priorizamos el código y las pruebas sobre los diagramas; la organización del sistema se describe en la sección *Estructura del proyecto* del README.

Por último, en la ADA-08 acordamos que cada *pull request* lo aceptaría un integrante distinto de su autor. Todos los *pull requests* los integró Christian, que administraba el repositorio, por lo que el de la Parte 3, que era suya, no cumplió esa condición.

## 5. Aportaciones de cada integrante

| Integrante | Parte | Aportaciones principales | Evidencia |
|---|---|---|---|
| Samuel Abraham Cauich Salazar | 1. Dominio | Clases `Turno`, `EstadoTurno`, `Ventanilla`, `GestorTurnos` y excepciones del dominio; pruebas de dominio y casos CV-01 a CV-03 | Commit `bca542d` (*archivos de dominio*), rama `samuel-cauich`, integración `327964d` |
| Oscar de la Rosa García | 2. Persistencia y validación | `RepositorioArchivoTexto`, `ValidadorEstado`, `ValidadorEntradas` y sus pruebas | Commits `f625696`, `250240a`, `317f72f`, `484a40a`, rama `oscar-delarosa`, integración `fc21e64` |
| Christian Alexander Vargas Llanes | 3. Servicio y tareas del equipo | `ServicioTurnos`, `ResultadoOperacion`, `CatalogoMensajes` y sus pruebas; creación del repositorio; revisión y aceptación de los *pull requests*; integración y corrección de errores; README y documentación de la entrega | Commits `8eb76e2`, `acdd669`, `b0b2c47`, integraciones `327964d`, `fbab74d`, `0c832a6`, `fc21e64`, `f96457a` |
| Amauri Yael Sandoval Fuentes | 4. Interfaz y aplicación | `PantallaPrincipal` en Swing, `ConsultaTurnos`, `Confirmador`, `FormateadorEstado`, `Aplicacion` y pruebas de interfaz e integración | Commit `088ee71`, rama `feature/parte4-interfaz-aplicacion`, integración `fbab74d` |

## 6. Uso y validación de inteligencia artificial

Cada integrante usó el asistente de inteligencia artificial que eligió en la ADA-08: Amauri utilizó Gemini, Samuel utilizó ChatGPT, y Christian y Oscar utilizaron Claude. Ninguna respuesta se subió sin revisarla antes y sin correr las pruebas. La siguiente tabla resume las tareas en las que nos apoyamos en la IA y la forma en que revisamos el resultado:

| Tarea | Apoyo de la IA | Revisión del equipo |
|---|---|---|
| Planeación | Sugerencia para dividir el sistema en cuatro partes | Ajustamos la división y asignamos una parte a cada integrante |
| Integración | Localizar los errores de compilación al unir las partes y adaptar el servicio y la persistencia a la versión final del dominio | Compilamos el proyecto y corrimos las pruebas de todas las partes |
| Revisión contra la ERS | Señaló que la asignación automática contradecía el caso CV-01, que un archivo modificado a mano podía repetir identificadores y que las transiciones de `Turno` se podían llamar desde fuera del dominio | Comparamos cada punto con la ERS y agregamos una prueba por cada corrección |
| Pruebas | Ideas de pruebas adicionales: casos CV-04 a CV-06, rendimiento con 200 turnos y validación de identificadores | Corrimos `mvn test` y revisamos que cada prueba comprobara lo que indica su nombre |
| Documentación | Borradores del README, la matriz de cumplimiento, los resultados de pruebas y la revisión de calidad | Corregimos la redacción y verificamos que las clases y pruebas mencionadas existieran en el código |
