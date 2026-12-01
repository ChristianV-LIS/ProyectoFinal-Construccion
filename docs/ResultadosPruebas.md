# Resultados de las pruebas

**Proyecto:** Sistema de Gestión de Turnos (SGT)
**Asignatura:** Construcción de Software — Actividad 9
**Fecha de ejecución:** 1 de diciembre de 2026

## 1. Propósito

En este documento el equipo presenta la evidencia de la ejecución de las pruebas automatizadas del sistema. Se describen el entorno utilizado, la forma de ejecutar las pruebas, el resultado obtenido y la clasificación de los casos en normales, inválidos y límite, como solicita la actividad. La evidencia principal corresponde a la ejecución de `mvn test` en la terminal; de forma complementaria se incluyen capturas del panel de pruebas de Visual Studio Code, donde puede observarse el resultado de cada prueba individual.

## 2. Entorno de ejecución

| Elemento | Valor |
|---|---|
| Equipo | HP Victus Gaming Laptop 15-fa2xxx |
| Procesador | 13th Gen Intel(R) Core(TM) i5-13420H, 2.10 GHz (12 hilos) |
| Memoria RAM | 16 GB |
| Sistema operativo | Windows 11 Home, versión 26H2, 64 bits |
| Java | 17 |
| Marco de pruebas | JUnit 5 (Jupiter), declarado en `pom.xml` |
| Herramienta de construcción | Apache Maven con Surefire 3.2.5 |
| Ejecución complementaria | Panel *Testing* de Visual Studio Code (Test Runner for Java) |

## 3. Instrucciones de ejecución

Las pruebas se encuentran en `src/test/java/` y se ejecutan desde la carpeta raíz del proyecto con:

```bash
mvn test
```

En la ejecución documentada, el comando se lanzó desde la terminal integrada de Visual Studio Code (PowerShell). Maven compiló las 27 clases del sistema y las 14 clases de prueba con `release 17` y después ejecutó las pruebas mediante Surefire:

![Inicio de la ejecución de mvn test en la terminal](evidencias/01_mvn_test_comando.png)

Las pruebas también pueden ejecutarse desde Visual Studio Code: en el panel **Testing** se selecciona la opción **Run Tests**. Para ejecutar únicamente la prueba de rendimiento se utiliza:

```bash
mvn test -Dtest=PruebaRendimientoTest
```

## 4. Resultado general

Maven ejecutó **95 pruebas** y las **95 resultaron aprobadas**, sin fallos, errores ni pruebas omitidas. La construcción terminó con el mensaje `BUILD SUCCESS`.

![Resultado de cada clase de prueba en mvn test](evidencias/02_mvn_test_resultados_por_clase.png)

![Resumen final de mvn test: 95 pruebas y BUILD SUCCESS](evidencias/03_mvn_test_build_success.png)

| Paquete | Clase de prueba | Pruebas | Resultado |
|---|---|---|---|
| `dominio` | `TurnoTest` | 12 | Aprobadas |
| `dominio` | `EstadoTurnoTest` | 2 | Aprobadas |
| `dominio` | `GestorTurnosTest` | 26 | Aprobadas |
| `dominio` | `EscenariosVerificacionDominioTest` | 6 | Aprobadas |
| `persistencia` | `RepositorioArchivoTextoTest` | 8 | Aprobadas |
| `persistencia` | `ValidadorEstadoTest` | 7 | Aprobadas |
| `persistencia` | `CasosReferenciaCv07a09Test` | 3 | Aprobadas |
| `validacion` | `ValidadorEntradasTest` | 6 | Aprobadas |
| `servicio` | `ServicioTurnosTest` | 16 | Aprobadas |
| `servicio` | `CatalogoMensajesTest` | 3 | Aprobadas |
| `interfaz` | `FormateadorYConfirmacionTest` | 4 | Aprobadas |
| `aplicacion` | `IntegracionFlujoCompletoTest` | 1 | Aprobada |
| `aplicacion` | `PruebaRendimientoTest` | 1 | Aprobada |
| **Total** | | **95** | **95 aprobadas** |

## 5. Clasificación de los casos

El equipo diseñó las pruebas para comprobar el comportamiento esperado y también los rechazos. A continuación se presentan ejemplos representativos de cada tipo; la relación completa con los requisitos se encuentra en `MatrizCumplimiento.md`.

### 5.1 Casos normales

Verifican que las operaciones válidas producen el resultado esperado.

| Área | Pruebas |
|---|---|
| Registro | `GestorTurnosTest#registrarTurnoCreaTurnoEnEspera`, `#registrarVariosTurnosGeneraIdsUnicos` |
| Orden FIFO | `GestorTurnosTest#asignarSiguienteRespetaFifo`, `#filaSeOrdenaPorSecuencia` |
| Asignación múltiple | `EscenariosVerificacionDominioTest#cv01AsignacionDesdeVentanillasDistintas` |
| Estados | `TurnoTest#iniciarAtencionAsignaVentanilla`, `#finalizarPasaAAtendido`, `#cancelarTurnoEnEspera` |
| Finalización | `GestorTurnosTest#finalizarAtencionLiberaVentanilla`, `#ventanillaLiberadaRecibeSiguienteTurno` |
| Cancelación | `GestorTurnosTest#cancelarTurnoEnEsperaLoConservaEnHistorial`, `#asignarOmiteTurnoCancelado` |
| Persistencia | `RepositorioArchivoTextoTest#guardarYCargarConservaLosCuatroEstados`; `CasosReferenciaCv07a09Test#cv07AlReiniciarSeRecuperaTodo` |
| Flujo completo | `IntegracionFlujoCompletoTest#recorridoCompletoYReinicioDesdeArchivo` |

### 5.2 Casos inválidos

Verifican que las operaciones no permitidas se rechazan con un mensaje claro y sin modificar la información.

| Área | Pruebas |
|---|---|
| Ventanilla ocupada o inexistente | `GestorTurnosTest#asignarEnVentanillaOcupadaSeRechaza`, `#asignarVentanillaInexistenteSeRechaza`; `EscenariosVerificacionDominioTest#cv02RechazoSobreVentanillaOcupada` |
| Fila vacía | `GestorTurnosTest#asignarSinTurnosSeRechaza` |
| Finalizar sin atención | `GestorTurnosTest#finalizarEnVentanillaLibreSeRechaza`; `ServicioTurnosTest#finalizarEnVentanillaLibreSeRechazaConMensajeClaro` |
| Transiciones no permitidas | `TurnoTest#iniciarAtencionDesdeOtroEstadoSeRechaza`, `#finalizarDesdeOtroEstadoSeRechaza`, `#cancelarTurnoEnAtencionSeRechaza`, `#turnoTerminalNoVuelveAEnAtencion` |
| Cancelación inválida | `GestorTurnosTest#cancelarTurnoInexistenteSeRechaza`, `#cancelarTurnoNoPendienteSeRechaza`; `EscenariosVerificacionDominioTest#cv06CancelarTurnoEnAtencionSeRechaza` |
| Entradas del usuario | `ValidadorEntradasTest#rechazaTurnoVacioONulo`, `#rechazaTurnoMalEscrito`, `#rechazaVentanillaVaciaOMalEscrita`; `FormateadorYConfirmacionTest#cancelarConCampoVacioNoPideConfirmacion` |
| Archivo dañado | `RepositorioArchivoTextoTest#archivoDanadoSeReportaYNoSeSobrescribe`, `#archivoSinEncabezadoSeReporta`, `#lineaConCamposIncorrectosSeReporta`; `ValidadorEstadoTest#idQueNoCorrespondeASuSecuenciaSeRechaza` |

### 5.3 Casos límite

Verifican el comportamiento en los extremos del sistema o ante fallos del entorno.

| Situación | Pruebas |
|---|---|
| Tres ventanillas ocupadas | `GestorTurnosTest#tresVentanillasOcupadasNoPermitenCuartaAtencion`; `EscenariosVerificacionDominioTest#cv03SinCuartaAtencion` |
| Fallo al guardar el archivo | `ServicioTurnosTest#siFallaElGuardadoNoSeAnunciaExitoYSeRevierte`, `#siFallaElGuardadoAlAsignarElTurnoSigueEnEspera`, `#siFallaElGuardadoAlFinalizarElTurnoSigueEnAtencion`, `#siFallaElGuardadoAlCancelarElTurnoSigueEnLaFila`; `CasosReferenciaCv07a09Test#cv09SiFallaElGuardadoNoQuedanDatosParciales` |
| Identificadores tras revertir o reiniciar | `ServicioTurnosTest#trasRevertirLaSecuenciaNoSeSalta`; `CasosReferenciaCv07a09Test#cv08TrasReiniciarNoSeReutilizaNingunId` |
| Inicio sin archivo de datos | `RepositorioArchivoTextoTest#sinArchivoSeArrancaVacio` |
| Texto demasiado largo | `ValidadorEntradasTest#rechazaTextoDemasiadoLargo` |
| Restauración con datos inválidos | `GestorTurnosTest#restaurarInvalidoConservaEstadoActual` |
| 200 turnos almacenados | `PruebaRendimientoTest#cadaOperacionRespondeEnMenosDeDosSegundosCon200Turnos` |

## 6. Evidencia por prueba individual

La salida de Maven informa el resultado por clase. Para mostrar el resultado de cada prueba individual, el equipo incluye las capturas del panel de pruebas de Visual Studio Code, donde todas aparecen aprobadas.

### Paquete `dominio`

Contiene las reglas del negocio y los casos de referencia CV-01 a CV-06.

![Pruebas de EscenariosVerificacionDominioTest, EstadoTurnoTest y GestorTurnosTest](evidencias/04_dominio_escenarios_y_gestor.png)

![Continuación de GestorTurnosTest](evidencias/05_dominio_gestor.png)

![Final de GestorTurnosTest y TurnoTest](evidencias/06_dominio_turno.png)

### Paquetes `persistencia` y `validacion`

Incluyen el guardado en archivo, la revisión de datos cargados, los casos CV-07 a CV-09 y la validación de entradas.

![Pruebas del paquete persistencia](evidencias/07_persistencia.png)

![Pruebas del paquete validacion](evidencias/08_validacion.png)

### Paquete `servicio`

Comprueba que cada operación se guarde y que se revierta cuando el guardado falla.

![Pruebas del paquete servicio](evidencias/09_servicio.png)

### Paquetes `aplicacion` e `interfaz`

Incluyen el flujo completo con reinicio (CV-10), la prueba de rendimiento y las pruebas de la ventana.

![Pruebas de los paquetes aplicacion e interfaz](evidencias/10_aplicacion_e_interfaz.png)

## 7. Prueba de rendimiento (RNF-P01)

La prueba `PruebaRendimientoTest` registra 200 turnos, asigna y finaliza 100 de ellos y consulta la fila, las ventanillas y el historial, guardando cada cambio en el archivo. Durante la ejecución de `mvn test` se obtuvieron los siguientes tiempos en el peor caso:

![Salida de la prueba de rendimiento durante mvn test](evidencias/11_rendimiento_mvn.png)

| Operación | Peor caso (ms) | Límite de la ERS (ms) |
|---|---|---|
| Registrar | 33 | 2000 |
| Consultar fila, ventanillas e historial | 1 | 2000 |
| Asignar | 9 | 2000 |
| Finalizar | 15 | 2000 |

El tiempo más alto fue de 33 ms, muy por debajo del límite establecido, por lo que el requisito se considera cumplido. En la salida, Java 17 identifica el sistema como "Windows 10"; esto se debe a que esa versión del JDK no reconoce Windows 11 por su nombre, aunque el equipo utiliza Windows 11 Home.

## 8. Conclusión

La totalidad de las pruebas automatizadas se ejecutó de forma satisfactoria en el equipo de la demostración. Las pruebas cubren el comportamiento normal del sistema, el rechazo de operaciones inválidas y situaciones límite, incluidos los diez casos de verificación de referencia de la ERS. Las reglas del dominio se prueban sin depender de la interfaz gráfica, lo que permite repetir la verificación en cualquier equipo con Java 17 y Maven.
