package com.service.main.panels;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import com.service.main.ServiceGUI;
import com.service.core.ServiceManager;
import com.service.records.ServiceRecord;
import com.service.parts.*;
import java.awt.*;
import java.awt.event.*;

public class UpdateServicePanel extends JPanel {
    private ServiceGUI mainGUI;
    private ServiceManager manager;
    private JList<String> list;
    private DefaultListModel<String> model;

    public UpdateServicePanel(ServiceGUI gui, ServiceManager manager) {
        this.mainGUI = gui;
        this.manager = manager;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(new JLabel("Update Pending Service", SwingConstants.CENTER), BorderLayout.NORTH);

        model = new DefaultListModel<>();
        list = new JList<>(model);
        add(new JScrollPane(list), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 5, 0));
        JButton addPartBtn = new JButton("Add Extra Part");
        JButton updateCustBtn = new JButton("Edit Customer");
        JButton backBtn = new JButton("Back");
        btnPanel.add(addPartBtn); btnPanel.add(updateCustBtn); btnPanel.add(backBtn);
        add(btnPanel, BorderLayout.SOUTH);

        backBtn.addActionListener(e -> mainGUI.showPanel("Menu"));
        addPartBtn.addActionListener(e -> addPart());
        updateCustBtn.addActionListener(e -> editCust());
        
        this.addComponentListener(new ComponentAdapter() {
            public void componentShown(ComponentEvent e) { refresh(); }
        });
    }

    private void refresh() {
        model.clear();
        for(String s : manager.getPendingServicesAsStrings()) model.addElement(s);
    }

    private ServiceRecord getSel() {
        int idx = list.getSelectedIndex();
        return (idx >= 0) ? manager.getPendingServiceByIndex(idx) : null;
    }

    private void addPart() {
        ServiceRecord r = getSel();
        if(r == null) return;
        
        String name = JOptionPane.showInputDialog("Part Name:");
        String[] opts = {"Mechanical", "Body"};
        int type = JOptionPane.showOptionDialog(this, "Type", "Type", 0, 3, null, opts, opts[0]);
        
        Part p = (type == 0) ? new MechanicalPart(name, 0.0) : new BodyPart(name, 0.0);
        r.addPart(p);
        manager.updatePendingServices();
        JOptionPane.showMessageDialog(this, "Part Added (Price to be set at billing).");
    }

    private void editCust() {
        ServiceRecord r = getSel();
        if(r == null) return;
        
        String[] options = {"Update Name", "Update Phone Number", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this, 
            "What would you like to update?", 
            "Edit Customer Details",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]);
        
        if (choice == 0) {
            // Update Name
            String newName = JOptionPane.showInputDialog(this, "Update Name:", r.getCustomer().getName());
            if(newName != null && !newName.trim().isEmpty() && !newName.equalsIgnoreCase(r.getCustomer().getName())) {
                r.getCustomer().setName(newName.trim());
                manager.updateCustomerData();
                manager.updatePendingServices();
                JOptionPane.showMessageDialog(this, "Name updated successfully!");
            } else if (newName != null && !newName.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Value same as before.");
            }
        } else if (choice == 1) {
            // Update Phone Number
            String newPhone = JOptionPane.showInputDialog(this, "Update Phone Number:", r.getCustomer().getPhone());
            if(newPhone != null && !newPhone.trim().isEmpty() && !newPhone.equals(r.getCustomer().getPhone())) {
                r.getCustomer().setPhone(newPhone.trim());
                manager.updateCustomerData();
                manager.updatePendingServices();
                JOptionPane.showMessageDialog(this, "Phone number updated successfully!");
            } else if (newPhone != null && !newPhone.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Value same as before.");
            }
        }
    }
}