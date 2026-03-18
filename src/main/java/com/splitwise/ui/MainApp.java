package com.splitwise.ui;

import com.splitwise.model.DataModels;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;

public class MainApp {
    private static final Logger logger = LoggerFactory.getLogger(MainApp.class);
    private JFrame frame;
    private Panels.LoginPanel loginPanel;
    private Panels.DashboardPanel dashboardPanel;
    private DataModels.User currentUser;

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            logger.error("Error setting look and feel", e);
        }
        
        SwingUtilities.invokeLater(() -> {
            new MainApp().initialize();
        });
    }
    
    private void initialize() {
        frame = new JFrame("Splitwise App");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);
        
        showLoginScreen();
        
        frame.setVisible(true);
    }
    
    private void showLoginScreen() {
        loginPanel = new Panels.LoginPanel(this);
        frame.getContentPane().removeAll();
        frame.getContentPane().add(loginPanel);
        frame.revalidate();
        frame.repaint();
    }
    
    public void showDashboard(DataModels.User user) {
        this.currentUser = user;
        dashboardPanel = new Panels.DashboardPanel(this, user);
        frame.getContentPane().removeAll();
        frame.getContentPane().add(dashboardPanel);
        frame.revalidate();
        frame.repaint();
    }
    
    public void logout() {
        currentUser = null;
        showLoginScreen();
    }
    
    public DataModels.User getCurrentUser() {
        return currentUser;
    }
} 