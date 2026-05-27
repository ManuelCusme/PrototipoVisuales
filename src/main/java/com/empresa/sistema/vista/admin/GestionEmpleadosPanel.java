package com.empresa.sistema.vista.admin;

import com.empresa.sistema.modelo.Empleado;
import com.empresa.sistema.servicio.EmpleadoServicio;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class GestionEmpleadosPanel extends JPanel {

    private final JTextField txtId = new JTextField(8);
    private final JTextField txtCedula = new JTextField(12);
    private final JTextField txtNombre = new JTextField(12);
    private final JTextField txtApellido = new JTextField(12);
    private final JComboBox<String> cboTipo = new JComboBox<>(new String[]{"COMPLETO", "PARCIAL"});
    private final JTextField txtFecha = new JTextField(10);
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[]{"ID", "Cedula", "Nombre", "Apellido", "Tipo", "Fecha"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final EmpleadoServicio empleadoServicio = new EmpleadoServicio();

    public GestionEmpleadosPanel() {
        setLayout(new BorderLayout(10, 10));
        txtId.setEditable(false);
        txtFecha.setText(LocalDate.now().toString());

        JPanel formulario = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        agregar(formulario, gbc, row++, "ID", txtId);
        agregar(formulario, gbc, row++, "Cedula", txtCedula);
        agregar(formulario, gbc, row++, "Nombre", txtNombre);
        agregar(formulario, gbc, row++, "Apellido", txtApellido);
        agregar(formulario, gbc, row++, "Tipo", cboTipo);
        agregar(formulario, gbc, row++, "Fecha", txtFecha);

        JButton btnRegistrar = new JButton("Registrar");
        JButton btnModificar = new JButton("Modificar");
        JButton btnEliminar = new JButton("Eliminar logico");
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnRefrescar = new JButton("Refrescar");

        btnRegistrar.addActionListener(e -> registrar());
        btnModificar.addActionListener(e -> modificar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());
        btnRefrescar.addActionListener(e -> cargarTabla());

        JPanel botones = new JPanel();
        botones.add(btnRegistrar);
        botones.add(btnModificar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);
        botones.add(btnRefrescar);

        JPanel superior = new JPanel(new BorderLayout());
        superior.add(formulario, BorderLayout.CENTER);
        superior.add(botones, BorderLayout.SOUTH);

        add(superior, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) {
                int fila = tabla.getSelectedRow();
                txtId.setText(modelo.getValueAt(fila, 0).toString());
                txtCedula.setText(modelo.getValueAt(fila, 1).toString());
                txtNombre.setText(modelo.getValueAt(fila, 2).toString());
                txtApellido.setText(modelo.getValueAt(fila, 3).toString());
                cboTipo.setSelectedItem(modelo.getValueAt(fila, 4).toString());
                txtFecha.setText(modelo.getValueAt(fila, 5).toString());
            }
        });

        cargarTabla();
    }

    private void agregar(JPanel panel, GridBagConstraints gbc, int row, String etiqueta, java.awt.Component componente) {
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new javax.swing.JLabel(etiqueta + ":"), gbc);
        gbc.gridx = 1;
        panel.add(componente, gbc);
    }

    private void registrar() {
        try {
            empleadoServicio.registrar(txtCedula.getText().trim(), txtNombre.getText().trim(), txtApellido.getText().trim(), cboTipo.getSelectedItem().toString(), LocalDate.parse(txtFecha.getText().trim()));
            JOptionPane.showMessageDialog(this, "Empleado registrado");
            limpiar();
            cargarTabla();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modificar() {
        try {
            if (txtId.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Seleccione un empleado primero", "Validacion", JOptionPane.WARNING_MESSAGE);
                return;
            }
            empleadoServicio.modificarNombreApellido(Integer.parseInt(txtId.getText().trim()), txtNombre.getText().trim(), txtApellido.getText().trim());
            JOptionPane.showMessageDialog(this, "Empleado actualizado");
            cargarTabla();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminar() {
        try {
            if (txtId.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Seleccione un empleado primero", "Validacion", JOptionPane.WARNING_MESSAGE);
                return;
            }
            empleadoServicio.eliminarLogico(Integer.parseInt(txtId.getText().trim()));
            JOptionPane.showMessageDialog(this, "Empleado desactivado");
            limpiar();
            cargarTabla();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiar() {
        txtId.setText("");
        txtCedula.setText("");
        txtNombre.setText("");
        txtApellido.setText("");
        cboTipo.setSelectedIndex(0);
        txtFecha.setText(LocalDate.now().toString());
        tabla.clearSelection();
    }

    private void cargarTabla() {
        try {
            modelo.setRowCount(0);
            List<Empleado> empleados = empleadoServicio.listarActivos();
            for (Empleado empleado : empleados) {
                modelo.addRow(new Object[]{empleado.getEmpId(), empleado.getEmpCedula(), empleado.getEmpNombre(), empleado.getEmpApellido(), empleado.getEmpTipo(), empleado.getEmpFecha()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}