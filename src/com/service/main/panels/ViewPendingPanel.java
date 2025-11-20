package com.service.main.panels;

import javax.swing.*;
import com.service.main.ServiceGUI;
import com.service.core.ServiceManager;
import com.service.records.ServiceRecord;
import java.awt.*;
import java.util.List;

public class ViewPendingPanel extends JPanel {
    
    private ServiceGUI mainGUI;
    private ServiceManager manager;
    private JTextArea displayArea;
    
    public ViewPendingPanel(ServiceGUI gui, ServiceManager manager) {
        this.mainGUI = gui;
        this.manager = manager;
        setLayout(new BorderLayout(10, 10));
        
        JLabel title = new JLabel("All Pending Services");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title, BorderLayout.NORTH);
        
        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(displayArea);
        add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel();
        JButton refreshBtn = new JButton("Refresh");
        JButton backBtn = new JButton("Back to Menu");
        buttonPanel.add(refreshBtn);
        buttonPanel.add(backBtn);
        add(buttonPanel, BorderLayout.SOUTH);
        
        refreshBtn.addActionListener(e -> refreshDisplay());
        backBtn.addActionListener(e -> mainGUI.showPanel("Menu"));
        
        // Refresh display when panel is shown
        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent e) {
                refreshDisplay();
            }
        });
    }
    
    private void refreshDisplay() {
        displayArea.setText("");
        List<ServiceRecord> pending = manager.getPendingServices();
        
        if (pending.isEmpty()) {
            displayArea.append("No pending services found.\n");
            return;
        }
        
        displayArea.append(String.format("%-5s %-15s %-15s %-15s %-20s %-10s\n", 
            "ID", "Customer", "Phone", "Vehicle", "Service Type", "Status"));
        displayArea.append("=".repeat(90) + "\n");
        
        for (ServiceRecord sr : pending) {
            displayArea.append(String.format("%-5d %-15s %-15s %-15s %-20s %-10s\n",
                sr.getServiceId(),
                sr.getCustomer().getName(),
                sr.getCustomer().getPhone(),
                sr.getVehicle().getModel(),
                sr.getServiceType(),
                sr.getStatus()));
        }
        
        displayArea.append("\nTotal Pending Services: " + pending.size() + "\n");
    }
}
