package com.service.main.panels;

import javax.swing.*;
import java.awt.GridLayout;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import com.service.core.ServiceManager;
import com.service.data.Customer;
import com.service.data.Vehicle;
import com.service.main.ServiceGUI;
import com.service.parts.*;

public class BookServicePanel extends JPanel {
    private ServiceGUI mainGUI;
    private ServiceManager manager;
    private JTextField phoneField, nameField, makeField, modelField, plateField;
    private JCheckBox loyaltyCheck, warrantyCheck;
    private JButton bookButton, backButton;
    private static final String LICENSE_PLATE_REGEX = "^[A-Z]{2}\\d{2}[A-Z]{1,2}\\d{4}$";

    public BookServicePanel(ServiceGUI gui, ServiceManager manager) {
        this.mainGUI = gui;
        this.manager = manager;
        setLayout(new GridLayout(10, 2, 5, 5));

        add(new JLabel("Phone:")); phoneField = new JTextField(); add(phoneField);
        add(new JLabel("Name:")); nameField = new JTextField(); add(nameField);
        add(new JLabel("Loyalty:")); loyaltyCheck = new JCheckBox(); add(loyaltyCheck);
        add(new JLabel("Make:")); makeField = new JTextField(); add(makeField);
        add(new JLabel("Model:")); modelField = new JTextField(); add(modelField);
        add(new JLabel("Plate (MH12AB1234):")); plateField = new JTextField(); add(plateField);
        add(new JLabel("Warranty:")); warrantyCheck = new JCheckBox(); add(warrantyCheck);

        bookButton = new JButton("Start Issue Selection");
        add(bookButton);
        backButton = new JButton("Back");
        add(backButton);

        phoneField.addFocusListener(new FocusAdapter() {
            public void focusLost(FocusEvent e) { checkCustomer(); }
        });
        
        bookButton.addActionListener(e -> startBookingFlow());
        backButton.addActionListener(e -> mainGUI.showPanel("Menu"));
        
        this.addComponentListener(new ComponentAdapter() {
            public void componentShown(ComponentEvent e) { setupPanel(); }
        });
    }

    private void setupPanel() {
        Customer user = mainGUI.getLoggedInUser();
        if (user != null && user.isAdmin()) {
            phoneField.setEnabled(true); nameField.setEnabled(true); loyaltyCheck.setEnabled(true);
            phoneField.setText(""); nameField.setText("");
        } else if (user != null) {
            phoneField.setText(user.getPhone());
            nameField.setText(user.getName());
            loyaltyCheck.setSelected(user.isLoyaltyMember());
            phoneField.setEnabled(false); nameField.setEnabled(false); loyaltyCheck.setEnabled(false);
        }
    }

    private void checkCustomer() {
        if(!mainGUI.getLoggedInUser().isAdmin()) return;
        Customer c = manager.findCustomer(phoneField.getText());
        if(c != null) {
            nameField.setText(c.getName());
            loyaltyCheck.setSelected(c.isLoyaltyMember());
        }
    }

    private void startBookingFlow() {
        String plate = plateField.getText().toUpperCase();
        if(!Pattern.matches(LICENSE_PLATE_REGEX, plate)) {
            JOptionPane.showMessageDialog(this, "Invalid Plate Format."); return;
        }

        List<Part> parts = new ArrayList<>();
        StringBuilder issues = new StringBuilder();
        
        while(true) {
            String desc = JOptionPane.showInputDialog(this, "Describe the issue:");
            if(desc == null) break; 
            
            String[] options = {"Mechanical", "Body"};
            int choice = JOptionPane.showOptionDialog(this, "Select Issue Type", "Type", 
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
            
            if(choice == 0) {
                parts.add(new MechanicalPart(desc, 0.0)); // 0.0 cost placeholder
                issues.append(desc).append(" (Mech); ");
            } else {
                parts.add(new BodyPart(desc, 0.0)); // 0.0 cost placeholder
                issues.append(desc).append(" (Body); ");
            }
            
            int more = JOptionPane.showConfirmDialog(this, "Add another issue?", "More?", JOptionPane.YES_NO_OPTION);
            if(more == JOptionPane.NO_OPTION) break;
        }

        if(parts.isEmpty()) return;

        String notes = JOptionPane.showInputDialog(this, "Mechanic Notes (optional):");
        
        Customer c = manager.findCustomer(phoneField.getText());
        if(c == null && mainGUI.getLoggedInUser().isAdmin()) {
             c = manager.createCustomer(nameField.getText(), phoneField.getText());
        }
        
        manager.bookService(c, new Vehicle(makeField.getText(), modelField.getText(), plate, warrantyCheck.isSelected()), issues.toString(), parts, notes);
        JOptionPane.showMessageDialog(this, "Booking Successful!");
        mainGUI.showPanel("Menu");
    }
}