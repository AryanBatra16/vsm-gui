package com.service.main.panels;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import com.service.main.ServiceGUI;
import com.service.core.ServiceManager;
import com.service.data.Customer;
import com.service.records.ServiceRecord;
import java.awt.event.*;
import java.awt.*;
import java.util.List;

public class MainMenuPanel extends JPanel {
    private ServiceGUI mainGUI;
    private ServiceManager manager;
    private JButton bookButton, updateButton, billButton, viewLogsButton, statusButton, billsButton, 
                    removeButton, viewPendingButton, exitButton;
    private JLabel title;

    public MainMenuPanel(ServiceGUI gui, ServiceManager mgr) {
        this.mainGUI = gui;
        this.manager = mgr;
        setLayout(new BorderLayout());

        title = new JLabel("Main Menu");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setBorder(new EmptyBorder(20, 0, 20, 0));
        add(title, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 50, 5, 50);
        gbc.weightx = 1.0;

        // Admin buttons
        bookButton = new JButton("Book New Service (Any Customer)");
        updateButton = new JButton("Update/Edit Pending Service");
        billButton = new JButton("Complete and Bill Service");
        removeButton = new JButton("Remove/Cancel a Service");
        viewLogsButton = new JButton("View All Completed Logs");
        viewPendingButton = new JButton("View All Pending Services");
        
        // Customer buttons
        statusButton = new JButton("View Service Status");
        billsButton = new JButton("View My Bills");
        
        exitButton = new JButton("Logout");

        Dimension buttonSize = new Dimension(400, 35);
        bookButton.setPreferredSize(buttonSize);
        updateButton.setPreferredSize(buttonSize);
        billButton.setPreferredSize(buttonSize);
        removeButton.setPreferredSize(buttonSize);
        viewLogsButton.setPreferredSize(buttonSize);
        viewPendingButton.setPreferredSize(buttonSize);
        statusButton.setPreferredSize(buttonSize);
        billsButton.setPreferredSize(buttonSize);
        exitButton.setPreferredSize(buttonSize);

        buttonPanel.add(bookButton, gbc);
        buttonPanel.add(updateButton, gbc);
        buttonPanel.add(billButton, gbc);
        buttonPanel.add(removeButton, gbc);
        buttonPanel.add(viewLogsButton, gbc);
        buttonPanel.add(viewPendingButton, gbc);
        buttonPanel.add(statusButton, gbc);
        buttonPanel.add(billsButton, gbc);
        buttonPanel.add(exitButton, gbc);

        add(buttonPanel, BorderLayout.CENTER);

        bookButton.addActionListener(e -> mainGUI.showPanel("Book"));
        updateButton.addActionListener(e -> mainGUI.showPanel("Update"));
        billButton.addActionListener(e -> mainGUI.showPanel("Bill"));
        removeButton.addActionListener(e -> mainGUI.showPanel("Remove"));
        viewLogsButton.addActionListener(e -> mainGUI.showPanel("ViewLogs"));
        viewPendingButton.addActionListener(e -> mainGUI.showPanel("ViewPending"));
        exitButton.addActionListener(e -> mainGUI.logout());
        
        statusButton.addActionListener(e -> showStatusPopup());
        billsButton.addActionListener(e -> showBillPopup());

        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                updateButtonVisibility();
            }
        });
    }

    private void updateButtonVisibility() {
        Customer user = mainGUI.getLoggedInUser();
        if (user == null) return;
        boolean isAdmin = user.isAdmin();
        
        // Admin buttons
        updateButton.setVisible(isAdmin);
        billButton.setVisible(isAdmin);
        removeButton.setVisible(isAdmin);
        viewLogsButton.setVisible(isAdmin);
        viewPendingButton.setVisible(isAdmin);
        
        // Customer buttons
        statusButton.setVisible(!isAdmin);
        billsButton.setVisible(!isAdmin);
        
        title.setText(isAdmin ? "--- Admin Dashboard ---" : "Customer Menu");
    }

    private void showStatusPopup() {
        Customer user = mainGUI.getLoggedInUser();
        if (user == null) return;
        
        List<ServiceRecord> pending = manager.getCustomerPendingServices(user);
        List<String[]> completed = manager.getCustomerCompletedServices(user);
        
        StringBuilder statusMsg = new StringBuilder();
        statusMsg.append("=== YOUR SERVICE STATUS ===\n\n");
        
        // Show pending services
        if (!pending.isEmpty()) {
            statusMsg.append("PENDING SERVICES:\n");
            for (ServiceRecord sr : pending) {
                statusMsg.append("• ID: ").append(sr.getServiceId())
                        .append(" | Vehicle: ").append(sr.getVehicle().getLicensePlate())
                        .append("\n  Issue: ").append(sr.getCustomerIssue())
                        .append("\n  Status: ").append(sr.getStatus()).append("\n\n");
            }
        } else {
            statusMsg.append("No pending services.\n\n");
        }
        
        // Show completed services count
        if (!completed.isEmpty()) {
            statusMsg.append("COMPLETED SERVICES: ").append(completed.size()).append("\n");
            statusMsg.append("(View details in 'View My Bills')\n");
        }
        
        JTextArea textArea = new JTextArea(statusMsg.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        JOptionPane.showMessageDialog(this, scrollPane, "Service Status", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showBillPopup() {
        Customer user = mainGUI.getLoggedInUser();
        if (user == null) return;
        
        List<String[]> completed = manager.getCustomerCompletedServices(user);
        
        if (completed.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No completed services yet. Your bills will appear here once services are completed.");
            return;
        }
        
        StringBuilder billMsg = new StringBuilder();
        billMsg.append("=== YOUR BILLS ===\n\n");
        
        int count = 1;
        for (String[] data : completed) {
            // data: Customer Name,Customer Phone,Vehicle Plate,Issue Description,Parts Cost,Labor Cost,Discount,Total Bill
            billMsg.append("BILL #").append(count++).append("\n");
            billMsg.append("Vehicle: ").append(data[2]).append("\n");
            billMsg.append("Issue: ").append(data[3].replace(";", ",")).append("\n");
            billMsg.append("Parts Cost: Rs. ").append(data[4]).append("\n");
            billMsg.append("Labor Cost: Rs. ").append(data[5]).append("\n");
            billMsg.append("Discount: Rs. ").append(data[6]).append("\n");
            billMsg.append("TOTAL: Rs. ").append(data[7]).append("\n");
            billMsg.append("--------------------------------\n\n");
        }
        
        JTextArea textArea = new JTextArea(billMsg.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 400));
        JOptionPane.showMessageDialog(this, scrollPane, "My Bills", JOptionPane.INFORMATION_MESSAGE);
    }
}