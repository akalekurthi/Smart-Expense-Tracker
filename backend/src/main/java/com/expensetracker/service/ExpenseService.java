package com.expensetracker.service;

import com.expensetracker.dsa.*;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExpenseService {
    
    @Autowired
    private ExpenseRepository expenseRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // DSA implementations
    private final Trie searchTrie = new Trie();
    private final Map<String, BigDecimal> categoryTotals = new HashMap<>();
    private final MaxHeap<CategoryAmount> topCategoriesHeap = new MaxHeap<>();
    private final PrefixSum monthlyExpenses = new PrefixSum();
    
    // Initialize Trie with common expense names and categories
    public ExpenseService() {
        initializeSearchTrie();
    }
    
    private void initializeSearchTrie() {
        // Add common expense names
        searchTrie.insert("groceries");
        searchTrie.insert("grocery shopping");
        searchTrie.insert("restaurant");
        searchTrie.insert("food delivery");
        searchTrie.insert("gas");
        searchTrie.insert("fuel");
        searchTrie.insert("rent");
        searchTrie.insert("mortgage");
        searchTrie.insert("utilities");
        searchTrie.insert("electricity");
        searchTrie.insert("water");
        searchTrie.insert("internet");
        searchTrie.insert("phone");
        searchTrie.insert("transportation");
        searchTrie.insert("uber");
        searchTrie.insert("lyft");
        searchTrie.insert("public transport");
        searchTrie.insert("entertainment");
        searchTrie.insert("movie");
        searchTrie.insert("concert");
        searchTrie.insert("shopping");
        searchTrie.insert("clothes");
        searchTrie.insert("electronics");
        searchTrie.insert("health");
        searchTrie.insert("medical");
        searchTrie.insert("insurance");
        searchTrie.insert("education");
        searchTrie.insert("books");
        searchTrie.insert("courses");
        
        // Add category names
        for (Expense.Category category : Expense.Category.values()) {
            searchTrie.insert(category.name().toLowerCase());
        }
    }
    
    /**
     * Create a new expense
     */
    public Expense createExpense(Expense expense, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        expense.setUser(user);
        expense.setCreatedAt(java.time.LocalDateTime.now());
        expense.setUpdatedAt(java.time.LocalDateTime.now());
        
        // Add to search trie
        searchTrie.insert(expense.getTitle().toLowerCase());
        
        // Update category totals
        updateCategoryTotals(expense.getCategory(), expense.getAmount());
        
        // Update top categories heap
        updateTopCategoriesHeap(expense.getCategory(), expense.getAmount());
        
        // Update monthly expenses prefix sum
        updateMonthlyExpenses(expense.getDate(), expense.getAmount());
        
        return expenseRepository.save(expense);
    }
    
    /**
     * Get expense by ID
     */
    public Expense getExpenseById(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
    }
    
    /**
     * Update expense
     */
    public Expense updateExpense(Long id, Expense expenseDetails) {
        Expense expense = getExpenseById(id);
        
        // Remove old values from data structures
        removeFromDataStructures(expense);
        
        // Update expense fields
        expense.setTitle(expenseDetails.getTitle());
        expense.setDescription(expenseDetails.getDescription());
        expense.setAmount(expenseDetails.getAmount());
        expense.setCategory(expenseDetails.getCategory());
        expense.setPaymentMode(expenseDetails.getPaymentMode());
        expense.setDate(expenseDetails.getDate());
        expense.setType(expenseDetails.getType());
        expense.setUpdatedAt(java.time.LocalDateTime.now());
        
        // Add new values to data structures
        addToDataStructures(expense);
        
        return expenseRepository.save(expense);
    }
    
    /**
     * Delete expense
     */
    public void deleteExpense(Long id) {
        Expense expense = getExpenseById(id);
        removeFromDataStructures(expense);
        expenseRepository.deleteById(id);
    }
    
    /**
     * Get expenses by user with pagination
     */
    public Page<Expense> getExpensesByUser(Long userId, Pageable pageable) {
        return expenseRepository.findByUserId(userId, pageable);
    }
    
    /**
     * Get expenses by user and date range
     */
    public List<Expense> getExpensesByUserAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return expenseRepository.findByUserIdAndDateBetween(userId, startDate, endDate);
    }
    
    /**
     * Smart search using Trie
     */
    public List<String> searchExpenses(String query, int maxResults) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        return searchTrie.getSuggestions(query.trim().toLowerCase(), maxResults);
    }
    
    /**
     * Get top spending categories using Max Heap
     */
    public List<CategoryAmount> getTopSpendingCategories(int limit) {
        return topCategoriesHeap.getTopK(limit);
    }
    
    /**
     * Get category-wise totals using HashMap
     */
    public Map<String, BigDecimal> getCategoryTotals() {
        return new HashMap<>(categoryTotals);
    }
    
    /**
     * Get monthly expense trend using Prefix Sum
     */
    public double getMonthlyExpenseTotal(int monthIndex) {
        if (monthIndex >= 0 && monthIndex < monthlyExpenses.size()) {
            return monthlyExpenses.getPrefixSum(monthIndex);
        }
        return 0.0;
    }
    
    /**
     * Get cumulative expenses for budget tracking
     */
    public double getCumulativeExpenses(int startMonth, int endMonth) {
        if (startMonth >= 0 && endMonth < monthlyExpenses.size() && startMonth <= endMonth) {
            return monthlyExpenses.getRangeSum(startMonth, endMonth);
        }
        return 0.0;
    }
    
    /**
     * Get expenses by category
     */
    public List<Expense> getExpensesByCategory(Long userId, Expense.Category category) {
        return expenseRepository.findByUserIdAndCategory(userId, category);
    }
    
    /**
     * Get total amount by user and date range
     */
    public BigDecimal getTotalAmountByUserAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return expenseRepository.getTotalAmountByUserIdAndDateRange(userId, startDate, endDate);
    }
    
    /**
     * Get category-wise totals by user and date range
     */
    public Map<String, BigDecimal> getCategoryWiseTotalsByUserAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        List<Object[]> results = expenseRepository.getCategoryWiseTotalsByUserIdAndDateRange(userId, startDate, endDate);
        Map<String, BigDecimal> categoryTotals = new HashMap<>();
        
        for (Object[] result : results) {
            Expense.Category category = (Expense.Category) result[0];
            BigDecimal amount = (BigDecimal) result[1];
            categoryTotals.put(category.name(), amount);
        }
        
        return categoryTotals;
    }
    
    /**
     * Get monthly totals by user and year
     */
    public Map<Integer, BigDecimal> getMonthlyTotalsByUserAndYear(Long userId, int year) {
        List<Object[]> results = expenseRepository.getMonthlyTotalsByUserIdAndYear(userId, year);
        Map<Integer, BigDecimal> monthlyTotals = new HashMap<>();
        
        for (Object[] result : results) {
            Integer month = (Integer) result[0];
            BigDecimal amount = (BigDecimal) result[1];
            monthlyTotals.put(month, amount);
        }
        
        return monthlyTotals;
    }
    
    /**
     * Get recent expenses
     */
    public List<Expense> getRecentExpenses(Long userId, int limit) {
        Pageable pageable = Pageable.ofSize(limit);
        return expenseRepository.findRecentExpensesByUserIdOrderByDateDesc(userId, pageable);
    }
    
    /**
     * Get top expenses by amount
     */
    public List<Expense> getTopExpensesByAmount(Long userId, int limit) {
        Pageable pageable = Pageable.ofSize(limit);
        return expenseRepository.findTopExpensesByUserIdOrderByAmountDesc(userId, pageable);
    }
    
    /**
     * Get expenses by title search
     */
    public List<Expense> searchExpensesByTitle(Long userId, String title) {
        return expenseRepository.findByUserIdAndTitleContainingIgnoreCase(userId, title);
    }
    
    // Helper methods for DSA operations
    private void updateCategoryTotals(Expense.Category category, BigDecimal amount) {
        categoryTotals.merge(category.name(), amount, BigDecimal::add);
    }
    
    private void updateTopCategoriesHeap(Expense.Category category, BigDecimal amount) {
        CategoryAmount categoryAmount = new CategoryAmount(category.name(), amount);
        topCategoriesHeap.insert(categoryAmount);
    }
    
    private void updateMonthlyExpenses(LocalDate date, BigDecimal amount) {
        int monthIndex = date.getMonthValue() - 1; // 0-based index
        monthlyExpenses.add(amount.doubleValue());
    }
    
    private void removeFromDataStructures(Expense expense) {
        // Remove from category totals
        categoryTotals.merge(expense.getCategory().name(), expense.getAmount(), 
                (oldAmount, removeAmount) -> oldAmount.subtract(removeAmount));
        
        // Note: For simplicity, we're not removing from heap and prefix sum
        // In a production system, you'd want more sophisticated update mechanisms
    }
    
    private void addToDataStructures(Expense expense) {
        updateCategoryTotals(expense.getCategory(), expense.getAmount());
        updateTopCategoriesHeap(expense.getCategory(), expense.getAmount());
        updateMonthlyExpenses(expense.getDate(), expense.getAmount());
    }
    
    // Inner class for Max Heap operations
    public static class CategoryAmount implements Comparable<CategoryAmount> {
        private final String category;
        private final BigDecimal amount;
        
        public CategoryAmount(String category, BigDecimal amount) {
            this.category = category;
            this.amount = amount;
        }
        
        public String getCategory() {
            return category;
        }
        
        public BigDecimal getAmount() {
            return amount;
        }
        
        @Override
        public int compareTo(CategoryAmount other) {
            return this.amount.compareTo(other.amount);
        }
        
        @Override
        public String toString() {
            return String.format("%s: $%.2f", category, amount);
        }
    }
}
