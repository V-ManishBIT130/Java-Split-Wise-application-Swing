package com.splitwise.service;

import com.splitwise.dao.DataAccess;
import com.splitwise.model.DataModels;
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
import java.sql.Connection;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.List;

public class AppServices {

    // User Service
    public static class UserService {
        private static final Logger logger = LoggerFactory.getLogger(UserService.class);
        private final DataAccess.UserDAO userDAO;

        public UserService() {
            this.userDAO = new DataAccess.UserDAOImpl();
        }

        public DataModels.User login(String email, String password) {
            try {
                if (userDAO.authenticate(email, password)) {
                    return userDAO.findByEmail(email);
                }
            } catch (SQLException e) {
                logger.error("Error during login for user: {}", email, e);
            }
            return null;
        }

        public DataModels.User register(String name, String email, String password) {
            DataModels.User user = new DataModels.User();
            user.setName(name);
            user.setEmail(email);
            user.setPassword(password);

            try {
                // Check if email already exists
                DataModels.User existingUser = userDAO.findByEmail(email);
                if (existingUser != null) {
                    logger.warn("Email already registered: {}", email);
                    return null;
                }

                return userDAO.create(user);
            } catch (SQLException e) {
                logger.error("Error registering user: {}", email, e);
                return null;
            }
        }

        public DataModels.User getUserById(int userId) {
            try {
                return userDAO.findById(userId);
            } catch (SQLException e) {
                logger.error("Error retrieving user by ID: {}", userId, e);
                return null;
            }
        }

        public DataModels.User getUserByEmail(String email) {
            try {
                return userDAO.findByEmail(email);
            } catch (SQLException e) {
                logger.error("Error retrieving user by email: {}", email, e);
                return null;
            }
        }

        public List<DataModels.User> getAllUsers() {
            try {
                return userDAO.findAll();
            } catch (SQLException e) {
                logger.error("Error retrieving all users", e);
                return new ArrayList<>();
            }
        }

        public List<DataModels.User> getUsersByGroupId(int groupId) {
            try {
                return userDAO.findByGroupId(groupId);
            } catch (SQLException e) {
                logger.error("Error retrieving users by group ID: {}", groupId, e);
                return new ArrayList<>();
            }
        }

        public boolean updateUser(DataModels.User user) {
            try {
                userDAO.update(user);
                return true;
            } catch (SQLException e) {
                logger.error("Error updating user: {}", user.getUserId(), e);
                return false;
            }
        }
    }

    // Group Service
    public static class GroupService {
        private static final Logger logger = LoggerFactory.getLogger(GroupService.class);
        private final DataAccess.GroupDAO groupDAO;

        public GroupService() {
            this.groupDAO = new DataAccess.GroupDAOImpl();
        }

        public DataModels.Group getGroupById(int groupId) {
            try {
                return groupDAO.findById(groupId);
            } catch (SQLException e) {
                logger.error("Error retrieving group by ID: {}", groupId, e);
                return null;
            }
        }

        public List<DataModels.Group> getAllGroups() {
            try {
                return groupDAO.findAll();
            } catch (SQLException e) {
                logger.error("Error retrieving all groups", e);
                return new ArrayList<>();
            }
        }

        public List<DataModels.Group> getGroupsByUserId(int userId) {
            try {
                return groupDAO.findByUserId(userId);
            } catch (SQLException e) {
                logger.error("Error retrieving groups by user ID: {}", userId, e);
                return new ArrayList<>();
            }
        }

        public boolean createGroup(DataModels.Group group) {
            try {
                DataModels.Group createdGroup = groupDAO.create(group);
                if (createdGroup != null) {
                    // Add creator as member of the group
                    return groupDAO.addMember(createdGroup.getGroupId(), createdGroup.getCreatedBy());
                }
                return false;
            } catch (SQLException e) {
                logger.error("Error creating group: {}", group.getName(), e);
                return false;
            }
        }

        public boolean updateGroup(DataModels.Group group) {
            try {
                groupDAO.update(group);
                return true;
            } catch (SQLException e) {
                logger.error("Error updating group: {}", group.getGroupId(), e);
                return false;
            }
        }

        public boolean deleteGroup(int groupId) {
            try {
                groupDAO.delete(groupId);
                return true;
            } catch (SQLException e) {
                logger.error("Error deleting group: {}", groupId, e);
                return false;
            }
        }

        public boolean addMemberToGroup(int groupId, int userId) {
            try {
                return groupDAO.addMember(groupId, userId);
            } catch (SQLException e) {
                logger.error("Error adding member to group. Group ID: {}, User ID: {}", groupId, userId, e);
                return false;
            }
        }

        public boolean removeMemberFromGroup(int groupId, int userId) {
            try {
                return groupDAO.removeMember(groupId, userId);
            } catch (SQLException e) {
                logger.error("Error removing member from group. Group ID: {}, User ID: {}", groupId, userId, e);
                return false;
            }
        }
    }

    // Expense Service
    public static class ExpenseService {
        private static final Logger logger = LoggerFactory.getLogger(ExpenseService.class);
        private final DataAccess.ExpenseDAO expenseDAO;
        private final DataAccess.ShareDAO shareDAO;

        public ExpenseService() {
            this.expenseDAO = new DataAccess.ExpenseDAOImpl();
            this.shareDAO = new DataAccess.ShareDAOImpl();
        }

        public DataModels.Expense getExpenseById(int expId) {
            try {
                return expenseDAO.findById(expId);
            } catch (SQLException e) {
                logger.error("Error retrieving expense by ID: {}", expId, e);
                return null;
            }
        }

        public List<DataModels.Expense> getAllExpenses() {
            try {
                return expenseDAO.findAll();
            } catch (SQLException e) {
                logger.error("Error retrieving all expenses", e);
                return new ArrayList<>();
            }
        }

        public List<DataModels.Expense> getExpensesByGroupId(int groupId) {
            try {
                return expenseDAO.findByGroupId(groupId);
            } catch (SQLException e) {
                logger.error("Error retrieving expenses by group ID: {}", groupId, e);
                return new ArrayList<>();
            }
        }

        public List<DataModels.Expense> getExpensesByUserId(int userId) {
            try {
                return expenseDAO.findByUserId(userId);
            } catch (SQLException e) {
                logger.error("Error retrieving expenses by user ID: {}", userId, e);
                return new ArrayList<>();
            }
        }

        public List<DataModels.Share> getSharesByExpenseId(int expId) {
            try {
                return shareDAO.findByExpId(expId);
            } catch (SQLException e) {
                logger.error("Error retrieving shares by expense ID: {}", expId, e);
                return new ArrayList<>();
            }
        }

        public boolean createExpenseWithShares(DataModels.Expense expense, List<DataModels.Share> shares) {
            Connection conn = null;
            try {
                conn = DBUtil.getConnection();
                conn.setAutoCommit(false);

                // Create expense first
                DataModels.Expense createdExpense = expenseDAO.create(expense);

                // If expense created, add shares
                if (createdExpense != null) {
                    int expId = createdExpense.getExpId();
                    for (DataModels.Share share : shares) {
                        share.setExpId(expId);
                        shareDAO.create(share);
                    }

                    conn.commit();
                    return true;
                } else {
                    conn.rollback();
                    return false;
                }
            } catch (SQLException e) {
                logger.error("Error creating expense with shares", e);
                if (conn != null) {
                    try {
                        conn.rollback();
                    } catch (SQLException ex) {
                        logger.error("Error during rollback", ex);
                    }
                }
                return false;
            } finally {
                if (conn != null) {
                    try {
                        conn.setAutoCommit(true);
                        conn.close();
                    } catch (SQLException e) {
                        logger.error("Error closing connection", e);
                    }
                }
            }
        }

        public boolean updateExpense(DataModels.Expense expense) {
            try {
                expenseDAO.update(expense);
                return true;
            } catch (SQLException e) {
                logger.error("Error updating expense: {}", expense.getExpId(), e);
                return false;
            }
        }

        public boolean deleteExpense(int expId) {
            Connection conn = null;
            try {
                conn = DBUtil.getConnection();
                conn.setAutoCommit(false);

                // Delete shares first (foreign key constraint)
                shareDAO.deleteByExpId(expId);

                // Then delete the expense
                expenseDAO.delete(expId);

                conn.commit();
                return true;
            } catch (SQLException e) {
                logger.error("Error deleting expense: {}", expId, e);
                if (conn != null) {
                    try {
                        conn.rollback();
                    } catch (SQLException ex) {
                        logger.error("Error during rollback", ex);
                    }
                }
                return false;
            } finally {
                if (conn != null) {
                    try {
                        conn.setAutoCommit(true);
                        conn.close();
                    } catch (SQLException e) {
                        logger.error("Error closing connection", e);
                    }
                }
            }
        }

        // Helper method to calculate balances for a group
        public List<Balance> calculateBalances(int groupId) {
            List<Balance> balances = new ArrayList<>();

            try {
                List<DataModels.Expense> expenses = expenseDAO.findByGroupId(groupId);

                // Map to store running balances
                java.util.Map<Integer, Balance> balanceMap = new java.util.HashMap<>();

                for (DataModels.Expense expense : expenses) {
                    int payerId = expense.getPaidBy();

                    // Get all shares for this expense
                    List<DataModels.Share> shares = shareDAO.findByExpId(expense.getExpId());

                    for (DataModels.Share share : shares) {
                        int userId = share.getUserId();

                        // Skip if user is the payer
                        if (userId == payerId) continue;

                        // Initialize balances if needed
                        if (!balanceMap.containsKey(userId)) {
                            balanceMap.put(userId, new Balance(userId, 0));
                        }
                        if (!balanceMap.containsKey(payerId)) {
                            balanceMap.put(payerId, new Balance(payerId, 0));
                        }

                        // Update balances
                        Balance userBalance = balanceMap.get(userId);
                        Balance payerBalance = balanceMap.get(payerId);

                        userBalance.amount = userBalance.amount.subtract(share.getShareAmt());
                        payerBalance.amount = payerBalance.amount.add(share.getShareAmt());
                    }
                }

                balances.addAll(balanceMap.values());
            } catch (SQLException e) {
                logger.error("Error calculating balances for group: {}", groupId, e);
            }

            return balances;
        }

        // Get all balances for a specific user across all groups
        public List<Balance> getAllBalancesForUser(int userId) {
            List<Balance> result = new ArrayList<>();

            try {
                // Get all expenses
                List<DataModels.Expense> expenses = expenseDAO.findAll();

                // Map to store running balances by group
                java.util.Map<Integer, Balance> balanceMap = new java.util.HashMap<>();

                for (DataModels.Expense expense : expenses) {
                    int payerId = expense.getPaidBy();
                    int groupId = expense.getGroupId();

                    // Get all shares for this expense
                    List<DataModels.Share> shares = shareDAO.findByExpId(expense.getExpId());

                    // If the user is involved in this expense (either as payer or participant)
                    boolean userInvolved = (payerId == userId);
                    if (!userInvolved) {
                        for (DataModels.Share share : shares) {
                            if (share.getUserId() == userId) {
                                userInvolved = true;
                                break;
                            }
                        }
                    }

                    if (userInvolved) {
                        // Initialize balances if needed
                        if (!balanceMap.containsKey(groupId)) {
                            balanceMap.put(groupId, new Balance(userId, 0));
                        }

                        Balance userBalance = balanceMap.get(groupId);

                        // If user paid for this expense
                        if (payerId == userId) {
                            for (DataModels.Share share : shares) {
                                if (share.getUserId() != userId) {
                                    userBalance.amount = userBalance.amount.add(share.getShareAmt());
                                }
                            }
                        }
                        // If user is a participant but not the payer
                        else {
                            for (DataModels.Share share : shares) {
                                if (share.getUserId() == userId) {
                                    userBalance.amount = userBalance.amount.subtract(share.getShareAmt());
                                    break;
                                }
                            }
                        }
                    }
                }

                result.addAll(balanceMap.values());
            } catch (SQLException e) {
                logger.error("Error calculating all balances for user: {}", userId, e);
            }

            return result;
        }

        /**
         * Calculates the total amount spent by a user (sum of all expenses paid by the user)
         * @param userId The ID of the user who paid.
         * @return The total amount spent by the user.
         */
        public BigDecimal getTotalSpentByUser(int userId) {
            BigDecimal totalSpent = BigDecimal.ZERO;

            try {
                totalSpent = expenseDAO.getTotalSpentByUserId(userId);
            } catch (SQLException e) {
                logger.error("Error calculating total spent for user: {}", userId, e);
            }

            return totalSpent;
        }

        // Balance class to represent user balances
        public static class Balance {
            private int userId;
            private java.math.BigDecimal amount;

            public Balance(int userId, double amount) {
                this.userId = userId;
                this.amount = new java.math.BigDecimal(amount);
            }

            public int getUserId() {
                return userId;
            }

            public java.math.BigDecimal getAmount() {
                return amount;
            }

            public boolean isPositive() {
                return amount.compareTo(java.math.BigDecimal.ZERO) > 0;
            }

            public boolean isNegative() {
                return amount.compareTo(java.math.BigDecimal.ZERO) < 0;
            }
        }
    }

    // Payment Service
    public static class PaymentService {
        private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);
        private final DataAccess.PaymentDAO paymentDAO;

        public PaymentService() {
            this.paymentDAO = new DataAccess.PaymentDAOImpl();
        }

        public DataModels.Payment getPaymentById(int payId) {
            try {
                return paymentDAO.findById(payId);
            } catch (SQLException e) {
                logger.error("Error retrieving payment by ID: {}", payId, e);
                return null;
            }
        }

        public List<DataModels.Payment> getAllPayments() {
            try {
                return paymentDAO.findAll();
            } catch (SQLException e) {
                logger.error("Error retrieving all payments", e);
                return new ArrayList<>();
            }
        }

        public List<DataModels.Payment> getPaymentsByFromUserId(int userId) {
            try {
                return paymentDAO.findByFromUser(userId);
            } catch (SQLException e) {
                logger.error("Error retrieving payments by from user ID: {}", userId, e);
                return new ArrayList<>();
            }
        }

        public List<DataModels.Payment> getPaymentsByToUserId(int userId) {
            try {
                return paymentDAO.findByToUser(userId);
            } catch (SQLException e) {
                logger.error("Error retrieving payments by to user ID: {}", userId, e);
                return new ArrayList<>();
            }
        }

        public List<DataModels.Payment> getPaymentsByUserId(int userId) {
            List<DataModels.Payment> payments = new ArrayList<>();
            try {
                // Get payments where user is either sender or receiver
                payments.addAll(paymentDAO.findByFromUser(userId));
                payments.addAll(paymentDAO.findByToUser(userId));
            } catch (SQLException e) {
                logger.error("Error retrieving payments by user ID: {}", userId, e);
            }
            return payments;
        }

        /**
         * Creates a new payment and returns a result containing success status and IDs
         *
         * @param payment The payment to create
         * @return PaymentResult containing success status and relevant IDs
         */
        public PaymentResult createPayment(DataModels.Payment payment) {
            try {
                DataModels.Payment createdPayment = paymentDAO.create(payment);
                boolean success = createdPayment != null;

                // Create result object with IDs needed for UI updates
                PaymentResult result = new PaymentResult(
                    success,
                    payment.getFromUser(),
                    payment.getToUser()
                );

                return result;
            } catch (SQLException e) {
                logger.error("Error creating payment", e);
                return new PaymentResult(false, 0, 0);
            }
        }

        /**
         * Result class to return multiple pieces of information after creating a payment
         */
        public static class PaymentResult {
            private final boolean success;
            private final int fromUserId;
            private final int toUserId;

            public PaymentResult(boolean success, int fromUserId, int toUserId) {
                this.success = success;
                this.fromUserId = fromUserId;
                this.toUserId = toUserId;
            }

            public boolean isSuccess() {
                return success;
            }

            public int getFromUserId() {
                return fromUserId;
            }

            public int getToUserId() {
                return toUserId;
            }
        }

        public boolean updatePayment(DataModels.Payment payment) {
            try {
                paymentDAO.update(payment);
                return true;
            } catch (SQLException e) {
                logger.error("Error updating payment: {}", payment.getPayId(), e);
                return false;
            }
        }

        public boolean deletePayment(int payId) {
            try {
                paymentDAO.delete(payId);
                return true;
            } catch (SQLException e) {
                logger.error("Error deleting payment: {}", payId, e);
                return false;
            }
        }
    }

    // Placeholder for Balance Service (assuming it would calculate balances including payments)
    public static class BalanceService {
        // Potential methods to calculate balances considering expenses, shares, and payments
        // public List<DataModels.Balance> calculateBalancesWithPayments(int groupId) { ... }
    }
} 