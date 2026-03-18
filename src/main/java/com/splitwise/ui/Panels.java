package com.splitwise.ui;

import com.splitwise.ui.MainApp;
import com.splitwise.model.DataModels;
import com.splitwise.service.AppServices;
import com.splitwise.util.DBUtil;
import org.jdatepicker.impl.JDatePanelImpl;
import org.jdatepicker.impl.JDatePickerImpl;
import org.jdatepicker.impl.UtilDateModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.List;

public class Panels {

    public static class LoginPanel extends JPanel {
        private static final Logger logger = LoggerFactory.getLogger(LoginPanel.class);
        private final MainApp mainApp;
        private final AppServices.UserService userService;

        private JTextField emailField;
        private JPasswordField passwordField;
        private JButton loginButton;
        private JButton signUpButton;

        public LoginPanel(MainApp mainApp) {
            this.mainApp = mainApp;
            this.userService = new AppServices.UserService();

            initializeUI();
        }

        private void initializeUI() {
            setLayout(new BorderLayout());

            JPanel formPanel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(5, 5, 5, 5);

            // App title
            JLabel titleLabel = new JLabel("Splitwise App", JLabel.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.gridwidth = 2;
            gbc.insets = new Insets(20, 5, 20, 5);
            formPanel.add(titleLabel, gbc);

            // Email field
            JLabel emailLabel = new JLabel("Email:");
            gbc.gridx = 0;
            gbc.gridy = 1;
            gbc.gridwidth = 1;
            gbc.insets = new Insets(5, 5, 5, 5);
            formPanel.add(emailLabel, gbc);

            emailField = new JTextField(20);
            gbc.gridx = 1;
            gbc.gridy = 1;
            formPanel.add(emailField, gbc);

            // Password field
            JLabel passwordLabel = new JLabel("Password:");
            gbc.gridx = 0;
            gbc.gridy = 2;
            formPanel.add(passwordLabel, gbc);

            passwordField = new JPasswordField(20);
            gbc.gridx = 1;
            gbc.gridy = 2;
            formPanel.add(passwordField, gbc);

            // Buttons panel
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

            loginButton = new JButton("Login");
            loginButton.addActionListener(e -> handleLogin());
            buttonPanel.add(loginButton);

            signUpButton = new JButton("Sign Up");
            signUpButton.addActionListener(e -> handleSignUp());
            buttonPanel.add(signUpButton);

            gbc.gridx = 0;
            gbc.gridy = 3;
            gbc.gridwidth = 2;
            gbc.insets = new Insets(15, 5, 5, 5);
            formPanel.add(buttonPanel, gbc);

            // Add form panel to center
            add(formPanel, BorderLayout.CENTER);

            // Add border to the main panel
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(20, 20, 20, 20), // Outer empty border for spacing
                    BorderFactory.createLineBorder(Color.GRAY) // Inner line border
            ));
        }

        private void handleLogin() {
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter both email and password",
                        "Login Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            DataModels.User user = userService.login(email, password);
            if (user != null) {
                logger.info("User logged in: {}", email);
                mainApp.showDashboard(user);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid email or password",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        private void handleSignUp() {
            JTextField nameField = new JTextField();
            JTextField emailField = new JTextField();
            JPasswordField passwordField = new JPasswordField();

            JPanel panel = new JPanel(new GridLayout(0, 1));
            panel.add(new JLabel("Name:"));
            panel.add(nameField);
            panel.add(new JLabel("Email:"));
            panel.add(emailField);
            panel.add(new JLabel("Password:"));
            panel.add(passwordField);

            int result = JOptionPane.showConfirmDialog(this, panel, "Sign Up",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (result == JOptionPane.OK_OPTION) {
                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                String password = new String(passwordField.getPassword());

                if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Please fill all fields",
                            "Registration Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                DataModels.User user = userService.register(name, email, password);
                if (user != null) {
                    logger.info("User registered: {}", email);
                    JOptionPane.showMessageDialog(this,
                            "Registration successful. Please login.",
                            "Registration Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    this.emailField.setText(email);
                    this.passwordField.setText("");
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Registration failed. Email may already be in use.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    public static class DashboardPanel extends JPanel {
        private static final Logger logger = LoggerFactory.getLogger(DashboardPanel.class);
        private final MainApp mainApp;
        private final DataModels.User user;
        private final AppServices.ExpenseService expenseService;

        private JTabbedPane tabbedPane;
        private JLabel youOweLabel;
        private JLabel youAreOwedLabel;
        private JLabel totalSpentLabel;

        public DashboardPanel(MainApp mainApp, DataModels.User user) {
            this.mainApp = mainApp;
            this.user = user;
            this.expenseService = new AppServices.ExpenseService();

            initializeUI();
            updateSummary();
        }

        private void initializeUI() {
            setLayout(new BorderLayout());

            // Top header panel
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JLabel welcomeLabel = new JLabel("Welcome, " + user.getName() + "!");
            welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
            headerPanel.add(welcomeLabel, BorderLayout.WEST);

            JButton logoutButton = new JButton("Logout");
            logoutButton.addActionListener(e -> mainApp.logout());
            headerPanel.add(logoutButton, BorderLayout.EAST);

            add(headerPanel, BorderLayout.NORTH);

            // Tabbed pane for dashboard sections
            tabbedPane = new JTabbedPane();

            // Home/Summary tab with enhanced summary information
            JPanel summaryPanel = new JPanel();
            summaryPanel.setLayout(new BorderLayout());

            JLabel summaryTitle = new JLabel("Dashboard Summary", JLabel.CENTER);
            summaryTitle.setFont(new Font("Arial", Font.BOLD, 14));
            summaryTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
            summaryPanel.add(summaryTitle, BorderLayout.NORTH);

            // Panel for balances
            JPanel balancesPanel = new JPanel();
            balancesPanel.setLayout(new GridLayout(4, 1, 0, 10));
            balancesPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

            youOweLabel = new JLabel("You owe: $0.00", JLabel.CENTER);
            youOweLabel.setFont(new Font("Arial", Font.BOLD, 18));
            youOweLabel.setForeground(new Color(255, 0, 0));

            youAreOwedLabel = new JLabel("You are owed: $0.00", JLabel.CENTER);
            youAreOwedLabel.setFont(new Font("Arial", Font.BOLD, 18));
            youAreOwedLabel.setForeground(new Color(0, 128, 0));

            totalSpentLabel = new JLabel("Total Spent: $0.00", JLabel.CENTER);
            totalSpentLabel.setFont(new Font("Arial", Font.BOLD, 18));
            totalSpentLabel.setForeground(new Color(0, 0, 255));

            JLabel infoLabel = new JLabel("Go to the Settle Up tab to settle your expenses", JLabel.CENTER);
            infoLabel.setFont(new Font("Arial", Font.ITALIC, 12));

            balancesPanel.add(youOweLabel);
            balancesPanel.add(youAreOwedLabel);
            balancesPanel.add(totalSpentLabel);
            balancesPanel.add(infoLabel);

            summaryPanel.add(balancesPanel, BorderLayout.CENTER);

            // Create and add panels for each tab
            Panels.GroupsPanel groupsPanel = new Panels.GroupsPanel(mainApp);
            Panels.ExpensesPanel expensesPanel = new Panels.ExpensesPanel(mainApp);
            Panels.SettlePanel settlePanel = new Panels.SettlePanel(mainApp);

            tabbedPane.addTab("Summary", summaryPanel);
            tabbedPane.addTab("Groups", groupsPanel);
            tabbedPane.addTab("Expenses", expensesPanel);
            tabbedPane.addTab("Settle Up", settlePanel);

            // Add listener to update summary when tab is selected
            tabbedPane.addChangeListener(e -> {
                if (tabbedPane.getSelectedIndex() == 0) {
                    updateSummary();
                }
            });

            add(tabbedPane, BorderLayout.CENTER);

            // Status bar at the bottom
            JPanel statusBar = new JPanel(new BorderLayout());
            statusBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            JLabel statusLabel = new JLabel("Splitwise App v1.0");
            statusBar.add(statusLabel, BorderLayout.WEST);

            add(statusBar, BorderLayout.SOUTH);
        }

        /**
         * Updates the dashboard summary with the latest data and refreshes the UI
         */
        public void refreshSummaryDisplay() {
            updateSummary();
            revalidate();
            repaint();
        }

        public void updateSummary() {
            if (user == null) return;

            BigDecimal youOwe = BigDecimal.ZERO;
            BigDecimal youAreOwed = BigDecimal.ZERO;
            BigDecimal totalSpent = BigDecimal.ZERO;

            // Get all groups the user is part of
            List<AppServices.ExpenseService.Balance> allBalances = expenseService.getAllBalancesForUser(user.getUserId());

            for (AppServices.ExpenseService.Balance balance : allBalances) {
                if (balance.isNegative()) {
                    youOwe = youOwe.add(balance.getAmount().abs());
                } else if (balance.isPositive()) {
                    youAreOwed = youAreOwed.add(balance.getAmount());
                }
            }

            // Calculate total spent (sum of all expenses paid by the user)
            totalSpent = expenseService.getTotalSpentByUser(user.getUserId());

            // Update UI
            youOweLabel.setText("You owe: $" + youOwe.toString());
            youAreOwedLabel.setText("You are owed: $" + youAreOwed.toString());
            totalSpentLabel.setText("Total Spent: $" + totalSpent.toString());
        }

        public DataModels.User getUser() {
            return user;
        }
    }

    public static class GroupsPanel extends JPanel {
        private static final Logger logger = LoggerFactory.getLogger(GroupsPanel.class);
        private final MainApp mainApp;
        private final AppServices.GroupService groupService;
        private final AppServices.UserService userService;

        private JTable groupsTable;
        private DefaultTableModel tableModel;
        private JButton createGroupButton;
        private JButton addMemberButton;
        private JButton viewDetailsButton;

        public GroupsPanel(MainApp mainApp) {
            this.mainApp = mainApp;
            this.groupService = new AppServices.GroupService();
            this.userService = new AppServices.UserService();

            initializeUI();
        }

        private void initializeUI() {
            setLayout(new BorderLayout());

            // Panel title
            JLabel titleLabel = new JLabel("My Groups", JLabel.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
            titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
            add(titleLabel, BorderLayout.NORTH);

            // Create table model with columns
            String[] columns = {"Group ID", "Group Name", "Created By", "Created Date"};
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            // Create table and scrollpane
            groupsTable = new JTable(tableModel);
            groupsTable.getTableHeader().setReorderingAllowed(false);
            groupsTable.getTableHeader().setResizingAllowed(true);
            groupsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

            JScrollPane scrollPane = new JScrollPane(groupsTable);
            add(scrollPane, BorderLayout.CENTER);

            // Button panel
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

            createGroupButton = new JButton("Create Group");
            createGroupButton.addActionListener(e -> handleCreateGroup());
            buttonPanel.add(createGroupButton);

            addMemberButton = new JButton("Add Member");
            addMemberButton.addActionListener(e -> handleAddMember());
            addMemberButton.setEnabled(false);
            buttonPanel.add(addMemberButton);

            viewDetailsButton = new JButton("View Details");
            viewDetailsButton.addActionListener(e -> handleViewDetails());
            viewDetailsButton.setEnabled(false);
            buttonPanel.add(viewDetailsButton);

            add(buttonPanel, BorderLayout.SOUTH);

            // Enable/disable buttons based on selection
            groupsTable.getSelectionModel().addListSelectionListener(e -> {
                boolean hasSelection = groupsTable.getSelectedRow() != -1;
                addMemberButton.setEnabled(hasSelection);
                viewDetailsButton.setEnabled(hasSelection);
            });

            // Load data when panel becomes visible
            addHierarchyListener(e -> {
                if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                    loadGroups();
                }
            });

            // Add border to the main panel
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(10, 10, 10, 10), // Outer empty border for spacing
                    BorderFactory.createLineBorder(Color.GRAY) // Inner line border
            ));
        }

        private void loadGroups() {
            // Clear table
            tableModel.setRowCount(0);

            // Get current user from MainApp (likely returns old User), convert to new DataModels.User
            DataModels.User user = mainApp.getCurrentUser();
            if (user == null) {
                logger.warn("No user logged in when loading groups");
                return;
            }

            // Load groups for current user
            List<DataModels.Group> groups = groupService.getGroupsByUserId(user.getUserId());
            for (DataModels.Group group : groups) {
                DataModels.User creator = userService.getUserById(group.getCreatedBy());
                String creatorName = creator != null ? creator.getName() : "Unknown";

                Object[] row = {
                        group.getGroupId(),
                        group.getName(),
                        creatorName,
                        group.getCreatedAt()
                };
                tableModel.addRow(row);
            }
        }

        private void handleCreateGroup() {
            String groupName = JOptionPane.showInputDialog(this,
                    "Enter new group name:",
                    "Create Group",
                    JOptionPane.PLAIN_MESSAGE);

            if (groupName != null && !groupName.trim().isEmpty()) {
                // Get current user from MainApp (likely returns old User), convert to new DataModels.User
                DataModels.User currentUser = mainApp.getCurrentUser();
                DataModels.Group group = new DataModels.Group();
                group.setName(groupName.trim());
                group.setCreatedBy(currentUser.getUserId());

                boolean success = groupService.createGroup(group);
                if (success) {
                    loadGroups();

                    // Refresh the dashboard summary if we're in a DashboardPanel
                    Container parent = SwingUtilities.getAncestorOfClass(Panels.DashboardPanel.class, this);
                    if (parent instanceof Panels.DashboardPanel) {
                        ((Panels.DashboardPanel) parent).refreshSummaryDisplay();
                    }

                    JOptionPane.showMessageDialog(this,
                            "Group created successfully.",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to create group.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }

        private void handleAddMember() {
            int row = groupsTable.getSelectedRow();
            if (row == -1) return;

            int groupId = (int) tableModel.getValueAt(row, 0);

            // Get all users to show in dropdown
            List<DataModels.User> allUsers = userService.getAllUsers();
            DataModels.User[] users = allUsers.toArray(new DataModels.User[0]);

            DataModels.User selectedUser = (DataModels.User) JOptionPane.showInputDialog(
                    this,
                    "Select a user to add to the group:",
                    "Add Member",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    users,
                    null);

            if (selectedUser != null) {
                boolean success = groupService.addMemberToGroup(groupId, selectedUser.getUserId());
                if (success) {
                    // Refresh the dashboard summary if we're in a DashboardPanel
                    Container parent = SwingUtilities.getAncestorOfClass(Panels.DashboardPanel.class, this);
                    if (parent instanceof Panels.DashboardPanel) {
                        ((Panels.DashboardPanel) parent).refreshSummaryDisplay();
                    }

                    JOptionPane.showMessageDialog(this,
                            "User added to group successfully.",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to add user to group. User may already be a member.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }

        private void handleViewDetails() {
            int row = groupsTable.getSelectedRow();
            if (row == -1) return;

            int groupId = (int) tableModel.getValueAt(row, 0);
            String groupName = (String) tableModel.getValueAt(row, 1);

            // Get members
            List<DataModels.User> members = userService.getUsersByGroupId(groupId);
            StringBuilder membersText = new StringBuilder();
            for (DataModels.User member : members) {
                membersText.append("• ").append(member.getName()).append(" (").append(member.getEmail()).append(")\n");
            }

            JTextArea textArea = new JTextArea(membersText.toString());
            textArea.setEditable(false);

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(300, 200));

            JOptionPane.showMessageDialog(this,
                    scrollPane,
                    "Group Members: " + groupName,
                    JOptionPane.PLAIN_MESSAGE);
        }
    }

    public static class ExpensesPanel extends JPanel {
        private static final Logger logger = LoggerFactory.getLogger(ExpensesPanel.class);
        private final MainApp mainApp;
        private final AppServices.ExpenseService expenseService;
        private final AppServices.GroupService groupService;
        private final AppServices.UserService userService;

        private JComboBox<DataModels.Group> groupSelector;
        private JTable expensesTable;
        private DefaultTableModel tableModel;
        private JButton addExpenseButton;
        private JButton viewDetailsButton;
        private JButton deleteExpenseButton;

        public ExpensesPanel(MainApp mainApp) {
            this.mainApp = mainApp;
            this.expenseService = new AppServices.ExpenseService();
            this.groupService = new AppServices.GroupService();
            this.userService = new AppServices.UserService();

            initializeUI();
        }

        private void initializeUI() {
            setLayout(new BorderLayout());

            // Panel title
            JLabel titleLabel = new JLabel("Expenses", JLabel.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
            titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
            add(titleLabel, BorderLayout.NORTH);

            // Group selector panel
            JPanel selectorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            selectorPanel.add(new JLabel("Select Group:"));

            groupSelector = new JComboBox<>();
            groupSelector.setPreferredSize(new Dimension(200, 25));
            groupSelector.addActionListener(e -> loadExpenses());
            selectorPanel.add(groupSelector);

            add(selectorPanel, BorderLayout.NORTH);

            // Create table model with columns
            String[] columns = {"ID", "Description", "Amount", "Paid By", "Date"};
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            // Create table and scrollpane
            expensesTable = new JTable(tableModel);
            expensesTable.getTableHeader().setReorderingAllowed(false);
            expensesTable.getTableHeader().setResizingAllowed(true);
            expensesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

            JScrollPane scrollPane = new JScrollPane(expensesTable);
            add(scrollPane, BorderLayout.CENTER);

            // Button panel
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

            addExpenseButton = new JButton("Add Expense");
            addExpenseButton.addActionListener(e -> handleAddExpense());
            buttonPanel.add(addExpenseButton);

            viewDetailsButton = new JButton("View Details");
            viewDetailsButton.addActionListener(e -> handleViewDetails());
            viewDetailsButton.setEnabled(false);
            buttonPanel.add(viewDetailsButton);

            deleteExpenseButton = new JButton("Delete Expense");
            deleteExpenseButton.addActionListener(e -> handleDeleteExpense());
            deleteExpenseButton.setEnabled(false);
            buttonPanel.add(deleteExpenseButton);

            add(buttonPanel, BorderLayout.SOUTH);

            // Enable/disable buttons based on selection
            expensesTable.getSelectionModel().addListSelectionListener(e -> {
                boolean hasSelection = expensesTable.getSelectedRow() != -1;
                viewDetailsButton.setEnabled(hasSelection);
                deleteExpenseButton.setEnabled(hasSelection);
            });

            // Load data when panel becomes visible
            addHierarchyListener(e -> {
                if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                    loadGroups();
                }
            });

            // Add border to the main panel
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(10, 10, 10, 10), // Outer empty border for spacing
                    BorderFactory.createLineBorder(Color.GRAY) // Inner line border
            ));
        }

        private void loadGroups() {
            groupSelector.removeAllItems();

            // Get current user from MainApp (likely returns old User), convert to new DataModels.User
            DataModels.User user = mainApp.getCurrentUser();
            if (user == null) return;

            List<DataModels.Group> groups = groupService.getGroupsByUserId(user.getUserId());
            if (groups.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "You don't have any groups yet. Please create a group first.",
                        "No Groups",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            for (DataModels.Group group : groups) {
                groupSelector.addItem(group);
            }
        }

        private void loadExpenses() {
            tableModel.setRowCount(0);

            DataModels.Group selectedGroup = (DataModels.Group) groupSelector.getSelectedItem();
            if (selectedGroup == null) return;

            List<DataModels.Expense> expenses = expenseService.getExpensesByGroupId(selectedGroup.getGroupId());
            for (DataModels.Expense expense : expenses) {
                DataModels.User payer = userService.getUserById(expense.getPaidBy());
                String payerName = payer != null ? payer.getName() : "Unknown";

                Object[] row = {
                        expense.getExpId(),
                        expense.getDescription(),
                        expense.getAmount().toString(),
                        payerName,
                        expense.getExpDate()
                };
                tableModel.addRow(row);
            }
        }

        private void handleAddExpense() {
            DataModels.Group selectedGroup = (DataModels.Group) groupSelector.getSelectedItem();
            if (selectedGroup == null) {
                JOptionPane.showMessageDialog(this,
                        "Please select a group first",
                        "Group Required",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Get group members for share selection
            List<DataModels.User> members = userService.getUsersByGroupId(selectedGroup.getGroupId());
            if (members.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "This group has no members. Please add members to the group first.",
                        "No Members",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Create expense form
            JPanel form = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(5, 5, 5, 5);

            // Description
            gbc.gridx = 0;
            gbc.gridy = 0;
            form.add(new JLabel("Description:"), gbc);

            JTextField descriptionField = new JTextField(20);
            gbc.gridx = 1;
            gbc.gridy = 0;
            form.add(descriptionField, gbc);

            // Amount
            gbc.gridx = 0;
            gbc.gridy = 1;
            form.add(new JLabel("Amount:"), gbc);

            JTextField amountField = new JTextField(10);
            gbc.gridx = 1;
            gbc.gridy = 1;
            form.add(amountField, gbc);

            // Paid by
            gbc.gridx = 0;
            gbc.gridy = 2;
            form.add(new JLabel("Paid by:"), gbc);

            JComboBox<DataModels.User> payerComboBox = new JComboBox<>(members.toArray(new DataModels.User[0]));
            // Set current user as default payer
            for (int i = 0; i < payerComboBox.getItemCount(); i++) {
                if (payerComboBox.getItemAt(i).getUserId() == mainApp.getCurrentUser().getUserId()) {
                    payerComboBox.setSelectedIndex(i);
                    break;
                }
            }
            gbc.gridx = 1;
            gbc.gridy = 2;
            form.add(payerComboBox, gbc);

            // Date picker
            gbc.gridx = 0;
            gbc.gridy = 3;
            form.add(new JLabel("Date:"), gbc);

            UtilDateModel model = new UtilDateModel();
            model.setValue(new Date());
            Properties p = new Properties();
            p.put("text.today", "Today");
            p.put("text.month", "Month");
            p.put("text.year", "Year");
            JDatePanelImpl datePanel = new JDatePanelImpl(model, p);
            JDatePickerImpl datePicker = new JDatePickerImpl(datePanel, new DateLabelFormatter());

            gbc.gridx = 1;
            gbc.gridy = 3;
            form.add(datePicker, gbc);

            // Shares (Simplified: split equally for now)
            // In a real app, you'd have UI to specify unequal shares
            JCheckBox splitEquallyCheckBox = new JCheckBox("Split Equally Among Members");
            splitEquallyCheckBox.setSelected(true);
            gbc.gridx = 0;
            gbc.gridy = 4;
            gbc.gridwidth = 2;
            form.add(splitEquallyCheckBox, gbc);

            // Manual share input (optional, could be enabled based on checkbox)
            // JPanel manualSharesPanel = new JPanel(new GridLayout(0, 2));
            // JScrollPane manualSharesScrollPane = new JScrollPane(manualSharesPanel);
            // manualSharesScrollPane.setPreferredSize(new Dimension(300, 150));
            // gbc.gridx = 0;
            // gbc.gridy = 5;
            // gbc.gridwidth = 2;
            // gbc.weighty = 1.0; // Allow vertical expansion
            // gbc.fill = GridBagLayout.BOTH;
            // form.add(manualSharesScrollPane, gbc);

            int result = JOptionPane.showConfirmDialog(this, form, "Add New Expense",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (result == JOptionPane.OK_OPTION) {
                try {
                    String description = descriptionField.getText().trim();
                    BigDecimal amount = new BigDecimal(amountField.getText().trim());
                    DataModels.User paidBy = (DataModels.User) payerComboBox.getSelectedItem();
                    Date selectedDate = (Date) datePicker.getModel().getValue();
                    LocalDate expDate = selectedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

                    if (description.isEmpty() || amount.compareTo(BigDecimal.ZERO) <= 0 || paidBy == null) {
                        JOptionPane.showMessageDialog(this,
                                "Please enter valid description, amount, and payer.",
                                "Input Error",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    DataModels.Expense newExpense = new DataModels.Expense();
                    newExpense.setGroupId(selectedGroup.getGroupId());
                    newExpense.setPaidBy(paidBy.getUserId());
                    newExpense.setAmount(amount);
                    newExpense.setDescription(description);
                    newExpense.setExpDate(expDate);

                    List<DataModels.Share> shares = new ArrayList<>();
                    if (splitEquallyCheckBox.isSelected()) {
                        // Calculate equal share
                        BigDecimal equalShareAmount = amount.divide(
                                new BigDecimal(members.size()), 2, RoundingMode.HALF_UP);
                        for (DataModels.User member : members) {
                            shares.add(new DataModels.Share(0, member.getUserId(), equalShareAmount));
                        }
                    } else {
                        // Handle manual shares if implemented
                        JOptionPane.showMessageDialog(this, "Manual split not implemented yet.", "Info", JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }

                    boolean success = expenseService.createExpenseWithShares(newExpense, shares);
                    if (success) {
                        loadExpenses(); // Reload expenses table

                        // Refresh the dashboard summary if we're in a DashboardPanel
                        Container parent = SwingUtilities.getAncestorOfClass(Panels.DashboardPanel.class, this);
                        if (parent instanceof Panels.DashboardPanel) {
                            ((Panels.DashboardPanel) parent).refreshSummaryDisplay();
                        }

                        JOptionPane.showMessageDialog(this,
                                "Expense added successfully.",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Failed to add expense.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this,
                            "Invalid amount format.",
                            "Input Error",
                            JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    logger.error("Error adding expense", ex);
                    JOptionPane.showMessageDialog(this,
                            "An unexpected error occurred.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }

        private void handleViewDetails() {
            int row = expensesTable.getSelectedRow();
            if (row == -1) return;

            int expenseId = (int) tableModel.getValueAt(row, 0);

            DataModels.Expense expense = expenseService.getExpenseById(expenseId);
            if (expense == null) {
                JOptionPane.showMessageDialog(this, "Expense not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            StringBuilder detailsText = new StringBuilder();
            detailsText.append("Description: ").append(expense.getDescription()).append("\n");
            detailsText.append("Amount: ").append(expense.getAmount()).append("\n");
            DataModels.User payer = userService.getUserById(expense.getPaidBy());
            detailsText.append("Paid By: ").append(payer != null ? payer.getName() : "Unknown").append("\n");
            detailsText.append("Date: ").append(expense.getExpDate()).append("\n\n");
            detailsText.append("Shares:\n");

            List<DataModels.Share> shares = expenseService.getSharesByExpenseId(expenseId);
            for (DataModels.Share share : shares) {
                DataModels.User user = userService.getUserById(share.getUserId());
                detailsText.append("• ").append(user != null ? user.getName() : "Unknown")
                        .append(": $").append(share.getShareAmt()).append("\n");
            }

            JTextArea textArea = new JTextArea(detailsText.toString());
            textArea.setEditable(false);

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(300, 200));

            JOptionPane.showMessageDialog(this,
                    scrollPane,
                    "Expense Details",
                    JOptionPane.PLAIN_MESSAGE);
        }

        private void handleDeleteExpense() {
            int row = expensesTable.getSelectedRow();
            if (row == -1) return;

            int expenseId = (int) tableModel.getValueAt(row, 0);
            String description = (String) tableModel.getValueAt(row, 1);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete the expense: " + description + "?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = expenseService.deleteExpense(expenseId);
                if (success) {
                    loadExpenses(); // Reload expenses table

                    // Refresh the dashboard summary if we're in a DashboardPanel
                    Container parent = SwingUtilities.getAncestorOfClass(Panels.DashboardPanel.class, this);
                    if (parent instanceof Panels.DashboardPanel) {
                        ((Panels.DashboardPanel) parent).refreshSummaryDisplay();
                    }

                    JOptionPane.showMessageDialog(this,
                            "Expense deleted successfully.",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to delete expense.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }

        private static class DateLabelFormatter extends JFormattedTextField.AbstractFormatter {
            private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

            @Override
            public Object stringToValue(String text) throws ParseException {
                return dateFormat.parseObject(text);
            }

            @Override
            public String valueToString(Object value) throws ParseException {
                if (value != null) {
                    Calendar cal = (Calendar) value;
                    return dateFormat.format(cal.getTime());
                }
                return "";
            }
        }
    }

    public static class SettlePanel extends JPanel {
        private static final Logger logger = LoggerFactory.getLogger(SettlePanel.class);
        private final MainApp mainApp;
        private final AppServices.GroupService groupService;
        private final AppServices.UserService userService;
        private final AppServices.ExpenseService expenseService;
        private final AppServices.PaymentService paymentService;

        private JComboBox<DataModels.Group> groupSelector;
        private JTable balancesTable;
        private DefaultTableModel tableModel;
        private JButton settleUpButton;
        private JButton paymentHistoryButton;

        private JTextArea balancesTextArea;

        public SettlePanel(MainApp mainApp) {
            this.mainApp = mainApp;
            this.groupService = new AppServices.GroupService();
            this.userService = new AppServices.UserService();
            this.expenseService = new AppServices.ExpenseService();
            this.paymentService = new AppServices.PaymentService();

            initializeUI();
        }

        private void initializeUI() {
            setLayout(new BorderLayout());

            // Panel title
            JLabel titleLabel = new JLabel("Settle Up", JLabel.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
            titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));

            // Explanation label
            JLabel explanationLabel = new JLabel("A positive balance means you're owed money; a negative balance means you owe money", JLabel.CENTER);
            explanationLabel.setFont(new Font("Arial", Font.ITALIC, 12));
            explanationLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

            // Group selector panel
            JPanel selectorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            selectorPanel.add(new JLabel("Select Group:"));

            groupSelector = new JComboBox<>();
            groupSelector.setPreferredSize(new Dimension(200, 25));
            groupSelector.addActionListener(e -> loadBalances());
            selectorPanel.add(groupSelector);

            JPanel topPanel = new JPanel(new BorderLayout());
            topPanel.add(titleLabel, BorderLayout.NORTH);
            topPanel.add(explanationLabel, BorderLayout.CENTER);
            topPanel.add(selectorPanel, BorderLayout.SOUTH);

            add(topPanel, BorderLayout.NORTH);

            // Create a panel to hold both table and text area
            JPanel contentPanel = new JPanel();
            contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS)); // Use BoxLayout to stack vertically

            // Table at the top
            String[] columns = {"User", "Balance"};
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
                @Override
                public Class<?> getColumnClass(int columnIndex) {
                    if (columnIndex == 1) {
                        return BigDecimal.class;
                    }
                    return super.getColumnClass(columnIndex);
                }
            };
            balancesTable = new JTable(tableModel);
            balancesTable.getTableHeader().setReorderingAllowed(false);
            balancesTable.getTableHeader().setResizingAllowed(true);

            // Custom cell renderer for balance column with centered text and colors
            balancesTable.getColumnModel().getColumn(1).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
                JLabel label = new JLabel();
                if (value instanceof BigDecimal) {
                    BigDecimal amount = (BigDecimal) value;
                    label.setText(amount.toString());
                    if (amount.compareTo(BigDecimal.ZERO) > 0) {
                        label.setForeground(new Color(0, 128, 0)); // Green for positive
                    } else if (amount.compareTo(BigDecimal.ZERO) < 0) {
                        label.setForeground(new Color(255, 0, 0)); // Red for negative
                    } else {
                        label.setForeground(Color.BLACK); // Black for zero
                    }
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                }
                return label;
            });

            // Center align the user names
            balancesTable.getColumnModel().getColumn(0).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
                JLabel label = new JLabel();
                if (value != null) {
                    label.setText(value.toString());
                }
                label.setHorizontalAlignment(SwingConstants.CENTER);
                return label;
            });

            JScrollPane tableScrollPane = new JScrollPane(balancesTable);
            tableScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(tableScrollPane);

            // Bulletin points/message below the table
            balancesTextArea = new JTextArea();
            balancesTextArea.setEditable(false);
            balancesTextArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            balancesTextArea.setLineWrap(true);
            balancesTextArea.setWrapStyleWord(true);
            JScrollPane textScrollPane = new JScrollPane(balancesTextArea);
            textScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
            textScrollPane.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0)); // Add top border
            contentPanel.add(textScrollPane);

            add(contentPanel, BorderLayout.CENTER);

            // Button panel
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

            settleUpButton = new JButton("Settle Up");
            settleUpButton.addActionListener(e -> handleSettleUp());
            buttonPanel.add(settleUpButton);

            paymentHistoryButton = new JButton("Payment History");
            paymentHistoryButton.addActionListener(e -> showPaymentHistory());
            buttonPanel.add(paymentHistoryButton);

            JButton refreshButton = new JButton("Refresh");
            refreshButton.addActionListener(e -> reloadBalances());
            buttonPanel.add(refreshButton);

            add(buttonPanel, BorderLayout.SOUTH);

            // Add border to the main panel
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(10, 10, 10, 10), // Outer empty border for spacing
                    BorderFactory.createLineBorder(Color.GRAY) // Inner line border
            ));

            // Load data when panel becomes visible
            addHierarchyListener(e -> {
                if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                    loadGroups();
                }
            });
        }

        private void loadGroups() {
            groupSelector.removeAllItems();

            // Get current user from MainApp (likely returns old User), convert to new DataModels.User
            DataModels.User user = mainApp.getCurrentUser();
            if (user == null) return;

            List<DataModels.Group> groups = groupService.getGroupsByUserId(user.getUserId());
            if (groups.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "You don't have any groups yet. Please create a group first.",
                        "No Groups",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            for (DataModels.Group group : groups) {
                groupSelector.addItem(group);
            }
        }

        private void loadBalances() {
            tableModel.setRowCount(0);
            DataModels.Group selectedGroup = (DataModels.Group) groupSelector.getSelectedItem();
            if (selectedGroup == null) return;
            List<AppServices.ExpenseService.Balance> balances = expenseService.calculateBalances(selectedGroup.getGroupId());
            // Get current user from MainApp (likely returns old User), convert to new DataModels.User
            DataModels.User currentUser = mainApp.getCurrentUser();
            String currentUserName = currentUser.getName();

            // Update table
            for (AppServices.ExpenseService.Balance balance : balances) {
                DataModels.User user = userService.getUserById(balance.getUserId());
                String userName = user != null ? user.getName() : "Unknown";
                Object[] row = {userName, balance.getAmount()};
                tableModel.addRow(row);
            }

            // Update bulletin points/message
            StringBuilder balanceText = new StringBuilder();
            if (balances.isEmpty()) {
                balanceText.append("No balances to display for this group.");
            } else {
                balanceText.append("Settlement Suggestions:\n\n");
                // Sort balances to ensure consistent order (optional, but good for testing)
                balances.sort(Comparator.comparing(AppServices.ExpenseService.Balance::getUserId));

                for (AppServices.ExpenseService.Balance balance : balances) {
                    DataModels.User user = userService.getUserById(balance.getUserId());
                    if (user == null || user.getUserId() == currentUser.getUserId()) continue;

                    String userName = user.getName();
                    BigDecimal amount = balance.getAmount().abs().setScale(2, BigDecimal.ROUND_HALF_UP);

                    if (balance.isNegative()) {
                        // This user owes money to the group (and implicitly to the current user if current user is owed)
                        // Phrasing: [User Name] owes [Current User Name] $[Amount]
                        balanceText.append("• ").append(userName)
                                .append(" owes ").append(currentUserName)
                                .append(" $").append(amount)
                                .append("\n");
                    } else if (balance.isPositive()) {
                        // This user is owed money from the group (and implicitly the current user owes them if current user owes the group)
                        // Phrasing: [Current User Name] owes [User Name] $[Amount]
                        balanceText.append("• ").append(currentUserName)
                                .append(" owes ").append(userName)
                                .append(" $").append(amount)
                                .append("\n");
                    }
                }
            }
            balancesTextArea.setText(balanceText.toString());
            tableModel.fireTableDataChanged();
            balancesTextArea.repaint();
        }

        /**
         * Reloads the balance data from the database and refreshes the UI
         */
        private void reloadBalances() {
            // Store currently selected group
            DataModels.Group selectedGroup = (DataModels.Group) groupSelector.getSelectedItem();
            if (selectedGroup == null) return;

            // Reload groups in case any new ones were added
            loadGroups();

            // Reselect the previously selected group
            for (int i = 0; i < groupSelector.getItemCount(); i++) {
                DataModels.Group group = groupSelector.getItemAt(i);
                if (group.getGroupId() == selectedGroup.getGroupId()) {
                    groupSelector.setSelectedIndex(i);
                    break;
                }
            }

            // Load balances for the selected group
            loadBalances();

            // Refresh the dashboard summary if we're in a DashboardPanel
            Container parent = SwingUtilities.getAncestorOfClass(Panels.DashboardPanel.class, this);
            if (parent instanceof Panels.DashboardPanel) {
                ((Panels.DashboardPanel) parent).refreshSummaryDisplay();
            }
        }

        private void handleSettleUp() {
            DataModels.Group selectedGroup = (DataModels.Group) groupSelector.getSelectedItem();
            if (selectedGroup == null) {
                JOptionPane.showMessageDialog(this,
                        "Please select a group to settle up.",
                        "Select Group", JOptionPane.WARNING_MESSAGE);
                return;
            }

            List<AppServices.ExpenseService.Balance> balances = expenseService.calculateBalances(selectedGroup.getGroupId());
            // Get current user from MainApp (likely returns old User), convert to new DataModels.User
            DataModels.User currentUser = mainApp.getCurrentUser();

            // Find a user to settle up with (e.g., the one with the largest absolute balance)
            AppServices.ExpenseService.Balance userToSettleWith = null;
            for (AppServices.ExpenseService.Balance balance : balances) {
                if (balance.getUserId() != currentUser.getUserId()) {
                    if (userToSettleWith == null || balance.getAmount().abs().compareTo(userToSettleWith.getAmount().abs()) > 0) {
                        userToSettleWith = balance;
                    }
                }
            }

            if (userToSettleWith == null || userToSettleWith.getAmount().compareTo(BigDecimal.ZERO) == 0) {
                JOptionPane.showMessageDialog(this,
                        "No outstanding balances in this group.",
                        "Settle Up", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            DataModels.User otherUser = userService.getUserById(userToSettleWith.getUserId());
            if (otherUser == null) return;

            // Determine who owes whom
            String message;
            int fromUserId, toUserId;
            BigDecimal amountToSettle = userToSettleWith.getAmount().abs().setScale(2, BigDecimal.ROUND_HALF_UP);

            if (userToSettleWith.isNegative()) {
                // Other user owes money to the group (and thus to the current user)
                message = String.format("%s owes %s $%.2f. Do you want to record a payment?",
                        otherUser.getName(), currentUser.getName(), amountToSettle);
                fromUserId = otherUser.getUserId();
                toUserId = currentUser.getUserId();
            } else {
                // Current user owes money to the group (and thus to the other user)
                message = String.format("%s owes %s $%.2f. Do you want to record a payment?",
                        currentUser.getName(), otherUser.getName(), amountToSettle);
                fromUserId = currentUser.getUserId();
                toUserId = otherUser.getUserId();
            }

            int confirm = JOptionPane.showConfirmDialog(this, message, "Record Payment", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                // Prompt for payment amount (default to suggested amount)
                String amountStr = JOptionPane.showInputDialog(this, "Enter payment amount:", amountToSettle.toString());
                if (amountStr != null) {
                    try {
                        BigDecimal paymentAmount = new BigDecimal(amountStr).setScale(2, BigDecimal.ROUND_HALF_UP);
                        if (paymentAmount.compareTo(BigDecimal.ZERO) > 0) {
                            DataModels.Payment payment = new DataModels.Payment();
                            payment.setFromUser(fromUserId);
                            payment.setToUser(toUserId);
                            payment.setAmount(paymentAmount);
                            payment.setPayDate(LocalDate.now());

                            AppServices.PaymentService.PaymentResult result = paymentService.createPayment(payment);

                            if (result.isSuccess()) {
                                JOptionPane.showMessageDialog(this,
                                        "Payment recorded successfully.",
                                        "Success", JOptionPane.INFORMATION_MESSAGE);
                                reloadBalances(); // Refresh balances and bulletin points
                            } else {
                                JOptionPane.showMessageDialog(this,
                                        "Failed to record payment.",
                                        "Error", JOptionPane.ERROR_MESSAGE);
                            }
                        } else {
                            JOptionPane.showMessageDialog(this,
                                    "Payment amount must be positive.",
                                    "Input Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this,
                                "Invalid amount format.",
                                "Input Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        }

        private void showPaymentHistory() {
            // Get current user from MainApp (likely returns old User), convert to new DataModels.User
            DataModels.User currentUser = mainApp.getCurrentUser();
            if (currentUser == null) return;

            List<DataModels.Payment> payments = paymentService.getPaymentsByUserId(currentUser.getUserId());

            StringBuilder historyText = new StringBuilder();
            if (payments.isEmpty()) {
                historyText.append("No payment history found for you.");
            } else {
                historyText.append("Payment History:\n\n");
                for (DataModels.Payment payment : payments) {
                    DataModels.User fromUser = userService.getUserById(payment.getFromUser());
                    DataModels.User toUser = userService.getUserById(payment.getToUser());
                    String fromName = fromUser != null ? fromUser.getName() : "Unknown";
                    String toName = toUser != null ? toUser.getName() : "Unknown";

                    historyText.append(String.format("• %s paid %s $%.2f on %s%n",
                            fromName, toName, payment.getAmount(), payment.getPayDate()));
                }
            }

            JTextArea textArea = new JTextArea(historyText.toString());
            textArea.setEditable(false);

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(400, 300));

            JOptionPane.showMessageDialog(this,
                    scrollPane,
                    "Payment History",
                    JOptionPane.PLAIN_MESSAGE);
        }

        private static class DateLabelFormatter extends JFormattedTextField.AbstractFormatter {
            private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

            @Override
            public Object stringToValue(String text) throws ParseException {
                return dateFormat.parseObject(text);
            }

            @Override
            public String valueToString(Object value) throws ParseException {
                if (value != null) {
                    Calendar cal = (Calendar) value;
                    return dateFormat.format(cal.getTime());
                }
                return "";
            }
        }
    }
} 