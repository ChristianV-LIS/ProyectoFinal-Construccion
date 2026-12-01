# Matriz de cumplimiento de requisitos

**Proyecto:** Sistema de Gestión de Turnos (SGT)

## 1. Propósito

En este documento el equipo relaciona cada requisito de la especificación con el componente del sistema que lo implementa y con la evidencia que permite verificarlo. La mayor parte de la evidencia corresponde a pruebas unitarias y de integración escritas con JUnit 5; cuando un requisito no puede comprobarse de forma automática, se indica que su verificación se realiza mediante inspección o durante la demostración.

Las pruebas se identifican con el formato `Clase#método` y se encuentran en `src/test/java/`.

**Criterios de estado utilizados:**

- **Cumple:** el requisito está implementado y existe al menos una prueba automatizada que lo verifica.
- **Cumple (inspección):** el requisito está implementado y su verificación se realiza revisando la interfaz, el código o el repositorio.
- **Pendiente:** el requisito está implementado, pero falta registrar una evidencia que depende del equipo de la demostración.

## 2. Requisitos funcionales

| ID | Requisito | Componente que lo implementa | Evidencia de verificación | Estado |
|---|---|---|---|---|
| RF-01 | Consultar el estado de las ventanillas | `GestorTurnos.consultarVentanillas`, tabla *Ventanillas* de `PantallaPrincipal` | `GestorTurnosTest#ventanillasInicialesLibres`, `#ventanillaOcupadaSeReflejaEnConsulta` | Cumple |
| RF-02 | Registrar un turno en estado En espera y sin ventanilla | `GestorTurnos.registrarTurno`, `ServicioTurnos.registrar`, botón *Registrar turno* | `GestorTurnosTest#registrarTurnoCreaTurnoEnEspera`, `#registrarVariosTurnosGeneraIdsUnicos`; `ServicioTurnosTest#registrarGuardaYConfirma` | Cumple |
| RF-03 | Consultar la fila en orden FIFO con ID y fecha/hora | `GestorTurnos.consultarFila`, tabla *Fila en espera* | `GestorTurnosTest#filaSeOrdenaPorSecuencia`, `#filaExcluyeAsignadosYCancelados` | Cumple |
| RF-04 | Asignar el siguiente turno desde una ventanilla libre | `GestorTurnos.asignarSiguiente`, botón *Asignar siguiente* de cada ventanilla | `GestorTurnosTest#asignarSiguienteRespetaFifo`, `#ventanillaLiberadaRecibeSiguienteTurno`; `EscenariosVerificacionDominioTest#cv01AsignacionDesdeVentanillasDistintas` | Cumple |
| RF-05 | Rechazar una asignación no válida | `VentanillaOcupadaException`, `SinTurnosEnEsperaException`, `VentanillaInexistenteException` | `GestorTurnosTest#asignarEnVentanillaOcupadaSeRechaza`, `#asignarSinTurnosSeRechaza`, `#asignarVentanillaInexistenteSeRechaza`; `EscenariosVerificacionDominioTest#cv02RechazoSobreVentanillaOcupada`, `#cv03SinCuartaAtencion` | Cumple |
| RF-06 | Finalizar la atención en una ventanilla | `GestorTurnos.finalizarAtencion`, botón *Finalizar* de cada ventanilla | `GestorTurnosTest#finalizarAtencionLiberaVentanilla`; `ServicioTurnosTest#finalizarNoAsignaAutomaticamente`; `EscenariosVerificacionDominioTest#cv04FinalizarYAsignarDeNuevoDesdeLaMismaVentanilla` | Cumple |
| RF-07 | Rechazar una finalización no válida | `VentanillaLibreException`, `VentanillaInexistenteException` | `GestorTurnosTest#finalizarEnVentanillaLibreSeRechaza`, `#finalizarVentanillaInexistenteSeRechaza`; `ServicioTurnosTest#finalizarEnVentanillaLibreSeRechazaConMensajeClaro` | Cumple |
| RF-08 | Cancelar un turno que se encuentra En espera | `GestorTurnos.cancelarTurno`, campo de ID y botón *Cancelar* | `GestorTurnosTest#cancelarTurnoEnEsperaLoConservaEnHistorial`, `#asignarOmiteTurnoCancelado`; `EscenariosVerificacionDominioTest#cv05CancelarT2EnEsperaYLaAsignacionLoOmite` | Cumple |
| RF-09 | Rechazar una cancelación no válida | `TurnoNoEncontradoException`, `TurnoNoCancelableException` | `GestorTurnosTest#cancelarTurnoInexistenteSeRechaza`, `#cancelarTurnoNoPendienteSeRechaza`; `EscenariosVerificacionDominioTest#cv06CancelarTurnoEnAtencionSeRechaza` | Cumple |
| RF-10 | Consultar el historial de turnos | `GestorTurnos.consultarHistorial`, tabla *Historial* | `GestorTurnosTest#historialIncluyeTodosLosEstados`; `IntegracionFlujoCompletoTest#recorridoCompletoYReinicioDesdeArchivo` | Cumple |
| RF-11 | Guardar y recuperar la información al reiniciar | `RepositorioArchivoTexto`, `GestorTurnos.restaurar` | `RepositorioArchivoTextoTest#guardarYCargarConservaLosCuatroEstados`; `CasosReferenciaCv07a09Test#cv07AlReiniciarSeRecuperaTodo`, `#cv08TrasReiniciarNoSeReutilizaNingunId` | Cumple |
| RF-12 | Informar el resultado de cada operación sin indicar éxito cuando el guardado falla | `ResultadoOperacion`, `CatalogoMensajes`, área *Mensajes del sistema* | `ServicioTurnosTest#siFallaElGuardadoNoSeAnunciaExitoYSeRevierte`; `CatalogoMensajesTest#elErrorDeGuardadoDejaClaroQueNoSeAplicoElCambio` | Cumple |

## 3. Reglas de negocio

| ID | Regla | Componente que la implementa | Evidencia de verificación | Estado |
|---|---|---|---|---|
| RN-01 | Existe una sola cola FIFO, sin prioridades | `GestorTurnos` (lista única de turnos) | `GestorTurnosTest#asignarSiguienteRespetaFifo` | Cumple |
| RN-02 | El orden FIFO se determina por la secuencia, no por el ID ni por la hora | Comparador `POR_SECUENCIA` en `GestorTurnos` | `GestorTurnosTest#filaSeOrdenaPorSecuencia` | Cumple |
| RN-03 | Solo existen las ventanillas V01, V02 y V03 | Constante `GestorTurnos.VENTANILLAS` | `GestorTurnosTest#asignarVentanillaInexistenteSeRechaza`; `ValidadorEstadoTest#ventanillaInexistenteSeRechaza` | Cumple |
| RN-04 | Una ventanilla atiende como máximo un turno a la vez | Validación previa en `GestorTurnos.asignarSiguiente` | `GestorTurnosTest#asignarEnVentanillaOcupadaSeRechaza`, `#tresVentanillasOcupadasNoPermitenCuartaAtencion` | Cumple |
| RN-05 | Un turno no puede estar en dos ventanillas | `Turno.iniciarAtencion` solo procede desde En espera | `TurnoTest#iniciarAtencionDesdeOtroEstadoSeRechaza` | Cumple |
| RN-06 | La asignación inicia la atención del turno | `Turno.iniciarAtencion` | `TurnoTest#iniciarAtencionAsignaVentanilla` | Cumple |
| RN-07 | Solo se cancelan turnos En espera | `Turno.cancelar` | `TurnoTest#cancelarTurnoEnAtencionSeRechaza`, `#cancelarTurnoTerminalSeRechaza` | Cumple |
| RN-08 | Solo se finalizan turnos En atención | `Turno.finalizar` | `TurnoTest#finalizarDesdeOtroEstadoSeRechaza` | Cumple |
| RN-09 | Los estados Atendido y Cancelado son terminales y permanecen en el historial | `Turno`, `GestorTurnos.consultarHistorial` | `TurnoTest#turnoTerminalNoVuelveAEnAtencion`; `GestorTurnosTest#historialIncluyeTodosLosEstados` | Cumple |
| RN-10 | Con la fila vacía, la asignación se rechaza sin alterar los datos | `SinTurnosEnEsperaException` | `GestorTurnosTest#asignarSinTurnosSeRechaza`; `ServicioTurnosTest#unRechazoDelDominioNoSeGuarda` | Cumple |

Además de estas reglas, el equipo protegió dos invariantes del dominio: las transiciones de estado de `Turno` solo pueden invocarse desde el paquete `dominio`, y los identificadores no se reutilizan aun cuando el archivo de datos haya sido modificado manualmente (`ValidadorEstadoTest#idQueNoCorrespondeASuSecuenciaSeRechaza`).

## 4. Requisitos de interfaz y de datos

| ID | Requisito | Componente que lo implementa | Evidencia de verificación | Estado |
|---|---|---|---|---|
| RI-01 | La interfaz ofrece controles para todas las operaciones | `PantallaPrincipal` | `FormateadorYConfirmacionTest#cadaVentanillaTieneSusBotonesYLosIntentosInvalidosSeExplican`; recorrido durante la demostración | Cumple |
| RI-02 | Las vistas se actualizan después de cada operación y no se contradicen | `PantallaPrincipal.actualizarPantalla` | `FormateadorYConfirmacionTest#cadaVentanillaTieneSusBotonesYLosIntentosInvalidosSeExplican`; recorrido durante la demostración | Cumple |
| RI-03 | Las acciones se identifican en español como *Asignar siguiente*, *Finalizar* y *Cancelar* | `PantallaPrincipal` | Revisión de la interfaz | Cumple (inspección) |
| RD-01 | La información se almacena de forma local | `RepositorioArchivoTexto` sobre `datos/turnos.sgt` | `RepositorioArchivoTextoTest#sinArchivoSeArrancaVacio`, `#guardarYCargarConservaLosCuatroEstados` | Cumple |
| RD-02 | Un fallo de guardado no deja información parcialmente aplicada | `ServicioTurnos.ejecutar` (copia y restauración del estado); escritura en archivo temporal | `CasosReferenciaCv07a09Test#cv09SiFallaElGuardadoNoQuedanDatosParciales`; `ServicioTurnosTest#siFallaElGuardadoAlAsignarElTurnoSigueEnEspera`, `#siFallaElGuardadoAlFinalizarElTurnoSigueEnAtencion`, `#siFallaElGuardadoAlCancelarElTurnoSigueEnLaFila`; `RepositorioArchivoTextoTest#guardarReemplazaSinDejarTemporales` | Cumple |
| RD-03 | Un archivo dañado se informa y no se sobrescribe | `RepositorioArchivoTexto.cargarEn`, `ValidadorEstado`, `Aplicacion.main` | `RepositorioArchivoTextoTest#archivoDanadoSeReportaYNoSeSobrescribe`, `#archivoSinEncabezadoSeReporta`, `#lineaConCamposIncorrectosSeReporta`; `ValidadorEstadoTest` (7 pruebas) | Cumple |

## 5. Requisitos no funcionales

| ID | Requisito | Componente que lo implementa | Evidencia de verificación | Estado |
|---|---|---|---|---|
| RNF-U01 | El usuario opera el sistema sin conocer comandos internos | `PantallaPrincipal` | Recorrido de las operaciones durante la demostración | Cumple (inspección) |
| RNF-U02 | Los mensajes indican la causa y el elemento implicado | Excepciones del dominio, `CatalogoMensajes` | `ServicioTurnosTest#elMensajeDeErrorMencionaElTurnoImplicado`, `#ventanillaInexistenteOMalEscritaSeRechaza`; `CatalogoMensajesTest#losMensajesDeExitoIncluyenElTurnoYLaVentanilla` | Cumple |
| RNF-U03 | El estado se comunica con texto y no solo con color | `FormateadorEstado`, tabla *Historial* | `FormateadorYConfirmacionTest#formateaTodosLosEstadosVisibles`; revisión de la interfaz | Cumple |
| RNF-U04 | Se solicita confirmación antes de cancelar un turno | `Confirmador`, `ConfirmadorDialogo` | `FormateadorYConfirmacionTest#cancelarRespetaConfirmadorCuandoRespondeNoYCuandoRespondeSi`, `#cancelarConCampoVacioNoPideConfirmacion` | Cumple |
| RNF-S01 | Las reglas se validan en el dominio y no solo en la interfaz | `GestorTurnos`, `Turno` | Las pruebas del paquete `dominio` se ejecutan sin la interfaz gráfica | Cumple |
| RNF-S02 | El repositorio no contiene claves ni información privada | Repositorio completo | Revisión del repositorio por el equipo | Cumple (inspección) |
| RNF-S03 | El sistema opera de forma local | Aplicación sin conexiones de red | Revisión del código | Cumple (inspección) |
| RNF-S04 | Las entradas del usuario se validan antes de procesarse | `ValidadorEntradas` | `ValidadorEntradasTest` (6 pruebas con entradas vacías, mal escritas y demasiado largas) | Cumple |
| RNF-M01 | Las responsabilidades están separadas en capas | Paquetes `dominio`, `servicio`, `persistencia`, `validacion`, `interfaz` y `aplicacion` | El dominio no depende de la interfaz ni del almacenamiento; ver sección *Estructura del proyecto* del README | Cumple |
| RNF-M02 | El código sigue un estándar identificado | Todo el código fuente | Google Java Style con sangría de 4 espacios y líneas de máximo 120 caracteres, revisado por el equipo | Cumple (inspección) |
| RNF-M03 | Existen pruebas automatizadas | `src/test/java` | `mvn test`: 95 pruebas | Cumple |
| RNF-M04 | Existe documentación para preparar, ejecutar y probar el sistema | `README.md` | Instrucciones de ejecución, pruebas y decisiones técnicas | Cumple |
| RNF-M05 | Se realiza una revisión final de calidad | `docs/RevisionCalidad.md` | Hallazgos y oportunidades de refactorización registrados sin aplicarse | Cumple |
| RNF-R01 | La información se recupera después de un reinicio | `RepositorioArchivoTexto` | `CasosReferenciaCv07a09Test#cv07AlReiniciarSeRecuperaTodo`; `IntegracionFlujoCompletoTest#recorridoCompletoYReinicioDesdeArchivo` | Cumple |
| RNF-R02 | Una operación rechazada no modifica la información | Validación previa a cualquier cambio en `GestorTurnos` | `GestorTurnosTest#restaurarInvalidoConservaEstadoActual`; `EscenariosVerificacionDominioTest#cv02RechazoSobreVentanillaOcupada`, `#cv06CancelarTurnoEnAtencionSeRechaza` | Cumple |
| RNF-P01 | Con 200 turnos, cada operación responde en no más de 2 segundos | Flujo completo con guardado en archivo | `PruebaRendimientoTest#cadaOperacionRespondeEnMenosDeDosSegundosCon200Turnos` (ver sección 7) | Cumple |

## 6. Casos de verificación de referencia

| Caso | Descripción resumida | Prueba automatizada | Estado |
|---|---|---|---|
| CV-01 | Al asignar desde V02 y luego desde V01, V02 recibe T1, V01 recibe T2 y T3 permanece En espera | `EscenariosVerificacionDominioTest#cv01AsignacionDesdeVentanillasDistintas` | Cumple |
| CV-02 | Con V02 ocupada, la asignación desde V02 se rechaza sin cambios | `EscenariosVerificacionDominioTest#cv02RechazoSobreVentanillaOcupada` | Cumple |
| CV-03 | Con las tres ventanillas ocupadas no existe una cuarta atención | `EscenariosVerificacionDominioTest#cv03SinCuartaAtencion` | Cumple |
| CV-04 | Al finalizar en V02, la ventanilla queda libre y recibe el siguiente turno pendiente | `EscenariosVerificacionDominioTest#cv04FinalizarYAsignarDeNuevoDesdeLaMismaVentanilla` | Cumple |
| CV-05 | Un turno cancelado figura como Cancelado y la siguiente asignación lo omite | `EscenariosVerificacionDominioTest#cv05CancelarT2EnEsperaYLaAsignacionLoOmite` | Cumple |
| CV-06 | La cancelación de un turno En atención se rechaza y se conservan el turno y la ventanilla | `EscenariosVerificacionDominioTest#cv06CancelarTurnoEnAtencionSeRechaza` | Cumple |
| CV-07 | Al reiniciar se recuperan los estados, las ventanillas asignadas y la secuencia | `CasosReferenciaCv07a09Test#cv07AlReiniciarSeRecuperaTodo` | Cumple |
| CV-08 | Después de reiniciar no se reutiliza ningún identificador | `CasosReferenciaCv07a09Test#cv08TrasReiniciarNoSeReutilizaNingunId` | Cumple |
| CV-09 | Si falla el guardado no se anuncia éxito ni quedan datos parciales | `CasosReferenciaCv07a09Test#cv09SiFallaElGuardadoNoQuedanDatosParciales` | Cumple |
| CV-10 | Los turnos Atendido y Cancelado permanecen visibles en el historial después de reiniciar | `IntegracionFlujoCompletoTest#recorridoCompletoYReinicioDesdeArchivo` | Cumple |

## 7. Medición de rendimiento (RNF-P01)

La prueba `PruebaRendimientoTest` registra 200 turnos, asigna y finaliza 100 de ellos y consulta la fila, las ventanillas y el historial después de cada asignación. Cada operación se guarda en el archivo real y se mide el tiempo de la ejecución más lenta de cada tipo. Al ejecutarla, la consola muestra una línea con el formato siguiente:

```
RNF-P01 con 200 turnos (peor caso, ms): registrar=…, consultar=…, asignar=…, finalizar=… | Java …, …, … CPU
```

Para ejecutar únicamente esta prueba se utiliza:

```bash
mvn test -Dtest=PruebaRendimientoTest
```

Resultados obtenidos en el equipo de la demostración el 1 de diciembre de 2026:

| Dato | Valor |
|---|---|
| Equipo (marca y modelo) | HP Victus Gaming Laptop 15-fa2xxx |
| Procesador | 13th Gen Intel(R) Core(TM) i5-13420H, 2.10 GHz (12 hilos) |
| Memoria RAM | 16 GB (3200 MT/s) |
| Sistema operativo | Windows 11 Home, versión 26H2, 64 bits |
| Versión de Java | 17 |
| Registrar, peor caso (ms) | 33 |
| Consultar fila, ventanillas e historial, peor caso (ms) | 1 |
| Asignar, peor caso (ms) | 9 |
| Finalizar, peor caso (ms) | 15 |
| Límite establecido por la ERS | 2000 ms por operación |

La medición corresponde a la ejecución de `mvn test`. El tiempo más alto registrado fue de 33 ms (registro), muy por debajo del límite de 2000 ms, por lo que el equipo considera cumplido el requisito. La captura de esta ejecución se incluye en `ResultadosPruebas.md`.

## 8. Resultado de la ejecución de pruebas

La ejecución completa de las pruebas se realiza con `mvn test`. El equipo ejecutó `mvn test` en el equipo de la demostración (Windows 11, Java 17) y obtuvo el siguiente resultado, documentado con capturas en `ResultadosPruebas.md`:

```
Tests run: 95, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Las pruebas cubren casos normales (registro, asignación, finalización y cancelación válidos), casos inválidos (ventanilla ocupada o inexistente, fila vacía, cancelación de un turno que no está En espera, entradas mal escritas) y casos límite (tres ventanillas ocupadas, reinicio con turnos en todos los estados, fallo de escritura del archivo, archivo dañado y 200 turnos almacenados).

## 9. Incumplimientos conocidos

El equipo no identificó incumplimientos respecto a la ERS. Las oportunidades de mejora detectadas en el diseño se registran en `RevisionCalidad.md` y no afectan el cumplimiento de los requisitos.
