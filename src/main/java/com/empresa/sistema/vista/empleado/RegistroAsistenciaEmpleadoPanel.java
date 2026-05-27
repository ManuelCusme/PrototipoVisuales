package com.empresa.sistema.vista.empleado;

import com.empresa.sistema.servicio.AsistenciaServicio;
import com.empresa.sistema.servicio.EmpleadoServicio;
import com.empresa.sistema.modelo.Empleado;
import com.empresa.sistema.util.DateUtil;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalTime;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.Timer;

public class RegistroAsistenciaEmpleadoPanel extends JPanel {

    private final JTextField txtCedula = new JTextField(12);
    private final JTextField txtFecha = new JTextField(10);
    private final JTextField txtHora = new JTextField(8);
    private final JLabel lblEstado = new JLabel();
    private final JButton btnPicar = new JButton("Picar");
    private final AsistenciaServicio asistenciaServicio = new AsistenciaServicio();
    private final EmpleadoServicio empleadoServicio = new EmpleadoServicio();

    public RegistroAsistenciaEmpleadoPanel(String cedula) {
        setLayout(new BorderLayout(10, 10));
        txtCedula.setText(cedula);
        txtCedula.setEditable(false);
        txtFecha.setText(LocalDate.now().toString());
        txtHora.setEditable(false);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        agregar(form, gbc, 0, "Cedula", txtCedula);
        agregar(form, gbc, 1, "Fecha", txtFecha);
        agregar(form, gbc, 2, "Hora", txtHora);
        agregar(form, gbc, 3, "Estado", lblEstado);

        btnPicar.addActionListener(e -> picar());
        JPanel south = new JPanel();
        south.add(btnPicar);

        add(form, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        Timer timer = new Timer(1000, e -> actualizar());
        timer.start();
        actualizar();
    }

    private void agregar(JPanel panel, GridBagConstraints gbc, int row, String etiqueta, java.awt.Component componente) {
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(etiqueta + ":"), gbc);
        gbc.gridx = 1;
        panel.add(componente, gbc);
    }

    private void actualizar() {
        LocalTime now = LocalTime.now().withNano(0);
        txtHora.setText(now.toString());
        boolean habilitado = DateUtil.esHorarioEntradaPermitido(now);
        btnPicar.setEnabled(habilitado);
        lblEstado.setText(habilitado ? "Horario valido" : "Fuera de horario");
    }

    private void picar() {
        try {
            String ced = txtCedula.getText().trim();
            LocalDate fecha = LocalDate.parse(txtFecha.getText().trim());
            LocalTime hora = LocalTime.parse(txtHora.getText().trim());

            // Si ya existe la entrada y no hay salida, se trata de una salida.
            // Para empleados COMPLETO mostramos confirmación si la salida es anticipada.
            try {
                var optAsis = asistenciaServicio.consultarPorCedulaYFecha(ced, fecha);
                if (optAsis.isPresent() && optAsis.get().getAsiHoraSalida() == null) {
                    int minutosSalida = DateUtil.calcularMinutosAtrasoSalida(hora);
                    if (minutosSalida > 0) {
                        var optEmp = empleadoServicio.buscarPorCedula(ced);
                        if (optEmp.isPresent()) {
                            Empleado emp = optEmp.get();
                            if ("COMPLETO".equalsIgnoreCase(emp.getEmpTipo())) {
                                int resp = JOptionPane.showConfirmDialog(this, "Salida anticipada detectada (" + minutosSalida + " minutos).\n¿Confirmar salida y aplicar descuento?", "Confirmar salida anticipada", JOptionPane.YES_NO_OPTION);
                                if (resp != JOptionPane.YES_OPTION) {
                                    return;
                                }
                            }
                        }
                    }
                }
            } catch (Exception ignore) {
                // si falla la comprobación, seguimos y dejamos que el servicio maneje errores
            }

            String mensaje = asistenciaServicio.registrarPique(ced, fecha, hora);
            JOptionPane.showMessageDialog(this, mensaje);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}