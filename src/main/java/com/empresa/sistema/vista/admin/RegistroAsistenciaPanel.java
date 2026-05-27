package com.empresa.sistema.vista.admin;

import com.empresa.sistema.servicio.AsistenciaServicio;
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

public class RegistroAsistenciaPanel extends JPanel {

    private final JTextField txtCedula = new JTextField(12);
    private final JTextField txtFecha = new JTextField(10);
    private final JTextField txtHora = new JTextField(8);
    private final JLabel lblReloj = new JLabel();
    private final JButton btnPicar = new JButton("Picar");
    private final AsistenciaServicio asistenciaServicio = new AsistenciaServicio();

    public RegistroAsistenciaPanel() {
        setLayout(new BorderLayout(10, 10));
        txtFecha.setText(LocalDate.now().toString());
        txtHora.setEditable(false);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        agregar(form, gbc, 0, "Cedula", txtCedula);
        agregar(form, gbc, 1, "Fecha", txtFecha);
        agregar(form, gbc, 2, "Hora", txtHora);
        agregar(form, gbc, 3, "Reloj", lblReloj);

        btnPicar.addActionListener(e -> picar());
        JPanel contenedor = new JPanel();
        contenedor.add(btnPicar);

        add(form, BorderLayout.CENTER);
        add(contenedor, BorderLayout.SOUTH);

        Timer timer = new Timer(1000, e -> actualizarReloj());
        timer.start();
        actualizarReloj();
    }

    private void agregar(JPanel panel, GridBagConstraints gbc, int row, String etiqueta, java.awt.Component componente) {
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(etiqueta + ":"), gbc);
        gbc.gridx = 1;
        panel.add(componente, gbc);
    }

    private void actualizarReloj() {
        LocalTime now = LocalTime.now();
        String hora = now.withNano(0).toString();
        txtHora.setText(hora);
        lblReloj.setText(hora);
        btnPicar.setEnabled(DateUtil.esHorarioEntradaPermitido(now));
    }

    private void picar() {
        try {
            String mensaje = asistenciaServicio.registrarPique(txtCedula.getText().trim(), LocalDate.parse(txtFecha.getText().trim()), LocalTime.parse(txtHora.getText().trim()));
            JOptionPane.showMessageDialog(this, mensaje);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}