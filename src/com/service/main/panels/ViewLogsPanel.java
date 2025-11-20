package com.service.main.panels;

import javax.swing.*;
import java.awt.BorderLayout;
import com.service.main.ServiceGUI;
import com.service.core.ServiceManager;

public class ViewLogsPanel extends JPanel {
    private ServiceGUI mainGUI;
    private ServiceManager manager;
    private JTextArea area;

    public ViewLogsPanel(ServiceGUI gui, ServiceManager manager) {
        this.mainGUI = gui;
        this.manager = manager;
        setLayout(new BorderLayout());
        
        area = new JTextArea();
        add(new JScrollPane(area), BorderLayout.CENTER);
        
        JButton back = new JButton("Back");
        add(back, BorderLayout.SOUTH);
        
        back.addActionListener(e -> mainGUI.showPanel("Menu"));
        
        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent e) {
                area.setText(manager.loadLogs());
            }
        });
    }
}