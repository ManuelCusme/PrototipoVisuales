package com.empresa.sistema.vista.empleado;

import com.empresa.sistema.modelo.Usuario;
import com.empresa.sistema.vista.LoginFrame;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class EmpleadoFrame extends JFrame {

    public EmpleadoFrame(Usuario usuario) {
        setTitle("Panel Empleado - " + usuario.getUsuCedula());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(com.empresa.sistema.vista.UITheme.BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(com.empresa.sistema.vista.UITheme.PRIMARY);
        header.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        JLabel titulo = new JLabel("Panel del Empleado");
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
        tabs.addTab("Registrar asistencia", new RegistroAsistenciaEmpleadoPanel(usuario.getUsuCedula()));
        tabs.addTab("Consultar asistencia", new ConsultaAsistenciaPanel(usuario.getUsuCedula()));
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }
}