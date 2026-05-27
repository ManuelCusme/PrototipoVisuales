package com.empresa.sistema.vista;

import com.empresa.sistema.modelo.Usuario;
import com.empresa.sistema.servicio.AuthServicio;
import com.empresa.sistema.vista.admin.AdminFrame;
import com.empresa.sistema.vista.empleado.EmpleadoFrame;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.EventQueue;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginFrame extends JFrame {

    private final JTextField txtCedula = new JTextField(15);
    private final JPasswordField txtClave = new JPasswordField(15);
    private final AuthServicio authServicio = new AuthServicio();

    public LoginFrame() {
        setTitle("Sistema de Registro de Empleados - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 320);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel titulo = new JLabel("Sistema de Registro de Empleados");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(UITheme.TITLE_FONT);
        JLabel subtitulo = new JLabel("Acceso administrativo y control de asistencia");
        subtitulo.setForeground(new Color(220, 230, 245));
        subtitulo.setFont(UITheme.SUBTITLE_FONT);

        JPanel textoHeader = new JPanel(new BorderLayout());
        textoHeader.setOpaque(false);
        textoHeader.add(titulo, BorderLayout.NORTH);
        textoHeader.add(subtitulo, BorderLayout.SOUTH);
        header.add(textoHeader, BorderLayout.CENTER);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BACKGROUND);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblCedula = new JLabel("Cedula:");
        UITheme.styleLabel(lblCedula, false);
        panel.add(lblCedula, gbc);
        gbc.gridx = 1;
        UITheme.styleField(txtCedula);
        panel.add(txtCedula, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblClave = new JLabel("Clave:");
        UITheme.styleLabel(lblClave, false);
        panel.add(lblClave, gbc);
        gbc.gridx = 1;
        UITheme.styleField(txtClave);
        panel.add(txtClave, gbc);

        JButton btnIngresar = new JButton("Ingresar");
        UITheme.styleButton(btnIngresar, true);
        btnIngresar.addActionListener(e -> autenticar());
        getRootPane().setDefaultButton(btnIngresar);

        txtCedula.addActionListener(e -> txtClave.requestFocusInWindow());
        txtClave.addActionListener(e -> autenticar());

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        panel.add(btnIngresar, gbc);

        EventQueue.invokeLater(txtCedula::requestFocusInWindow);

        JPanel tarjeta = UITheme.createCard();
        tarjeta.setLayout(new BorderLayout());
        tarjeta.add(panel, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(tarjeta, BorderLayout.CENTER);
    }

    private void autenticar() {
        String cedula = txtCedula.getText().trim();
        String clave = new String(txtClave.getPassword()).trim();
        if (cedula.isEmpty() || clave.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese cedula y clave", "Validacion", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Usuario usuario = authServicio.autenticar(cedula, clave).orElse(null);
            if (usuario == null) {
                JOptionPane.showMessageDialog(this, "Credenciales incorrectas", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            dispose();
            if ("ADMINISTRADOR".equalsIgnoreCase(usuario.getUsuRol())) {
                new AdminFrame(usuario).setVisible(true);
            } else {
                new EmpleadoFrame(usuario).setVisible(true);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }
}