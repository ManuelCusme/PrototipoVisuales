package com.empresa.sistema.vista.admin;

import com.empresa.sistema.modelo.Usuario;
import com.empresa.sistema.vista.LoginFrame;
import com.empresa.sistema.vista.empleado.ConsultaAsistenciaPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.JPanel;

public class AdminFrame extends JFrame {

    public AdminFrame(Usuario usuario) {
        setTitle("Panel Administrador - " + usuario.getUsuCedula());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 760);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(com.empresa.sistema.vista.UITheme.BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(com.empresa.sistema.vista.UITheme.PRIMARY);
        header.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        JLabel titulo = new JLabel("Panel de Administracion");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(com.empresa.sistema.vista.UITheme.TITLE_FONT);
        JLabel detalle = new JLabel("Cedula activa: " + usuario.getUsuCedula());
        detalle.setForeground(new Color(225, 235, 250));
        detalle.setFont(com.empresa.sistema.vista.UITheme.SUBTITLE_FONT);
        JPanel texto = new JPanel(new BorderLayout());
        texto.setOpaque(false);
        texto.add(titulo, BorderLayout.NORTH);
        texto.add(detalle, BorderLayout.SOUTH);
        header.add(texto, BorderLayout.WEST);

        JButton btnCerrarSesion = new JButton("Cerrar sesión");
        com.empresa.sistema.vista.UITheme.styleButton(btnCerrarSesion, false);
        btnCerrarSesion.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        acciones.setOpaque(false);
        acciones.add(btnCerrarSesion);
        header.add(acciones, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Empleados", new GestionEmpleadosPanel());
        tabs.addTab("Asistencia", new RegistroAsistenciaPanel());
        tabs.addTab("Consulta", new ConsultaAsistenciaPanel());
        tabs.addTab("Reportes", new ReportesPanel());
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }
}