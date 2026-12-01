# Revisión final de calidad

**Proyecto:** Sistema de Gestión de Turnos (SGT)
**Asignatura:** Construcción de Software — Actividad 9

## 1. Cómo hicimos la revisión

Una vez integradas las cuatro partes, revisamos el código completo para comprobar que siguiera el estándar acordado e identificar oportunidades de mejora. Conforme a lo indicado en la actividad, los hallazgos se registran **sin aplicarlos** al código entregado.

Revisamos cada paquete buscando duplicación, responsabilidades mezcladas, dependencias innecesarias, código sin uso y detalles de legibilidad. También tomamos en cuenta lo que observamos al usar la aplicación durante las pruebas.

## 2. Estándar de codificación

Seguimos **Google Java Style** con dos ajustes que acordamos: sangría de 4 espacios y líneas de máximo 120 caracteres. En la revisión comprobamos que:

- los nombres de clases, métodos y variables están en español y describen su propósito;
- cada archivo contiene una sola clase pública y los imports están ordenados, sin comodines;
- las constantes usan mayúsculas y las clases tienen una responsabilidad principal;
- los comentarios aparecen solo donde la lógica no es evidente (por ejemplo, la escritura en archivo temporal o la reversión cuando falla el guardado);
- las excepciones del dominio llevan mensajes que el operador puede entender.

Esta verificación la hicimos de forma manual, ya que no configuramos una herramienta automática (ver hallazgo 10).

## 3. Lo que consideramos bien resuelto

- **Separación de capas.** El paquete `dominio` no conoce Swing ni el archivo de datos, por eso sus reglas se prueban sin abrir la ventana.
- **Validar antes de modificar.** Ninguna operación rechazada deja cambios a medias; las pruebas comparan el estado antes y después del rechazo.
- **Un solo punto para guardar y revertir.** Las cuatro operaciones del servicio pasan por el mismo método (`ServicioTurnos.ejecutar`), así que el manejo de fallos de guardado no está repetido.
- **Encapsulamiento del turno.** Las transiciones de `Turno` solo pueden llamarse desde el paquete `dominio`, y el gestor entrega copias, por lo que otras clases no pueden modificar un turno sin pasar por sus reglas.
- **Sin funciones fuera de alcance.** Durante la integración eliminamos el código de ejemplo inicial (`Main`, `MainTest`, `DividirTest`).

## 4. Hallazgos y oportunidades de refactorización

| # | Hallazgo | Dónde | Por qué importa | Refactorización que proponemos |
|---|---|---|---|---|
| 1 | **Dependencia circular entre paquetes.** `aplicacion` usa `interfaz.PantallaPrincipal` y, a su vez, `interfaz` usa `aplicacion.ConsultaTurnos`. | `aplicacion/ConsultaTurnos`, `interfaz/PantallaPrincipal` | Las dependencias dejan de ir en un solo sentido y un cambio en un paquete obliga a revisar el otro. | Mover `ConsultaTurnos` al paquete `servicio` y dejar `aplicacion` solo como punto de arranque. |
| 2 | **`PantallaPrincipal` concentra muchas tareas** (cerca de 280 líneas): arma los paneles, conecta los eventos, actualiza las tablas y define el renderizador de colores. | `interfaz/PantallaPrincipal` | Es la clase más larga del proyecto y la más difícil de leer completa. | Extraer un `PanelVentanilla` con los botones de cada ventanilla y un `RenderizadorEstado` para la tabla del historial. |
| 3 | **El estado viaja como texto.** `ConsultaTurnos` entrega la etiqueta ("En espera") y `FormateadorEstado` vuelve a buscarla entre los valores del enum; `colorApoyo` compara cadenas en español. Además, `FormateadorEstado.formatear(EstadoTurno)` solo se usa en pruebas. | `aplicacion/ConsultaTurnos`, `interfaz/FormateadorEstado` | Si se cambia una etiqueta, el color deja de aplicarse sin que nada falle de forma visible. | Que `ConsultaTurnos` entregue el `EstadoTurno` y que el formateador trabaje directamente con el enum. |
| 4 | **Excepciones distintas para casos parecidos.** En `Turno`, `iniciarAtencion` y `finalizar` lanzan `IllegalStateException` y `cancelar` lanza `TurnoNoCancelableException`. | `dominio/Turno` | No afecta el funcionamiento porque `GestorTurnos` valida antes, pero el criterio no es uniforme. | Usar excepciones del dominio en las tres transiciones, o documentar que las dos primeras representan errores de programación. |
| 5 | **Método sin uso en el código principal.** `EstadoTurno.esTerminal()` solo se utiliza en las pruebas; `Turno` expresa la misma idea comparando estados. | `dominio/EstadoTurno`, `dominio/Turno` | Hay dos formas de decir lo mismo. | Que `Turno` use `estado.esTerminal()` donde corresponda, o eliminar el método. |
| 6 | **La persistencia depende de un detalle del dominio.** `ValidadorEstado` llama a `GestorTurnos.generarId` para comprobar que el identificador corresponda a la secuencia. | `persistencia/ValidadorEstado`, `dominio/GestorTurnos` | La regla del formato del identificador queda dentro del gestor, que tiene otras responsabilidades. | Llevar el formato a un pequeño tipo del dominio (por ejemplo, `IdTurno`) que usen tanto el gestor como el validador. |
| 7 | **La secuencia se valida en dos lugares.** Tanto `GestorTurnos.restaurar` como `ValidadorEstado` revisan que ningún turno supere la última secuencia. | `dominio/GestorTurnos`, `persistencia/ValidadorEstado` | Es una duplicación menor que decidimos mantener como validación adicional del dominio. | Mantenerla y dejar documentado en `ValidadorEstado` que el dominio también protege esa regla. |
| 8 | **Cada operación copia y reescribe todo.** El servicio copia la lista completa para poder revertir y el repositorio reescribe el archivo entero. | `servicio/ServicioTurnos`, `persistencia/RepositorioArchivoTexto` | Con 200 turnos el peor caso medido fue de 33 ms; sin embargo, el costo aumenta conforme crece el historial. | Con el alcance actual no lo consideramos necesario. Si el historial creciera considerablemente, podría sustituirse por una base de datos local con transacciones. |
| 9 | **La confirmación de cancelación muestra el texto tal como se escribió.** Si se escribe `t1` o `abc`, primero se pide confirmar y después se valida el formato. | `interfaz/PantallaPrincipal` | No provoca errores, pero el usuario puede confirmar un identificador que después se rechaza. | Normalizar y validar el identificador antes de mostrar la confirmación (por ejemplo, preguntar por `T001`). |
| 10 | **El estándar no se verifica de forma automática.** | `pom.xml` | La uniformidad depende de la revisión manual de cada integrante. | Agregar el plugin de Checkstyle con la configuración de Google, ajustada a 4 espacios y 120 columnas. |
| 11 | **La fecha del historial se corta** con el tamaño de ventana por defecto. | `interfaz/PantallaPrincipal` | Es solo visual, pero obliga a ensanchar la columna para leer la hora. | Mostrar únicamente la hora (`HH:mm:ss`) en las tablas o asignar más ancho a esa columna. |

## 5. Conclusión

Consideramos que el código cumple las reglas de la ERS, y las pruebas automatizadas lo respaldan, incluidos los rechazos y los casos límite. Los hallazgos registrados corresponden a mantenibilidad y legibilidad, no a errores de funcionamiento. En una siguiente iteración atenderíamos primero el **1** (dependencia circular), el **3** (estado como texto) y el **10** (automatizar el estándar). Ninguno de ellos se aplicó en esta entrega.
