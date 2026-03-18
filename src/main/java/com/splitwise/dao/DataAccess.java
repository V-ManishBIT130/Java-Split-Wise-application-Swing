package com.splitwise.dao;

import com.splitwise.model.DataModels;
import com.splitwise.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DataAccess {

    // User DAO Interface
    public interface UserDAO {
        DataModels.User findById(int userId) throws SQLException;
        DataModels.User findByEmail(String email) throws SQLException;
        List<DataModels.User> findAll() throws SQLException;
        List<DataModels.User> findByGroupId(int groupId) throws SQLException;
        boolean authenticate(String email, String password) throws SQLException;
        DataModels.User create(DataModels.User user) throws SQLException;
        void update(DataModels.User user) throws SQLException;
        void delete(int userId) throws SQLException;
    }

    // User DAO Implementation
    public static class UserDAOImpl implements UserDAO {
        private static final Logger logger = LoggerFactory.getLogger(UserDAOImpl.class);

        @Override
        public DataModels.User findById(int userId) throws SQLException {
            String sql = "SELECT * FROM users WHERE user_id = ?";
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, userId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapUser(rs);
                    }
                }
            } catch (SQLException e) {
                logger.error("Error finding user by ID: {}", userId, e);
                throw e;
            }
            return null;
        }

        @Override
        public DataModels.User findByEmail(String email) throws SQLException {
            String sql = "SELECT * FROM users WHERE email = ?";
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, email);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapUser(rs);
                    }
                }
            } catch (SQLException e) {
                logger.error("Error finding user by email: {}", email, e);
                throw e;
            }
            return null;
        }

        @Override
        public List<DataModels.User> findAll() throws SQLException {
            List<DataModels.User> users = new ArrayList<>();
            String sql = "SELECT * FROM users";
            try (Connection conn = DBUtil.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    users.add(mapUser(rs));
                }
            }
            return users;
        }

        @Override
        public List<DataModels.User> findByGroupId(int groupId) throws SQLException {
            List<DataModels.User> users = new ArrayList<>();
            String sql = "SELECT u.* FROM users u JOIN group_members gm ON u.user_id = gm.user_id WHERE gm.group_id = ?";
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, groupId);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        users.add(mapUser(rs));
                    }
                }
            }
            return users;
        }

        @Override
        public boolean authenticate(String email, String password) throws SQLException {
            String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, email);
                stmt.setString(2, password);
                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next();
                }
            }
        }

        @Override
        public DataModels.User create(DataModels.User user) throws SQLException {
            String sql = "INSERT INTO users (name, email, password) VALUES (?, ?, ?)";
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, user.getName());
                stmt.setString(2, user.getEmail());
                stmt.setString(3, user.getPassword());

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Creating user failed, no rows affected.");
                }

                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        user.setUserId(generatedKeys.getInt(1));
                        return user;
                    } else {
                        throw new SQLException("Creating user failed, no ID obtained.");
                    }
                }
            }
        }

        @Override
        public void update(DataModels.User user) throws SQLException {
            String sql = "UPDATE users SET name = ?, email = ?, password = ? WHERE user_id = ?";
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, user.getName());
                stmt.setString(2, user.getEmail());
                stmt.setString(3, user.getPassword());
                stmt.setInt(4, user.getUserId());

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Updating user failed, no rows affected.");
                }
            }
        }

        @Override
        public void delete(int userId) throws SQLException {
            String sql = "DELETE FROM users WHERE user_id = ?";
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, userId);

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Deleting user failed, no rows affected.");
                }
            }
        }

        private DataModels.User mapUser(ResultSet rs) throws SQLException {
            DataModels.User user = new DataModels.User();
            user.setUserId(rs.getInt("user_id"));
            user.setName(rs.getString("name"));
            user.setEmail(rs.getString("email"));
            user.setPassword(rs.getString("password"));
            Timestamp createdAt = rs.getTimestamp("created_at");
            if (createdAt != null) {
                user.setCreatedAt(createdAt.toLocalDateTime());
            }
            return user;
        }
    }

    // Group DAO Interface
    public interface GroupDAO {
        DataModels.Group findById(int groupId) throws SQLException;
        List<DataModels.Group> findAll() throws SQLException;
        List<DataModels.Group> findByUserId(int userId) throws SQLException;
        DataModels.Group create(DataModels.Group group) throws SQLException;
        void update(DataModels.Group group) throws SQLException;
        void delete(int groupId) throws SQLException;
        boolean addMember(int groupId, int userId) throws SQLException;
        boolean removeMember(int groupId, int userId) throws SQLException;
    }

    // Group DAO Implementation
    public static class GroupDAOImpl implements GroupDAO {
        private static final Logger logger = LoggerFactory.getLogger(GroupDAOImpl.class);

        @Override
        public DataModels.Group findById(int groupId) throws SQLException {
            String sql = "SELECT * FROM user_groups WHERE group_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, groupId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapGroup(rs);
                    }
                }
            }
            return null;
        }

        @Override
        public List<DataModels.Group> findAll() throws SQLException {
            List<DataModels.Group> groups = new ArrayList<>();
            String sql = "SELECT * FROM user_groups";

            try (Connection conn = DBUtil.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    groups.add(mapGroup(rs));
                }
            }
            return groups;
        }

        @Override
        public List<DataModels.Group> findByUserId(int userId) throws SQLException {
            List<DataModels.Group> groups = new ArrayList<>();
            String sql = "SELECT g.* FROM user_groups g " +
                         "JOIN group_members gm ON g.group_id = gm.group_id " +
                         "WHERE gm.user_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, userId);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        groups.add(mapGroup(rs));
                    }
                }
            }
            return groups;
        }

        @Override
        public DataModels.Group create(DataModels.Group group) throws SQLException {
            String sql = "INSERT INTO user_groups (name, created_by) VALUES (?, ?)";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, group.getName());
                stmt.setInt(2, group.getCreatedBy());

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Creating group failed, no rows affected.");
                }

                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        group.setGroupId(generatedKeys.getInt(1));
                        return group;
                    } else {
                        throw new SQLException("Creating group failed, no ID obtained.");
                    }
                }
            }
        }

        @Override
        public void update(DataModels.Group group) throws SQLException {
            String sql = "UPDATE user_groups SET name = ? WHERE group_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, group.getName());
                stmt.setInt(2, group.getGroupId());

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Updating group failed, no rows affected.");
                }
            }
        }

        @Override
        public void delete(int groupId) throws SQLException {
            String sql = "DELETE FROM user_groups WHERE group_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, groupId);

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Deleting group failed, no rows affected.");
                }
            }
        }

        @Override
        public boolean addMember(int groupId, int userId) throws SQLException {
            String sql = "INSERT INTO group_members (group_id, user_id) VALUES (?, ?)";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, groupId);
                stmt.setInt(2, userId);

                int affectedRows = stmt.executeUpdate();
                return affectedRows > 0;
            } catch (SQLException e) {
                // Check for duplicate key exception (user already in group)
                if (e.getErrorCode() == 1062) {
                    logger.warn("User {} is already a member of group {}", userId, groupId);
                    return false;
                }
                logger.error("Error adding member to group. Group ID: {}, User ID: {}", groupId, userId, e);
                throw e;
            }
        }

        @Override
        public boolean removeMember(int groupId, int userId) throws SQLException {
            String sql = "DELETE FROM group_members WHERE group_id = ? AND user_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, groupId);
                stmt.setInt(2, userId);

                int affectedRows = stmt.executeUpdate();
                return affectedRows > 0;
            } catch (SQLException e) {
                logger.error("Error removing member from group. Group ID: {}, User ID: {}", groupId, userId, e);
                throw e;
            }
        }

        private DataModels.Group mapGroup(ResultSet rs) throws SQLException {
            DataModels.Group group = new DataModels.Group();
            group.setGroupId(rs.getInt("group_id"));
            group.setName(rs.getString("name"));
            group.setCreatedBy(rs.getInt("created_by"));

            Timestamp createdAt = rs.getTimestamp("created_at");
            if (createdAt != null) {
                group.setCreatedAt(createdAt.toLocalDateTime());
            }

            return group;
        }
    }

    // Expense DAO Interface
    public interface ExpenseDAO {
        DataModels.Expense findById(int expId) throws SQLException;
        List<DataModels.Expense> findAll() throws SQLException;
        List<DataModels.Expense> findByGroupId(int groupId) throws SQLException;
        List<DataModels.Expense> findByUserId(int userId) throws SQLException;

        /**
         * Finds the total amount spent by a specific user as the payer.
         * @param userId The ID of the user who paid.
         * @return The total amount spent by the user.
         * @throws SQLException If a database error occurs.
         */
        BigDecimal getTotalSpentByUserId(int userId) throws SQLException;

        DataModels.Expense create(DataModels.Expense expense) throws SQLException;
        void update(DataModels.Expense expense) throws SQLException;
        void delete(int expId) throws SQLException;
    }

    // Expense DAO Implementation
    public static class ExpenseDAOImpl implements ExpenseDAO {
        private static final Logger logger = LoggerFactory.getLogger(ExpenseDAOImpl.class);

        @Override
        public DataModels.Expense findById(int expId) throws SQLException {
            String sql = "SELECT * FROM expenses WHERE exp_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, expId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapExpense(rs);
                    }
                }
            }
            return null;
        }

        @Override
        public List<DataModels.Expense> findAll() throws SQLException {
            List<DataModels.Expense> expenses = new ArrayList<>();
            String sql = "SELECT * FROM expenses";

            try (Connection conn = DBUtil.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    expenses.add(mapExpense(rs));
                }
            }
            return expenses;
        }

        @Override
        public List<DataModels.Expense> findByGroupId(int groupId) throws SQLException {
            List<DataModels.Expense> expenses = new ArrayList<>();
            String sql = "SELECT * FROM expenses WHERE group_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, groupId);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        expenses.add(mapExpense(rs));
                    }
                }
            }
            return expenses;
        }

        @Override
        public List<DataModels.Expense> findByUserId(int userId) throws SQLException {
            List<DataModels.Expense> expenses = new ArrayList<>();
            String sql = "SELECT e.* FROM expenses e " +
                         "JOIN shares s ON e.exp_id = s.exp_id " +
                         "WHERE s.user_id = ? OR e.paid_by = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, userId);
                stmt.setInt(2, userId);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        expenses.add(mapExpense(rs));
                    }
                }
            }
            return expenses;
        }

        @Override
        public BigDecimal getTotalSpentByUserId(int userId) throws SQLException {
            BigDecimal totalSpent = BigDecimal.ZERO;
            String sql = "SELECT SUM(amount) FROM expenses WHERE paid_by = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, userId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        totalSpent = rs.getBigDecimal(1);
                        if (totalSpent == null) {
                            totalSpent = BigDecimal.ZERO;
                        }
                    }
                }
            }
            return totalSpent;
        }

        @Override
        public DataModels.Expense create(DataModels.Expense expense) throws SQLException {
            String sql = "INSERT INTO expenses (group_id, paid_by, amount, description, exp_date) VALUES (?, ?, ?, ?, ?)";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, expense.getGroupId());
                stmt.setInt(2, expense.getPaidBy());
                stmt.setBigDecimal(3, expense.getAmount());
                stmt.setString(4, expense.getDescription());
                stmt.setDate(5, Date.valueOf(expense.getExpDate()));

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Creating expense failed, no rows affected.");
                }

                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        expense.setExpId(generatedKeys.getInt(1));
                        return expense;
                    } else {
                        throw new SQLException("Creating expense failed, no ID obtained.");
                    }
                }
            }
        }

        @Override
        public void update(DataModels.Expense expense) throws SQLException {
            String sql = "UPDATE expenses SET group_id = ?, paid_by = ?, amount = ?, description = ?, exp_date = ? WHERE exp_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, expense.getGroupId());
                stmt.setInt(2, expense.getPaidBy());
                stmt.setBigDecimal(3, expense.getAmount());
                stmt.setString(4, expense.getDescription());
                stmt.setDate(5, Date.valueOf(expense.getExpDate()));
                stmt.setInt(6, expense.getExpId());

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Updating expense failed, no rows affected.");
                }
            }
        }

        @Override
        public void delete(int expId) throws SQLException {
            String sql = "DELETE FROM expenses WHERE exp_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, expId);

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Deleting expense failed, no rows affected.");
                }
            }
        }

        private DataModels.Expense mapExpense(ResultSet rs) throws SQLException {
            DataModels.Expense expense = new DataModels.Expense();
            expense.setExpId(rs.getInt("exp_id"));
            expense.setGroupId(rs.getInt("group_id"));
            expense.setPaidBy(rs.getInt("paid_by"));
            expense.setAmount(rs.getBigDecimal("amount"));
            expense.setDescription(rs.getString("description"));

            Date expDate = rs.getDate("exp_date");
            if (expDate != null) {
                expense.setExpDate(expDate.toLocalDate());
            }

            Timestamp createdAt = rs.getTimestamp("created_at");
            if (createdAt != null) {
                expense.setCreatedAt(createdAt.toLocalDateTime());
            }

            return expense;
        }
    }

    // Share DAO Interface
    public interface ShareDAO {
        DataModels.Share findByExpIdAndUserId(int expId, int userId) throws SQLException;
        List<DataModels.Share> findByExpId(int expId) throws SQLException;
        List<DataModels.Share> findByUserId(int userId) throws SQLException;
        DataModels.Share create(DataModels.Share share) throws SQLException;
        void update(DataModels.Share share) throws SQLException;
        void delete(int expId, int userId) throws SQLException;
        void deleteByExpId(int expId) throws SQLException;
    }

    // Share DAO Implementation
    public static class ShareDAOImpl implements ShareDAO {
        private static final Logger logger = LoggerFactory.getLogger(ShareDAOImpl.class);

        @Override
        public DataModels.Share findByExpIdAndUserId(int expId, int userId) throws SQLException {
            String sql = "SELECT * FROM shares WHERE exp_id = ? AND user_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, expId);
                stmt.setInt(2, userId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapShare(rs);
                    }
                }
            }
            return null;
        }

        @Override
        public List<DataModels.Share> findByExpId(int expId) throws SQLException {
            List<DataModels.Share> shares = new ArrayList<>();
            String sql = "SELECT * FROM shares WHERE exp_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, expId);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        shares.add(mapShare(rs));
                    }
                }
            }
            return shares;
        }

        @Override
        public List<DataModels.Share> findByUserId(int userId) throws SQLException {
            List<DataModels.Share> shares = new ArrayList<>();
            String sql = "SELECT * FROM shares WHERE user_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, userId);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        shares.add(mapShare(rs));
                    }
                }
            }
            return shares;
        }

        @Override
        public DataModels.Share create(DataModels.Share share) throws SQLException {
            String sql = "INSERT INTO shares (exp_id, user_id, share_amt) VALUES (?, ?, ?)";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, share.getExpId());
                stmt.setInt(2, share.getUserId());
                stmt.setBigDecimal(3, share.getShareAmt());

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Creating share failed, no rows affected.");
                }

                return share;
            }
        }

        @Override
        public void update(DataModels.Share share) throws SQLException {
            String sql = "UPDATE shares SET share_amt = ? WHERE exp_id = ? AND user_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setBigDecimal(1, share.getShareAmt());
                stmt.setInt(2, share.getExpId());
                stmt.setInt(3, share.getUserId());

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Updating share failed, no rows affected.");
                }
            }
        }

        @Override
        public void delete(int expId, int userId) throws SQLException {
            String sql = "DELETE FROM shares WHERE exp_id = ? AND user_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, expId);
                stmt.setInt(2, userId);

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Deleting share failed, no rows affected.");
                }
            }
        }

        @Override
        public void deleteByExpId(int expId) throws SQLException {
            String sql = "DELETE FROM shares WHERE exp_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, expId);

                stmt.executeUpdate();
            }
        }

        private DataModels.Share mapShare(ResultSet rs) throws SQLException {
            DataModels.Share share = new DataModels.Share();
            share.setExpId(rs.getInt("exp_id"));
            share.setUserId(rs.getInt("user_id"));
            share.setShareAmt(rs.getBigDecimal("share_amt"));
            return share;
        }
    }

    // Payment DAO Interface
    public interface PaymentDAO {
        DataModels.Payment findById(int payId) throws SQLException;
        List<DataModels.Payment> findAll() throws SQLException;
        List<DataModels.Payment> findByFromUser(int fromUserId) throws SQLException;
        List<DataModels.Payment> findByToUser(int toUserId) throws SQLException;
        DataModels.Payment create(DataModels.Payment payment) throws SQLException;
        void update(DataModels.Payment payment) throws SQLException;
        void delete(int payId) throws SQLException;
    }

    // Payment DAO Implementation
    public static class PaymentDAOImpl implements PaymentDAO {
        private static final Logger logger = LoggerFactory.getLogger(PaymentDAOImpl.class);

        @Override
        public DataModels.Payment findById(int payId) throws SQLException {
            String sql = "SELECT * FROM payments WHERE pay_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, payId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapPayment(rs);
                    }
                }
            }
            return null;
        }

        @Override
        public List<DataModels.Payment> findAll() throws SQLException {
            List<DataModels.Payment> payments = new ArrayList<>();
            String sql = "SELECT * FROM payments";

            try (Connection conn = DBUtil.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    payments.add(mapPayment(rs));
                }
            }
            return payments;
        }

        @Override
        public List<DataModels.Payment> findByFromUser(int fromUserId) throws SQLException {
            List<DataModels.Payment> payments = new ArrayList<>();
            String sql = "SELECT * FROM payments WHERE from_user_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, fromUserId);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        payments.add(mapPayment(rs));
                    }
                }
            }
            return payments;
        }

        @Override
        public List<DataModels.Payment> findByToUser(int toUserId) throws SQLException {
            List<DataModels.Payment> payments = new ArrayList<>();
            String sql = "SELECT * FROM payments WHERE to_user_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, toUserId);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        payments.add(mapPayment(rs));
                    }
                }
            }
            return payments;
        }

        @Override
        public DataModels.Payment create(DataModels.Payment payment) throws SQLException {
            String sql = "INSERT INTO payments (from_user_id, to_user_id, amount, pay_date) VALUES (?, ?, ?, ?)";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, payment.getFromUser());
                stmt.setInt(2, payment.getToUser());
                stmt.setBigDecimal(3, payment.getAmount());
                stmt.setDate(4, Date.valueOf(payment.getPayDate()));

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Creating payment failed, no rows affected.");
                }

                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        payment.setPayId(generatedKeys.getInt(1));
                        return payment;
                    } else {
                        throw new SQLException("Creating payment failed, no ID obtained.");
                    }
                }
            }
        }

        @Override
        public void update(DataModels.Payment payment) throws SQLException {
            String sql = "UPDATE payments SET from_user_id = ?, to_user_id = ?, amount = ?, pay_date = ? WHERE pay_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, payment.getFromUser());
                stmt.setInt(2, payment.getToUser());
                stmt.setBigDecimal(3, payment.getAmount());
                stmt.setDate(4, Date.valueOf(payment.getPayDate()));
                stmt.setInt(5, payment.getPayId());

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Updating payment failed, no rows affected.");
                }
            }
        }

        @Override
        public void delete(int payId) throws SQLException {
            String sql = "DELETE FROM payments WHERE pay_id = ?";

            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, payId);

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Deleting payment failed, no rows affected.");
                }
            }
        }

        private DataModels.Payment mapPayment(ResultSet rs) throws SQLException {
            DataModels.Payment payment = new DataModels.Payment();
            payment.setPayId(rs.getInt("pay_id"));
            payment.setFromUser(rs.getInt("from_user_id"));
            payment.setToUser(rs.getInt("to_user_id"));
            payment.setAmount(rs.getBigDecimal("amount"));

            Date payDate = rs.getDate("pay_date");
            if (payDate != null) {
                payment.setPayDate(payDate.toLocalDate());
            }

            Timestamp createdAt = rs.getTimestamp("created_at");
            if (createdAt != null) {
                payment.setCreatedAt(createdAt.toLocalDateTime());
            }

            return payment;
        }
    }
} 