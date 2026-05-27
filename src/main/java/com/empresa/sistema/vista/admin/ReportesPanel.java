package com.empresa.sistema.vista.admin;

import com.empresa.sistema.servicio.ReporteServicio;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.YearMonth;
import net.sf.jasperreports.engine.JRException;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class ReportesPanel extends JPanel {

    private final JTextField txtCedula = new JTextField(12);
    private final JTextField txtMes = new JTextField(7);
    private final JTextField txtFecha = new JTextField(10);
    private final ReporteServicio reporteServicio = new ReporteServicio();

    public ReportesPanel() {
        setLayout(new BorderLayout(10, 10));
        txtMes.setText(YearMonth.now().toString());
        txtFecha.setText(LocalDate.now().toString());

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        agregar(panel, gbc, 0, "Cedula", txtCedula);
        agregar(panel, gbc, 1, "Mes (YYYY-MM)", txtMes);
        agregar(panel, gbc, 2, "Fecha", txtFecha);

        JButton btnCompleto = new JButton("Reporte completo");
        JButton btnParcial = new JButton("Reporte parcial");
        JButton btnAsistencia = new JButton("Reporte asistencia");

        btnCompleto.addActionListener(e -> generarCompleto());
        btnParcial.addActionListener(e -> generarParcial());
        btnAsistencia.addActionListener(e -> generarAsistencia());

        JPanel botones = new JPanel();
        botones.add(btnCompleto);
        botones.add(btnParcial);
        botones.add(btnAsistencia);

        add(panel, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
    }

    private void agregar(JPanel panel, GridBagConstraints gbc, int row, String etiqueta, java.awt.Component componente) {
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(etiqueta + ":"), gbc);
        gbc.gridx = 1;
        panel.add(componente, gbc);
    }

    private void generarCompleto() {
        try {
            reporteServicio.mostrarReporteCompleto(txtCedula.getText().trim(), YearMonth.parse(txtMes.getText().trim()));
            JOptionPane.showMessageDialog(this, "Reporte completo preparado correctamente");
        } catch (JRException | java.sql.SQLException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generarParcial() {
        try {
            reporteServicio.mostrarReporteParcial(txtCedula.getText().trim(), YearMonth.parse(txtMes.getText().trim()));
            JOptionPane.showMessageDialog(this, "Reporte parcial preparado correctamente");
        } catch (JRException | java.sql.SQLException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generarAsistencia() {
        try {
            reporteServicio.mostrarReporteAsistencia(txtCedula.getText().trim(), LocalDate.parse(txtFecha.getText().trim()));
            JOptionPane.showMessageDialog(this, "Reporte de asistencia preparado correctamente");
        } catch (JRException | java.sql.SQLException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}