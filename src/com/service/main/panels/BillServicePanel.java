package com.service.main.panels;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import com.service.main.ServiceGUI;
import com.service.core.ServiceManager;
import com.service.records.ServiceRecord;
import com.service.parts.Part;
import java.awt.*;
import java.awt.event.*;

public class BillServicePanel extends JPanel {
    private ServiceGUI mainGUI;
    private ServiceManager manager;
    private JList<String> list;
    private DefaultListModel<String> model;

    public BillServicePanel(ServiceGUI gui, ServiceManager manager) {
        this.mainGUI = gui;
        this.manager = manager;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(new JLabel("Complete & Bill", SwingConstants.CENTER), BorderLayout.NORTH);
        
        model = new DefaultListModel<>();
        list = new JList<>(model);
        add(new JScrollPane(list), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        JButton billBtn = new JButton("Generate Bill");
        JButton backBtn = new JButton("Back");
        btnPanel.add(billBtn); btnPanel.add(backBtn);
        add(btnPanel, BorderLayout.SOUTH);

        backBtn.addActionListener(e -> mainGUI.showPanel("Menu"));
        billBtn.addActionListener(e -> doBilling());
        
        this.addComponentListener(new ComponentAdapter() {
            public void componentShown(ComponentEvent e) { refresh(); }
        });
    }

    private void refresh() {
        model.clear();
        for(String s : manager.getPendingServicesAsStrings()) model.addElement(s);
    }

    private void doBilling() {
        int idx = list.getSelectedIndex();
        if(idx == -1) return;
        
        ServiceRecord r = manager.getPendingServiceByIndex(idx);
        
        // Pricing Loop for 0-cost items
        for(Part p : r.getPartsUsed()) {
            if(p.getPartCost() == 0.0) {
                String priceStr = JOptionPane.showInputDialog("Enter price for: " + p.getPartName());
                if(priceStr == null) return; // Cancel
                try {
                    double price = Double.parseDouble(priceStr);
                    p.setPartCost(price);
                } catch(Exception e) {
                    JOptionPane.showMessageDialog(this, "Invalid Price");
                    return; 
                }
            }
        }
        
        manager.completeAndBillService(r);
        
        String bill = String.format("Total Bill (Tax Inclusive): Rs. %.2f\n\nSaved to Log.", r.getTotalServiceCost());
        JOptionPane.showMessageDialog(this, bill);
        refresh();
    }
}