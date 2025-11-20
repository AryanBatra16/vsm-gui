package com.service.main.panels;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import com.service.main.ServiceGUI;
import com.service.core.ServiceManager;
import com.service.data.Customer;
import java.awt.*;

public class LoginPanel extends JPanel {
    private ServiceGUI mainGUI;
    private ServiceManager manager;
    private JTextField phoneField;
    private JPasswordField passwordField;
    private JLabel statusLabel;

    public LoginPanel(ServiceGUI gui, ServiceManager manager) {
        this.mainGUI = gui;
        this.manager = manager;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(80, 100, 150, 100));

        JLabel title = new JLabel("VSM Login");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.add(new JLabel("Username/Phone:"));
        phoneField = new JTextField();
        formPanel.add(phoneField);

        formPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);

        statusLabel = new JLabel(" ");
        formPanel.add(statusLabel);
        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        add(buttonPanel, BorderLayout.SOUTH);

        loginButton.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());
        registerButton.addActionListener(e -> mainGUI.showPanel("Register"));
    }

    private void attemptLogin() {
        String phone = phoneField.getText();
        String password = new String(passwordField.getPassword());

        if (manager.login(phone, password)) {
            Customer user = manager.getLoggedInUser();
            String msg = "Welcome, " + user.getName() + "!";
            if (user.isLoyaltyMember()) msg += "\n*** VALUED LOYALTY CUSTOMER ***";
            JOptionPane.showMessageDialog(this, msg);
            
            mainGUI.onLoginSuccess(user);
            mainGUI.showPanel("Menu");
            phoneField.setText("");
            passwordField.setText("");
        } else {
            statusLabel.setText("Invalid credentials.");
            statusLabel.setForeground(Color.RED);
        }
    }
}