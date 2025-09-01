package com.expensetracker.service;

import com.expensetracker.dsa.ExpenseSettlementGraph;
import com.expensetracker.model.*;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.FamilyGroupRepository;
import com.expensetracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FamilyGroupService {
    
    @Autowired
    private FamilyGroupRepository familyGroupRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ExpenseRepository expenseRepository;
    
    /**
     * Create a new family group
     */
    public FamilyGroup createFamilyGroup(FamilyGroup familyGroup, Long creatorId) {
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        familyGroup.setCreatedAt(java.time.LocalDateTime.now());
        familyGroup.setUpdatedAt(java.time.LocalDateTime.now());
        
        // Add creator as member
        familyGroup.getMembers().add(creator);
        
        return familyGroupRepository.save(familyGroup);
    }
    
    /**
     * Add member to family group
     */
    public FamilyGroup addMemberToGroup(Long groupId, Long userId) {
        FamilyGroup group = familyGroupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Family group not found"));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        group.getMembers().add(user);
        group.setUpdatedAt(java.time.LocalDateTime.now());
        
        return familyGroupRepository.save(group);
    }
    
    /**
     * Remove member from family group
     */
    public FamilyGroup removeMemberFromGroup(Long groupId, Long userId) {
        FamilyGroup group = familyGroupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Family group not found"));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        group.getMembers().remove(user);
        group.setUpdatedAt(java.time.LocalDateTime.now());
        
        return familyGroupRepository.save(group);
    }
    
    /**
     * Get family group by ID
     */
    public FamilyGroup getFamilyGroupById(Long id) {
        return familyGroupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Family group not found"));
    }
    
    /**
     * Get all family groups for a user
     */
    public List<FamilyGroup> getFamilyGroupsByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return new ArrayList<>(user.getFamilyGroups());
    }
    
    /**
     * Add expense to family group
     */
    public Expense addExpenseToGroup(Long groupId, Expense expense, Long paidByUserId) {
        FamilyGroup group = getFamilyGroupById(groupId);
        User paidByUser = userRepository.findById(paidByUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Verify user is member of the group
        if (!group.getMembers().contains(paidByUser)) {
            throw new RuntimeException("User is not a member of this family group");
        }
        
        expense.setUser(paidByUser);
        expense.setFamilyGroup(group);
        expense.setCreatedAt(java.time.LocalDateTime.now());
        expense.setUpdatedAt(java.time.LocalDateTime.now());
        
        return expenseRepository.save(expense);
    }
    
    /**
     * Get expenses by family group
     */
    public List<Expense> getExpensesByFamilyGroup(Long groupId) {
        return expenseRepository.findByFamilyGroupId(groupId);
    }
    
    /**
     * Get expenses by family group and date range
     */
    public List<Expense> getExpensesByFamilyGroupAndDateRange(Long groupId, LocalDate startDate, LocalDate endDate) {
        return expenseRepository.findByFamilyGroupIdAndDateBetween(groupId, startDate, endDate);
    }
    
    /**
     * Calculate settlement using Graph-based algorithm
     */
    public ExpenseSettlementGraph.SettlementSummary calculateSettlement(Long groupId, LocalDate startDate, LocalDate endDate) {
        FamilyGroup group = getFamilyGroupById(groupId);
        List<Expense> expenses = getExpensesByFamilyGroupAndDateRange(groupId, startDate, endDate);
        
        // Get member usernames
        List<String> memberNames = group.getMembers().stream()
                .map(User::getUsername)
                .collect(Collectors.toList());
        
        // Create settlement graph
        ExpenseSettlementGraph settlementGraph = new ExpenseSettlementGraph(memberNames);
        
        // Add expenses to the graph
        for (Expense expense : expenses) {
            String paidBy = expense.getUser().getUsername();
            double amount = expense.getAmount().doubleValue();
            
            // For now, split equally among all members
            // In a real application, you'd want to support custom splits
            List<String> splitBetween = memberNames;
            
            settlementGraph.addExpense(paidBy, amount, splitBetween);
        }
        
        return settlementGraph.getSettlementSummary();
    }
    
    /**
     * Get optimal settlement transactions
     */
    public List<ExpenseSettlementGraph.Transaction> getOptimalSettlement(Long groupId, LocalDate startDate, LocalDate endDate) {
        ExpenseSettlementGraph.SettlementSummary summary = calculateSettlement(groupId, startDate, endDate);
        return summary.transactions;
    }
    
    /**
     * Get settlement summary with net amounts
     */
    public Map<String, Object> getSettlementSummary(Long groupId, LocalDate startDate, LocalDate endDate) {
        ExpenseSettlementGraph.SettlementSummary summary = calculateSettlement(groupId, startDate, endDate);
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalAmount", summary.totalAmount);
        result.put("minimumTransactions", summary.minimumTransactions);
        result.put("isBalanced", summary.isBalanced);
        result.put("netAmounts", summary.netAmounts);
        result.put("transactions", summary.transactions);
        
        return result;
    }
    
    /**
     * Get group expense statistics
     */
    public Map<String, Object> getGroupExpenseStatistics(Long groupId, LocalDate startDate, LocalDate endDate) {
        List<Expense> expenses = getExpensesByFamilyGroupAndDateRange(groupId, startDate, endDate);
        
        Map<String, Object> statistics = new HashMap<>();
        
        // Total expenses
        BigDecimal totalExpenses = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        statistics.put("totalExpenses", totalExpenses);
        
        // Category-wise breakdown
        Map<String, BigDecimal> categoryBreakdown = expenses.stream()
                .collect(Collectors.groupingBy(
                        expense -> expense.getCategory().name(),
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)
                ));
        statistics.put("categoryBreakdown", categoryBreakdown);
        
        // Payment mode breakdown
        Map<String, BigDecimal> paymentModeBreakdown = expenses.stream()
                .collect(Collectors.groupingBy(
                        expense -> expense.getPaymentMode().name(),
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)
                ));
        statistics.put("paymentModeBreakdown", paymentModeBreakdown);
        
        // Member-wise breakdown
        Map<String, BigDecimal> memberBreakdown = expenses.stream()
                .collect(Collectors.groupingBy(
                        expense -> expense.getUser().getUsername(),
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)
                ));
        statistics.put("memberBreakdown", memberBreakdown);
        
        // Average expense per day
        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
        BigDecimal averagePerDay = totalExpenses.divide(BigDecimal.valueOf(daysBetween), 2, BigDecimal.ROUND_HALF_UP);
        statistics.put("averagePerDay", averagePerDay);
        
        // Number of expenses
        statistics.put("totalCount", expenses.size());
        
        return statistics;
    }
    
    /**
     * Get group members
     */
    public List<User> getGroupMembers(Long groupId) {
        FamilyGroup group = getFamilyGroupById(groupId);
        return new ArrayList<>(group.getMembers());
    }
    
    /**
     * Update family group details
     */
    public FamilyGroup updateFamilyGroup(Long id, FamilyGroup groupDetails) {
        FamilyGroup group = getFamilyGroupById(id);
        
        group.setName(groupDetails.getName());
        group.setDescription(groupDetails.getDescription());
        group.setUpdatedAt(java.time.LocalDateTime.now());
        
        return familyGroupRepository.save(group);
    }
    
    /**
     * Delete family group
     */
    public void deleteFamilyGroup(Long id) {
        FamilyGroup group = getFamilyGroupById(id);
        
        // Check if group has no expenses
        List<Expense> expenses = getExpensesByFamilyGroup(id);
        if (!expenses.isEmpty()) {
            throw new RuntimeException("Cannot delete group with existing expenses");
        }
        
        familyGroupRepository.deleteById(id);
    }
    
    /**
     * Get groups where user is a member
     */
    public List<FamilyGroup> getGroupsByMember(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return new ArrayList<>(user.getFamilyGroups());
    }
    
    /**
     * Check if user is member of group
     */
    public boolean isUserMemberOfGroup(Long userId, Long groupId) {
        FamilyGroup group = getFamilyGroupById(groupId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return group.getMembers().contains(user);
    }
}
