package com.service.main;

import javax.swing.*;
import java.awt.CardLayout;
import com.service.core.ServiceManager;
import com.service.data.Customer;
import com.service.main.panels.*;

public class ServiceGUI extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private ServiceManager manager;
    private Customer loggedInUser; 

    public ServiceGUI() {
        manager = new ServiceManager();

        setTitle("Vehicle Service Management System");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Initialize Panels
        WelcomePanel welcomePanel = new WelcomePanel(this);
        AdminLoginPanel adminLoginPanel = new AdminLoginPanel(this, manager);
        CustomerLoginPanel customerLoginPanel = new CustomerLoginPanel(this, manager);
        LoginPanel loginPanel = new LoginPanel(this, manager);
        RegisterPanel registerPanel = new RegisterPanel(this, manager);
        MainMenuPanel menuPanel = new MainMenuPanel(this, manager);
        BookServicePanel bookPanel = new BookServicePanel(this, manager);
        UpdateServicePanel updatePanel = new UpdateServicePanel(this, manager);
        BillServicePanel billPanel = new BillServicePanel(this, manager);
        RemoveServicePanel removePanel = new RemoveServicePanel(this, manager);
        ViewLogsPanel viewLogsPanel = new ViewLogsPanel(this, manager);
        ViewPendingPanel viewPendingPanel = new ViewPendingPanel(this, manager);
        
        // Add Panels
        mainPanel.add(welcomePanel, "Welcome");
        mainPanel.add(adminLoginPanel, "AdminLogin");
        mainPanel.add(customerLoginPanel, "CustomerLogin");
        mainPanel.add(loginPanel, "Login");
        mainPanel.add(registerPanel, "Register");
        mainPanel.add(menuPanel, "Menu");
        mainPanel.add(bookPanel, "Book");
        mainPanel.add(updatePanel, "Update");
        mainPanel.add(billPanel, "Bill");
        mainPanel.add(removePanel, "Remove");
        mainPanel.add(viewLogsPanel, "ViewLogs");
        mainPanel.add(viewPendingPanel, "ViewPending");

        this.add(mainPanel);
        cardLayout.show(mainPanel, "Welcome"); 
    }

    public void onLoginSuccess(Customer user) {
        this.loggedInUser = user;
    }

    public Customer getLoggedInUser() {
        return this.loggedInUser;
    }

    public void logout() {
        this.loggedInUser = null;
        manager.logout();
        showPanel("Welcome");
    }

    public void showPanel(String panelName) {
        cardLayout.show(mainPanel, panelName);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) { e.printStackTrace(); }
        
        SwingUtilities.invokeLater(() -> {
            ServiceGUI gui = new ServiceGUI();
            gui.setVisible(true);
        });
    }
}