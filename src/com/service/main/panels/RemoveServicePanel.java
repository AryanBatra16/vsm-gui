package com.service.main.panels;

import javax.swing.*;
import com.service.main.ServiceGUI;
import com.service.core.ServiceManager;
import com.service.records.ServiceRecord;
import java.awt.*;
import java.util.List;

public class RemoveServicePanel extends JPanel {
    
    private ServiceGUI mainGUI;
    private ServiceManager manager;
    private JTextArea displayArea;
    
    public RemoveServicePanel(ServiceGUI gui, ServiceManager manager) {
        this.mainGUI = gui;
        this.manager = manager;
        setLayout(new BorderLayout(10, 10));
        
        JLabel title = new JLabel("Remove/Cancel Service");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title, BorderLayout.NORTH);
        
        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(displayArea);
        add(scrollPane, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        
        JPanel inputPanel = new JPanel(new FlowLayout());
        inputPanel.add(new JLabel("Enter Service ID to Remove:"));
        JTextField idField = new JTextField(10);
        inputPanel.add(idField);
        JButton removeBtn = new JButton("Remove Service");
        inputPanel.add(removeBtn);
        
        JButton backBtn = new JButton("Back to Menu");
        
        bottomPanel.add(inputPanel);
        bottomPanel.add(backBtn);
        add(bottomPanel, BorderLayout.SOUTH);
        
        removeBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                if (manager.removeService(id)) {
                    JOptionPane.showMessageDialog(this, "Service removed successfully!");
                    refreshDisplay();
                    idField.setText("");
                } else {
                    JOptionPane.showMessageDialog(this, "Service not found or already completed.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid service ID.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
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
            displayArea.append("No pending services to remove.\n");
            return;
        }
        
        displayArea.append(String.format("%-5s %-15s %-15s %-20s %-10s\n", 
            "ID", "Customer", "Vehicle", "Service Type", "Status"));
        displayArea.append("=".repeat(75) + "\n");
        
        for (ServiceRecord sr : pending) {
            displayArea.append(String.format("%-5d %-15s %-15s %-20s %-10s\n",
                sr.getServiceId(),
                sr.getCustomer().getName(),
                sr.getVehicle().getModel(),
                sr.getServiceType(),
                sr.getStatus()));
        }
    }
}
