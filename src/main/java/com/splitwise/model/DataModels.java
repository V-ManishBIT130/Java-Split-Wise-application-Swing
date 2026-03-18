package com.splitwise.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class DataModels {

    public static class User {
        private int userId;
        private String name;
        private String email;
        private String password;
        private LocalDateTime createdAt;

        public User() {
        }

        public User(int userId, String name, String email, String password, LocalDateTime createdAt) {
            this.userId = userId;
            this.name = name;
            this.email = email;
            this.password = password;
            this.createdAt = createdAt;
        }

        public int getUserId() {
            return userId;
        }

        public void setUserId(int userId) {
            this.userId = userId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public static class Group {
        private int groupId;
        private String name;
        private int createdBy;
        private LocalDateTime createdAt;
        private User creator;

        public Group() {
        }

        public Group(int groupId, String name, int createdBy, LocalDateTime createdAt) {
            this.groupId = groupId;
            this.name = name;
            this.createdBy = createdBy;
            this.createdAt = createdAt;
        }

        public int getGroupId() {
            return groupId;
        }

        public void setGroupId(int groupId) {
            this.groupId = groupId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getCreatedBy() {
            return createdBy;
        }

        public void setCreatedBy(int createdBy) {
            this.createdBy = createdBy;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public User getCreator() {
            return creator;
        }

        public void setCreator(User creator) {
            this.creator = creator;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public static class Expense {
        private int expId;
        private int groupId;
        private int paidBy;
        private BigDecimal amount;
        private String description;
        private LocalDate expDate;
        private LocalDateTime createdAt;
        private User payer;
        private Group group;

        public Expense() {
        }

        public Expense(int expId, int groupId, int paidBy, BigDecimal amount, String description, LocalDate expDate, LocalDateTime createdAt) {
            this.expId = expId;
            this.groupId = groupId;
            this.paidBy = paidBy;
            this.amount = amount;
            this.description = description;
            this.expDate = expDate;
            this.createdAt = createdAt;
        }

        public int getExpId() {
            return expId;
        }

        public void setExpId(int expId) {
            this.expId = expId;
        }

        public int getGroupId() {
            return groupId;
        }

        public void setGroupId(int groupId) {
            this.groupId = groupId;
        }

        public int getPaidBy() {
            return paidBy;
        }

        public void setPaidBy(int paidBy) {
            this.paidBy = paidBy;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public LocalDate getExpDate() {
            return expDate;
        }

        public void setExpDate(LocalDate expDate) {
            this.expDate = expDate;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public User getPayer() {
            return payer;
        }

        public void setPayer(User payer) {
            this.payer = payer;
        }

        public Group getGroup() {
            return group;
        }

        public void setGroup(Group group) {
            this.group = group;
        }
    }

    public static class Share {
        private int expId;
        private int userId;
        private BigDecimal shareAmt;
        private User user;
        private Expense expense;

        public Share() {
        }

        public Share(int expId, int userId, BigDecimal shareAmt) {
            this.expId = expId;
            this.userId = userId;
            this.shareAmt = shareAmt;
        }

        public int getExpId() {
            return expId;
        }

        public void setExpId(int expId) {
            this.expId = expId;
        }

        public int getUserId() {
            return userId;
        }

        public void setUserId(int userId) {
            this.userId = userId;
        }

        public BigDecimal getShareAmt() {
            return shareAmt;
        }

        public void setShareAmt(BigDecimal shareAmt) {
            this.shareAmt = shareAmt;
        }

        public User getUser() {
            return user;
        }

        public void setUser(User user) {
            this.user = user;
        }

        public Expense getExpense() {
            return expense;
        }

        public void setExpense(Expense expense) {
            this.expense = expense;
        }
    }

    public static class Payment {
        private int payId;
        private int fromUser;
        private int toUser;
        private BigDecimal amount;
        private LocalDate payDate;
        private LocalDateTime createdAt;
        private User from;
        private User to;

        public Payment() {
        }

        public Payment(int payId, int fromUser, int toUser, BigDecimal amount, LocalDate payDate, LocalDateTime createdAt) {
            this.payId = payId;
            this.fromUser = fromUser;
            this.toUser = toUser;
            this.amount = amount;
            this.payDate = payDate;
            this.createdAt = createdAt;
        }

        public int getPayId() {
            return payId;
        }

        public void setPayId(int payId) {
            this.payId = payId;
        }

        public int getFromUser() {
            return fromUser;
        }

        public void setFromUser(int fromUser) {
            this.fromUser = fromUser;
        }

        public int getToUser() {
            return toUser;
        }

        public void setToUser(int toUser) {
            this.toUser = toUser;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public LocalDate getPayDate() {
            return payDate;
        }

        public void setPayDate(LocalDate payDate) {
            this.payDate = payDate;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public User getFrom() {
            return from;
        }

        public void setFrom(User from) {
            this.from = from;
        }

        public User getTo() {
            return to;
        }

        public void setTo(User to) {
            this.to = to;
        }
    }
} 