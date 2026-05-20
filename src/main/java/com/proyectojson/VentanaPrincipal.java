package com.proyectojson;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class VentanaPrincipal extends JFrame {
    private final JsonManager jsonManager;
    private List<Rutina> listaRutinas;

    // Componentes de la interfaz
    private JTable tablaRutinas;
    private DefaultTableModel modeloTabla;
    private JTextField txtId, txtNombre, txtDificultad, txtCreadorNombre, txtCreadorEspecialidad, txtEjercicios, txtBuscar;
    private JButton btnAnadir, btnModificar, btnEliminar, btnBuscar, btnLimpiar;

    public VentanaPrincipal() {
        jsonManager = new JsonManager();
        listaRutinas = jsonManager.cargarDatos(); // Requisito: leer datos al iniciar [cite: 18]

        // Configuración de la ventana principal [cite: 42]
        setTitle("Gestor Documental de Rutinas - Base de Datos JSON");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // 1. Panel de Formulario (Entrada de datos)
        JPanel panelFormulario = new JPanel(new GridLayout(6, 2, 5, 5));
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos de la Rutina"));

        panelFormulario.add(new JLabel(" ID (Numérico):"));
        txtId = new JTextField();
        panelFormulario.add(txtId);

        panelFormulario.add(new JLabel(" Nombre de la Rutina:"));
        txtNombre = new JTextField();
        panelFormulario.add(txtNombre);

        panelFormulario.add(new JLabel(" Dificultad:"));
        txtDificultad = new JTextField();
        panelFormulario.add(txtDificultad);

        panelFormulario.add(new JLabel(" Nombre del Creador:"));
        txtCreadorNombre = new JTextField();
        panelFormulario.add(txtCreadorNombre);

        panelFormulario.add(new JLabel(" Especialidad del Creador:"));
        txtCreadorEspecialidad = new JTextField();
        panelFormulario.add(txtCreadorEspecialidad);

        panelFormulario.add(new JLabel(" Ejercicios (separados por comas):"));
        txtEjercicios = new JTextField();
        panelFormulario.add(txtEjercicios);

        // 2. Panel de Botones de Operaciones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnAnadir = new JButton("Añadir");
        btnModificar = new JButton("Modificar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar Campos");

        panelBotones.add(btnAnadir);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        // Unir formulario y botones en la parte izquierda/oeste
        JPanel panelIzquierdo = new JPanel(new BorderLayout());
        panelIzquierdo.add(panelFormulario, BorderLayout.CENTER);
        panelIzquierdo.add(panelBotones, BorderLayout.SOUTH);
        add(panelIzquierdo, BorderLayout.WEST);

        // 3. Zona de Visualización (Tabla)
        String[] columnas = {"ID", "Rutina", "Dificultad", "Creador", "Especialidad", "Ejercicios"};
        modeloTabla = new DefaultTableModel(columnas, 0);
        tablaRutinas = new JTable(modeloTabla);
        JScrollPane scrollTabla = new JScrollPane(tablaRutinas);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Listado de Documentos en JSON"));
        add(scrollTabla, BorderLayout.CENTER);

        // 4. Panel Superior de Búsqueda
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelBusqueda.add(new JLabel("Buscar por Nombre:"));
        txtBuscar = new JTextField(20);
        btnBuscar = new JButton("Buscar");
        panelBusqueda.add(txtBuscar);
        panelBusqueda.add(btnBuscar);
        add(panelBusqueda, BorderLayout.NORTH);

        // Inicializar eventos y cargar la tabla
        configurarEventos();
        actualizarTabla(listaRutinas);
    }

    private void actualizarTabla(List<Rutina> lista) {
        modeloTabla.setRowCount(0); // Limpiar tabla [cite: 25]
        for (Rutina r : lista) {
            String ejerciciosStr = String.join(", ", r.getEjercicios());
            Object[] fila = {
                r.getId(),
                r.getNombre(),
                r.getDificultad(),
                r.getCreador() != null ? r.getCreador().getNombre() : "",
                r.getCreador() != null ? r.getCreador().getEspecialidad() : "",
                ejerciciosStr
            };
            modeloTabla.addRow(fila);
        }
    }

    private void configurarEventos() {
        // Acción Añadir [cite: 20]
        btnAnadir.addActionListener(e -> {
            try {
                // Validación de datos introducidos
                if (txtId.getText().isEmpty() || txtNombre.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "El ID y el Nombre son obligatorios.", "Error de Validación", JOptionPane.ERROR_MESSAGE); //
                    return;
                }
                int id = Integer.parseInt(txtId.getText().trim());

                // Validar que el ID no esté duplicado
                for (Rutina r : listaRutinas) {
                    if (r.getId() == id) {
                        JOptionPane.showMessageDialog(this, "Ya existe una rutina con ese ID.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }

                String nombre = txtNombre.getText().trim();
                String dificultad = txtDificultad.getText().trim();

                Creador creador = new Creador();
                creador.setNombre(txtCreadorNombre.getText().trim());
                creador.setEspecialidad(txtCreadorEspecialidad.getText().trim());

                List<String> ejercicios = new ArrayList<>();
                if (!txtEjercicios.getText().isEmpty()) {
                    ejercicios = Arrays.asList(txtEjercicios.getText().split("\\s*,\\s*"));
                }

                Rutina nuevaRutina = new Rutina(id, nombre, dificultad, creador, ejercicios);
                listaRutinas.add(nuevaRutina);

                jsonManager.guardarDatos(listaRutinas); // Guardar cambios persistentes [cite: 24]
                actualizarTabla(listaRutinas);
                limpiarCampos();
                JOptionPane.showMessageDialog(this, "Documento añadido correctamente.", "Confirmación", JOptionPane.INFORMATION_MESSAGE); //

            } catch (NumberFormatException ex) { // Gestión de errores [cite: 28]
                JOptionPane.showMessageDialog(this, "El ID debe ser un número entero válido.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Acción Modificar [cite: 21]
        btnModificar.addActionListener(e -> {
            try {
                if (txtId.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Introduce el ID del documento que deseas modificar.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int id = Integer.parseInt(txtId.getText().trim());
                boolean encontrado = false;

                for (Rutina r : listaRutinas) {
                    if (r.getId() == id) {
                        r.setNombre(txtNombre.getText().trim());
                        r.setDificultad(txtDificultad.getText().trim());

                        Creador c = r.getCreador();
                        if (c == null) {
                            c = new Creador();
                            r.setCreador(c);
                        }
                        c.setNombre(txtCreadorNombre.getText().trim());
                        c.setEspecialidad(txtCreadorEspecialidad.getText().trim());

                        if (!txtEjercicios.getText().isEmpty()) {
                            r.setEjercicios(Arrays.asList(txtEjercicios.getText().split("\\s*,\\s*")));
                        }
                        encontrado = true;
                        break;
                    }
                }

                if (encontrado) {
                    jsonManager.guardarDatos(listaRutinas); // Guardar modificaciones en JSON [cite: 24, 35]
                    actualizarTabla(listaRutinas);
                    limpiarCampos();
                    JOptionPane.showMessageDialog(this, "Documento modificado correctamente.", "Confirmación", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "No se encontró ninguna rutina con el ID especificado.", "No Encontrado", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "El ID debe ser un número válido.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Acción Eliminar [cite: 22]
        btnEliminar.addActionListener(e -> {
            try {
                if (txtId.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Introduce el ID del documento a eliminar.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int id = Integer.parseInt(txtId.getText().trim());

                // Eliminar elemento concreto de la lista, no el JSON completo [cite: 36]
                boolean removido = listaRutinas.removeIf(r -> r.getId() == id);

                if (removido) {
                    jsonManager.guardarDatos(listaRutinas); // Actualizar almacenamiento [cite: 24, 35]
                    actualizarTabla(listaRutinas);
                    limpiarCampos();
                    JOptionPane.showMessageDialog(this, "Documento eliminado correctamente.", "Confirmación", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "No se encontró ninguna rutina con ese ID.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "ID inválido.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Acción Buscar [cite: 23]
        btnBuscar.addActionListener(e -> {
            String criterio = txtBuscar.getText().trim().toLowerCase();
            if (criterio.isEmpty()) {
                actualizarTabla(listaRutinas); // Si está vacío muestra todo
                return;
            }

            List<Rutina> filtradas = new ArrayList<>();
            for (Rutina r : listaRutinas) {
                if (r.getNombre().toLowerCase().contains(criterio)) {
                    filtradas.add(r);
                }
            }
            actualizarTabla(filtradas); // Solo consulta, no modifica datos [cite: 37]
        });

        // Limpiar campos del formulario
        btnLimpiar.addActionListener(e -> limpiarCampos());

        // Evento al hacer clic en una fila de la tabla para rellenar el formulario automáticamente
        tablaRutinas.getSelectionModel().addListSelectionListener(e -> {
            int filaSeleccionada = tablaRutinas.getSelectedRow();
            if (filaSeleccionada != -1) {
                txtId.setText(modeloTabla.getValueAt(filaSeleccionada, 0).toString());
                txtNombre.setText(modeloTabla.getValueAt(filaSeleccionada, 1).toString());
                txtDificultad.setText(modeloTabla.getValueAt(filaSeleccionada, 2).toString());
                txtCreadorNombre.setText(modeloTabla.getValueAt(filaSeleccionada, 3).toString());
                txtCreadorEspecialidad.setText(modeloTabla.getValueAt(filaSeleccionada, 4).toString());
                txtEjercicios.setText(modeloTabla.getValueAt(filaSeleccionada, 5).toString());
            }
        });
    }

    private void limpiarCampos() {
        txtId.setText("");
        txtNombre.setText("");
        txtDificultad.setText("");
        txtCreadorNombre.setText("");
        txtCreadorEspecialidad.setText("");
        txtEjercicios.setText("");
        txtBuscar.setText("");
        actualizarTabla(listaRutinas);
    }
}
