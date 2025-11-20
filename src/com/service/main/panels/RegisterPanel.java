package com.service.main.panels;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import com.service.main.ServiceGUI;
import com.service.core.ServiceManager;
import java.awt.*;
import java.util.regex.Pattern;

public class RegisterPanel extends JPanel {
    private ServiceGUI mainGUI;
    private ServiceManager manager;
    private JTextField nameField, phoneField;
    private JPasswordField passwordField, confirmField;
    private JLabel statusLabel;
    private static final String PHONE_REGEX = "^\\d{10}$";

    public RegisterPanel(ServiceGUI gui, ServiceManager manager) {
        this.mainGUI = gui;
        this.manager = manager;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(60, 80, 80, 80));

        JLabel title = new JLabel("New Registration");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.add(new JLabel("Full Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);
        
        formPanel.add(new JLabel("Phone (10-digits):"));
        phoneField = new JTextField();
        formPanel.add(phoneField);
        
        formPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);
        
        formPanel.add(new JLabel("Confirm Password:"));
        confirmField = new JPasswordField();
        formPanel.add(confirmField);

        statusLabel = new JLabel(" ");
        formPanel.add(statusLabel);
        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        JButton regBtn = new JButton("Register");
        JButton backBtn = new JButton("Back");
        buttonPanel.add(regBtn);
        buttonPanel.add(backBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        regBtn.addActionListener(e -> attemptReg());
        backBtn.addActionListener(e -> mainGUI.showPanel("Welcome"));
    }

    private void attemptReg() {
        String name = nameField.getText();
        String phone = phoneField.getText();
        String p1 = new String(passwordField.getPassword());
        String p2 = new String(confirmField.getPassword());

        if(name.isEmpty() || phone.isEmpty() || p1.isEmpty()) {
            statusLabel.setText("All fields required."); return;
        }
        if(!Pattern.matches(PHONE_REGEX, phone)) {
            statusLabel.setText("Phone must be 10 digits."); return;
        }
        if(!p1.equals(p2)) {
            statusLabel.setText("Passwords mismatch."); return;
        }

        if(manager.registerCustomer(name, phone, p1)) {
            JOptionPane.showMessageDialog(this, "Registration Successful!");
            mainGUI.showPanel("Login");
            nameField.setText(""); phoneField.setText(""); passwordField.setText(""); confirmField.setText("");
        } else {
            statusLabel.setText("Phone already exists.");
        }
    }
}