package com.empresa.sistema.vista.empleado;

import com.empresa.sistema.modelo.Asistencia;
import com.empresa.sistema.servicio.AsistenciaServicio;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class ConsultaAsistenciaPanel extends JPanel {

    private final JTextField txtCedula = new JTextField(12);
    private final JTextField txtFecha = new JTextField(10);
    private final JTextField txtEntrada = new JTextField(10);
    private final JTextField txtSalida = new JTextField(10);
    private final AsistenciaServicio asistenciaServicio = new AsistenciaServicio();

    public ConsultaAsistenciaPanel() {
        this(null);
    }

    public ConsultaAsistenciaPanel(String cedulaInicial) {
        setLayout(new BorderLayout(10, 10));
        if (cedulaInicial != null && !cedulaInicial.isBlank()) {
            txtCedula.setText(cedulaInicial.trim());
            txtCedula.setEditable(false);
        }
        txtFecha.setText(LocalDate.now().toString());
        txtEntrada.setEditable(false);
        txtSalida.setEditable(false);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        agregar(form, gbc, 0, "Cedula", txtCedula);
        agregar(form, gbc, 1, "Fecha", txtFecha);
        agregar(form, gbc, 2, "Entrada", txtEntrada);
        agregar(form, gbc, 3, "Salida", txtSalida);

        JButton btnConsultar = new JButton("Consultar");
        btnConsultar.addActionListener(e -> consultar());
        JPanel south = new JPanel();
        south.add(btnConsultar);

        add(form, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    private void agregar(JPanel panel, GridBagConstraints gbc, int row, String etiqueta, java.awt.Component componente) {
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(etiqueta + ":"), gbc);
        gbc.gridx = 1;
        panel.add(componente, gbc);
    }

    private void consultar() {
        try {
            Asistencia asistencia = asistenciaServicio.consultarPorCedulaYFecha(txtCedula.getText().trim(), LocalDate.parse(txtFecha.getText().trim())).orElse(null);
            if (asistencia == null) {
                txtEntrada.setText("");
                txtSalida.setText("");
                JOptionPane.showMessageDialog(this, "No hay asistencia para esa fecha");
                return;
            }
            txtEntrada.setText(asistencia.getAsiHoraEntrada() != null ? asistencia.getAsiHoraEntrada().toString() : "");
            txtSalida.setText(asistencia.getAsiHoraSalida() != null ? asistencia.getAsiHoraSalida().toString() : "");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}