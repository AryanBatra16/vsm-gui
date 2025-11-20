package com.service.main.panels;

import javax.swing.*;
import java.awt.*;
import com.service.main.ServiceGUI;

public class WelcomePanel extends JPanel {
    
    private ServiceGUI mainGUI;
    
    public WelcomePanel(ServiceGUI gui) {
        this.mainGUI = gui;
        setLayout(new BorderLayout());
        
        // Title Panel
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("Welcome to Vehicle Service Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        
        // Options Panel
        JPanel optionsPanel = new JPanel();
        optionsPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 50, 10, 50);
        
        JButton adminLoginBtn = new JButton("1. Login as Admin");
        JButton customerLoginBtn = new JButton("2. Login as Customer");
        JButton registerBtn = new JButton("3. Register as New Customer");
        
        // Set button sizes
        Dimension buttonSize = new Dimension(300, 40);
        adminLoginBtn.setPreferredSize(buttonSize);
        customerLoginBtn.setPreferredSize(buttonSize);
        registerBtn.setPreferredSize(buttonSize);
        
        // Set button fonts
        Font buttonFont = new Font("Arial", Font.PLAIN, 16);
        adminLoginBtn.setFont(buttonFont);
        customerLoginBtn.setFont(buttonFont);
        registerBtn.setFont(buttonFont);
        
        // Add action listeners
        adminLoginBtn.addActionListener(e -> mainGUI.showPanel("AdminLogin"));
        customerLoginBtn.addActionListener(e -> mainGUI.showPanel("CustomerLogin"));
        registerBtn.addActionListener(e -> mainGUI.showPanel("Register"));
        
        optionsPanel.add(adminLoginBtn, gbc);
        optionsPanel.add(customerLoginBtn, gbc);
        optionsPanel.add(registerBtn, gbc);
        
        add(titlePanel, BorderLayout.NORTH);
        add(optionsPanel, BorderLayout.CENTER);
    }
}
