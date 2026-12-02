# Revisión final de calidad

**Proyecto:** Sistema de Gestión de Turnos (SGT)
**Asignatura:** Construcción de Software — Actividad 9

## 1. Cómo hicimos la revisión

Una vez integradas las cuatro partes, revisamos el código completo para comprobar que siguiera el estándar acordado e identificar oportunidades de refactorización. Conforme a lo indicado en la actividad, los hallazgos se registran **sin aplicarlos** al código entregado.

Para cada paquete seguimos el diagnóstico visto en la Unidad 2. Elegimos una operación, leímos los métodos que llama y anotamos el comportamiento que debe conservarse: resultados, cambios de estado, mensajes y excepciones. Después identificamos los problemas de diseño que indican la necesidad de refactorizar (duplicación, complejidad excesiva, baja cohesión, acoplamiento alto, interfaces inconsistentes y código muerto) y relacionamos cada candidato con una técnica del catálogo de Fowler y con las pruebas que comprobarían que el comportamiento externo no cambia.

Consideramos refactorización únicamente a los cambios que no alteran el resultado de la ejecución. Las mejoras que sí modifican lo que ve el usuario, o que dependen de herramientas, se registran por separado en la sección 4.4.

## 2. Estándar de codificación

Seguimos **Google Java Style** con dos ajustes que acordamos: sangría de 4 espacios y líneas de máximo 120 caracteres. En la revisión comprobamos que:

- los nombres de clases, métodos y variables están en español y describen su propósito;
- cada archivo contiene una sola clase pública y los imports están ordenados, sin comodines;
- las constantes usan mayúsculas y las clases tienen una responsabilidad principal;
- los comentarios aparecen solo donde la lógica no es evidente (por ejemplo, la escritura en archivo temporal o la reversión cuando falla el guardado);
- las excepciones del dominio llevan mensajes que el operador puede entender.

Esta verificación la hicimos de forma manual, ya que no configuramos una herramienta automática (ver sección 4.4).

## 3. Aspectos bien resueltos

El paquete `dominio` no conoce Swing ni el archivo de datos, por lo que sus reglas se prueban sin abrir la ventana. Ninguna operación rechazada deja cambios a medias, y las pruebas lo comprueban comparando el estado antes y después del rechazo.

Las cuatro operaciones del servicio pasan por el mismo método (`ServicioTurnos.ejecutar`), así que el manejo de un fallo de guardado está escrito una sola vez. Las transiciones de `Turno` solo pueden llamarse desde el paquete `dominio` y el gestor entrega copias de los turnos, por lo que otras clases no pueden modificarlos sin pasar por sus reglas. Por último, durante la integración eliminamos el código de ejemplo con el que se creó el repositorio (`Main`, `MainTest` y `DividirTest`).

## 4. Oportunidades de refactorización

### 4.1 Refactorizaciones propuestas

| # | Problema detectado | Ubicación | Técnica | Propuesta | Pruebas que protegen el comportamiento |
|---|---|---|---|---|---|
| 1 | Acoplamiento alto. Existe una dependencia circular entre paquetes: `Aplicacion` usa `interfaz.PantallaPrincipal` y `PantallaPrincipal` usa `aplicacion.ConsultaTurnos`. | `aplicacion/ConsultaTurnos`, `interfaz/PantallaPrincipal` | Move Class | Mover `ConsultaTurnos` y sus registros al paquete `servicio` y actualizar los imports. El paquete `aplicacion` quedaría solo como punto de arranque y las dependencias volverían a ir en un solo sentido. | `IntegracionFlujoCompletoTest`, `FormateadorYConfirmacionTest` |
| 2 | Clase grande y método largo. `PantallaPrincipal` tiene 280 líneas y su constructor ocupa cerca de 70: arma los paneles, crea las tablas, configura el área de mensajes y conecta los eventos. | `interfaz/PantallaPrincipal` | Extract Method, Extract Class | Dividir el constructor en `crearPanelOperaciones()`, `crearPanelTablas()` y `crearAreaMensajes()`. En un segundo paso, extraer `PanelVentanilla` (botones de cada ventanilla) y `RenderizadorEstado` (colores del historial) como clases propias. | `FormateadorYConfirmacionTest` (4 pruebas) y recorrido de la pantalla |
| 3 | Interfaz inconsistente. El estado viaja como texto: `ConsultaTurnos` entrega la etiqueta ("En espera") y `FormateadorEstado.formatearTexto` la vuelve a buscar recorriendo `EstadoTurno.values()`; `colorApoyo` compara cadenas. | `aplicacion/ConsultaTurnos`, `interfaz/FormateadorEstado` | Replace Type Code with Class, Substitute Algorithm | Que `RegistroHistorial` guarde el `EstadoTurno` en lugar de un `String`, que la tabla use `FormateadorEstado.formatear(EstadoTurno)` (hoy solo lo usan las pruebas) y que `colorApoyo` reciba el enum. Con ello desaparece la búsqueda de `formatearTexto`. | `FormateadorYConfirmacionTest#formateaTodosLosEstadosVisibles`, `GestorTurnosTest#historialIncluyeTodosLosEstados` |
| 4 | Duplicación e interfaz inconsistente. `iniciarAtencion`, `finalizar` y `cancelar` repiten la misma comprobación del estado, pero las dos primeras lanzan `IllegalStateException` y la tercera `TurnoNoCancelableException`. | `dominio/Turno` | Extract Method | Extraer la comprobación a un método privado `validarTransicion` y sustituir las `IllegalStateException` por una excepción del dominio, como ya ocurre en `cancelar`. `GestorTurnos` valida antes de invocar las transiciones, por lo que el cambio no es visible fuera del paquete. | `TurnoTest` (12 pruebas), `GestorTurnosTest` |
| 5 | Código muerto. Dos métodos no se usan en el código principal y solo los invocan las pruebas: `EstadoTurno.esTerminal()` y `FormateadorEstado.formatear(EstadoTurno)`. | `dominio/EstadoTurno`, `interfaz/FormateadorEstado` | Eliminación de código muerto | Eliminar `esTerminal()` junto con `EstadoTurnoTest#soloAtendidoYCanceladoSonTerminales`, que solo existe para probarlo. `formatear(EstadoTurno)` no se eliminaría, porque con la refactorización 3 pasaría a ser el método que usa la tabla del historial. | El resto de las pruebas debe seguir aprobando |
| 6 | Método redundante. `GestorTurnos.exportar()` únicamente devuelve `consultarHistorial()`, de modo que hay dos nombres para la misma operación. | `dominio/GestorTurnos`, `servicio/ServicioTurnos` | Inline Method | Reemplazar las llamadas a `exportar()` por `consultarHistorial()` en `ServicioTurnos` y en las pruebas, y eliminar `exportar()`. | `ServicioTurnosTest` (16 pruebas), `CasosReferenciaCv07a09Test` |
| 7 | Método en la clase incorrecta. `ValidadorEstado` depende de `GestorTurnos` solo para llamar a `generarId`, aunque la regla que relaciona identificador y secuencia pertenece al turno. | `dominio/GestorTurnos`, `persistencia/ValidadorEstado` | Move Method | Mover `generarId` a `Turno` como método estático y actualizar sus dos llamadas. Descartamos crear una clase `IdTurno`, porque una clase nueva para un solo método sería ingeniería excesiva. | `ValidadorEstadoTest#idQueNoCorrespondeASuSecuenciaSeRechaza`, `GestorTurnosTest#registrarVariosTurnosGeneraIdsUnicos` |

Los dos métodos sin uso del punto 5 se detectaron en la revisión final, después de ejecutar las pruebas y registrar la evidencia de `ResultadosPruebas.md`. Decidimos no eliminarlos en esta entrega por dos razones. La primera es que la actividad pide registrar los hallazgos de la revisión sin modificar el código para atenderlos. La segunda es que cada método tiene pruebas que lo verifican, por lo que eliminarlos implicaba también modificar o retirar esas pruebas y volver a generar la evidencia de ejecución.

### 4.2 Grandes refactorizaciones

Revisamos también si el sistema presentaba alguno de los cuatro problemas de diseño que atienden las grandes refactorizaciones, y concluimos que ninguna está justificada.

*Separate Domain from Presentation* no es necesaria, porque la separación ya existe: las reglas están en `GestorTurnos` y `Turno`, y la pantalla solo llama al servicio y muestra la respuesta. Las 26 pruebas de `GestorTurnosTest` ejecutan esas reglas sin abrir la interfaz.

*Extract Hierarchy*, que en este caso equivaldría a crear una clase por cada valor de `EstadoTurno`, la descartamos. Solo hay tres transiciones y cada una depende de una condición simple, de modo que cuatro clases nuevas no representarían una variación real de comportamiento.

*Tease Apart Inheritance* y *Convert Procedural Design to Objects* no aplican. Las únicas jerarquías del proyecto son las excepciones, que varían en un solo criterio, y los datos de cada turno ya están junto al comportamiento que los modifica.

### 4.3 Refactorizaciones evaluadas y descartadas

La secuencia se valida tanto en `GestorTurnos.restaurar` como en `ValidadorEstado`. Aunque es una duplicación, decidimos conservarla: el dominio protege su propia regla sin depender de que quien lo llama haya validado antes, y eliminarla de cualquiera de los dos lugares debilitaría esa protección.

Cada operación copia la lista completa de turnos para poder revertirla y el repositorio reescribe el archivo entero. Con 200 turnos el peor caso medido fue de 33 ms, frente a un límite de 2000 ms. Un guardado incremental agregaría complejidad sin una mejora que la justifique, y sustituir el archivo por una base de datos sería un cambio de tecnología, no una refactorización.

### 4.4 Mejoras que no son refactorizaciones

Durante la revisión encontramos tres mejoras que no registramos como refactorizaciones, porque cambian lo que observa el usuario o dependen de una herramienta:

| Mejora | Ubicación | Motivo por el que no es refactorización |
|---|---|---|
| Validar el identificador antes de pedir la confirmación de cancelación, para preguntar por `T001` en lugar de por el texto escrito (`t1`) | `interfaz/PantallaPrincipal` | Cambia el mensaje que ve el usuario |
| Mostrar solo la hora (`HH:mm:ss`) o ensanchar la columna de fecha del historial, que se corta con el tamaño de ventana por defecto | `interfaz/PantallaPrincipal` | Cambia la presentación de la tabla |
| Agregar el plugin de Checkstyle con la configuración de Google, ajustada a 4 espacios y 120 columnas | `pom.xml` | Automatiza la verificación del estándar, pero no modifica el código |

## 5. Forma de aplicarlas

Si aplicáramos estas refactorizaciones, lo haríamos una por una y en pasos pequeños, sin mezclarlas con funcionalidades nuevas. Antes y después de cada paso ejecutaríamos `mvn test` para confirmar que las 95 pruebas siguen aprobando, y haríamos un commit por paso para poder regresar a un estado funcional si algo falla. Empezaríamos por las de menor riesgo (6, 5 y 7), que tocan pocas líneas, y después seguiríamos con la 3, la 4, la 1 y la 2, que afectan a más clases.

## 6. Conclusión

Consideramos que el código cumple las reglas de la ERS, y las pruebas automatizadas lo respaldan, incluidos los rechazos y los casos límite. Los hallazgos registrados corresponden a mantenibilidad y legibilidad, no a errores de funcionamiento. Los de mayor prioridad son el **1** (dependencia circular), el **2** (clase de la interfaz demasiado grande) y el **3** (estado como texto), porque son los que más afectan a la separación de responsabilidades. Ninguno de ellos se aplicó en esta entrega.
