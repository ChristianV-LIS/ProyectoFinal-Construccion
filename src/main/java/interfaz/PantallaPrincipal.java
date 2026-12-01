package interfaz;

import aplicacion.ConsultaTurnos;
import aplicacion.ConsultaTurnos.EstadoVentanilla;
import aplicacion.ConsultaTurnos.FilaTurno;
import aplicacion.ConsultaTurnos.RegistroHistorial;
import dominio.GestorTurnos;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import servicio.CatalogoMensajes;
import servicio.ResultadoOperacion;
import servicio.ServicioTurnos;

public class PantallaPrincipal extends JFrame {

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ServicioTurnos servicio;
    private final ConsultaTurnos consultas;
    private final Confirmador confirmador;

    private final JTextField campoTurnoId;
    private final JButton btnRegistrarTurno;
    private final Map<String, JButton> botonesAsignar = new LinkedHashMap<>();
    private final Map<String, JButton> botonesFinalizar = new LinkedHashMap<>();
    private final JButton btnCancelar;

    private final DefaultTableModel modeloFila;
    private final DefaultTableModel modeloVentanillas;
    private final DefaultTableModel modeloHistorial;
    private final JTable tablaFila;
    private final JTable tablaVentanillas;
    private final JTable tablaHistorial;

    private final JTextArea areaMensajes;

    public PantallaPrincipal(ServicioTurnos servicio, ConsultaTurnos consultas, Confirmador confirmador) {
        this.servicio = Objects.requireNonNull(servicio, "servicio");
        this.consultas = Objects.requireNonNull(consultas, "consultas");
        this.confirmador = Objects.requireNonNull(confirmador, "confirmador");

        setTitle("Sistema de Gestión de Turnos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1060, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // 1. Panel superior: operaciones de la fila y, debajo, los controles de cada ventanilla
        JPanel panelControles = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelControles.setBorder(BorderFactory.createTitledBorder("Operaciones de Turnos"));

        campoTurnoId = new JTextField(8);
        campoTurnoId.setToolTipText("Ej. T001");

        btnRegistrarTurno = new JButton("Registrar turno");
        btnCancelar = new JButton("Cancelar");

        panelControles.add(btnRegistrarTurno);
        panelControles.add(new JLabel("ID Turno (cancelar):"));
        panelControles.add(campoTurnoId);
        panelControles.add(btnCancelar);

        JPanel panelCajas = new JPanel(new GridLayout(1, GestorTurnos.VENTANILLAS.size(), 10, 0));
        for (String ventanilla : GestorTurnos.VENTANILLAS) {
            panelCajas.add(crearPanelVentanilla(ventanilla));
        }

        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.add(panelControles, BorderLayout.NORTH);
        panelSuperior.add(panelCajas, BorderLayout.SOUTH);
        add(panelSuperior, BorderLayout.NORTH);

        // 2. Panel central con las 3 tablas
        JPanel panelTablas = new JPanel(new GridLayout(1, 3, 10, 10));
        panelTablas.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        modeloFila = crearModeloNoEditable("Turno", "Hora Registro");
        tablaFila = new JTable(modeloFila);
        panelTablas.add(envolverTabla(tablaFila, "Fila en espera"));

        modeloVentanillas = crearModeloNoEditable("Ventanilla", "Estado", "Turno Actual");
        tablaVentanillas = new JTable(modeloVentanillas);
        panelTablas.add(envolverTabla(tablaVentanillas, "Ventanillas"));

        modeloHistorial = crearModeloNoEditable("Turno", "Hora Registro", "Estado", "Ventanilla");
        tablaHistorial = new JTable(modeloHistorial);
        configurarRenderizadorHistorial();
        panelTablas.add(envolverTabla(tablaHistorial, "Historial"));

        add(panelTablas, BorderLayout.CENTER);

        // 3. Panel inferior de mensajes
        areaMensajes = new JTextArea(3, 60);
        areaMensajes.setEditable(false);
        areaMensajes.setLineWrap(true);
        areaMensajes.setWrapStyleWord(true);
        areaMensajes.setFont(new Font("SansSerif", Font.BOLD, 13));

        JScrollPane scrollMensajes = new JScrollPane(areaMensajes);
        scrollMensajes.setBorder(BorderFactory.createTitledBorder("Mensajes del sistema"));
        scrollMensajes.setPreferredSize(new Dimension(960, 95));
        add(scrollMensajes, BorderLayout.SOUTH);

        conectarEventos();
        actualizarPantalla();
    }

    private void conectarEventos() {
        btnRegistrarTurno.addActionListener(e -> {
            ResultadoOperacion res = servicio.registrar();
            procesarResultado(res);
        });

        botonesAsignar.forEach((ventanilla, boton) ->
                boton.addActionListener(e -> procesarResultado(servicio.asignarSiguiente(ventanilla))));

        botonesFinalizar.forEach((ventanilla, boton) ->
                boton.addActionListener(e -> procesarResultado(servicio.finalizar(ventanilla))));

        btnCancelar.addActionListener(e -> {
            String id = campoTurnoId.getText();
            if (id == null || id.isBlank()) {
                procesarResultado(servicio.cancelar(id));
                return;
            }
            if (!confirmador.confirmar(CatalogoMensajes.preguntaCancelacion(id.trim()))) {
                mostrarMensaje(CatalogoMensajes.cancelacionDescartada(), false);
                return;
            }
            ResultadoOperacion res = servicio.cancelar(id);
            if (res.exito()) {
                campoTurnoId.setText("");
            }
            procesarResultado(res);
        });
    }

    // cada ventanilla tiene sus propios botones. no se desactivan para que si el cajero
    // hace algo que no se puede (ej. finalizar estando libre) le salga el mensaje de por que
    private JPanel crearPanelVentanilla(String ventanilla) {
        JButton asignar = new JButton("Asignar siguiente");
        asignar.setToolTipText("Pasa a " + ventanilla + " el turno más antiguo de la fila");
        JButton finalizar = new JButton("Finalizar");
        finalizar.setToolTipText("El cajero de " + ventanilla + " terminó de atender al turno actual");
        botonesAsignar.put(ventanilla, asignar);
        botonesFinalizar.put(ventanilla, finalizar);

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Ventanilla " + ventanilla));
        panel.add(asignar);
        panel.add(finalizar);
        return panel;
    }

    private void procesarResultado(ResultadoOperacion resultado) {
        mostrarMensaje(resultado.mensaje(), resultado.exito());
        actualizarPantalla();
    }

    public final void actualizarPantalla() {
        // Tabla fila
        modeloFila.setRowCount(0);
        for (FilaTurno f : consultas.verFila()) {
            modeloFila.addRow(new Object[]{
                f.id(),
                f.fechaHora().format(FORMATO_HORA)
            });
        }

        // Tabla ventanillas
        modeloVentanillas.setRowCount(0);
        for (EstadoVentanilla v : consultas.verVentanillas()) {
            modeloVentanillas.addRow(new Object[]{
                v.id(),
                v.libre() ? "Libre" : "Ocupada",
                v.turnoId()
            });
        }

        // Tabla historial
        modeloHistorial.setRowCount(0);
        for (RegistroHistorial h : consultas.verHistorial()) {
            modeloHistorial.addRow(new Object[]{
                h.id(),
                h.fechaHora().format(FORMATO_HORA),
                FormateadorEstado.formatearTexto(h.estado()),
                h.ventanilla()
            });
        }
    }

    private void mostrarMensaje(String texto, boolean exito) {
        areaMensajes.setText(texto);
        if (exito) {
            areaMensajes.setForeground(new Color(22, 101, 52));
            areaMensajes.setBackground(new Color(240, 253, 244));
        } else {
            areaMensajes.setForeground(new Color(153, 27, 27));
            areaMensajes.setBackground(new Color(254, 242, 242));
        }
    }

    private static DefaultTableModel crearModeloNoEditable(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static JScrollPane envolverTabla(JTable tabla, String titulo) {
        tabla.setFillsViewportHeight(true);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder(titulo));
        return scroll;
    }

    // el color es solo de apoyo, el estado siempre se ve escrito (RNF-U03)
    private void configurarRenderizadorHistorial() {
        tablaHistorial.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String estadoTexto = value == null ? "" : value.toString();
                setText(FormateadorEstado.formatearTexto(estadoTexto));
                if (!isSelected) {
                    c.setBackground(FormateadorEstado.colorApoyo(estadoTexto));
                }
                return c;
            }
        });
    }

    // --- Métodos de acceso para pruebas automatizadas de interfaz ---
    public JTextField getCampoTurnoId() {
        return campoTurnoId;
    }

    public JButton getBtnRegistrarTurno() {
        return btnRegistrarTurno;
    }

    public JButton getBtnAsignarSiguiente(String ventanilla) {
        return botonesAsignar.get(ventanilla);
    }

    public JButton getBtnFinalizar(String ventanilla) {
        return botonesFinalizar.get(ventanilla);
    }

    public JButton getBtnCancelar() {
        return btnCancelar;
    }

    public JTextArea getAreaMensajes() {
        return areaMensajes;
    }
}
