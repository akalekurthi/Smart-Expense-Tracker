package com.expensetracker.controller;

import com.expensetracker.model.Expense;
import com.expensetracker.service.ExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/expenses")
@CrossOrigin(origins = "http://localhost:3000")
public class ExpenseController {
    
    @Autowired
    private ExpenseService expenseService;
    
    /**
     * Create a new expense
     */
    @PostMapping
    public ResponseEntity<Expense> createExpense(@RequestBody Expense expense, @RequestParam Long userId) {
        Expense createdExpense = expenseService.createExpense(expense, userId);
        return ResponseEntity.ok(createdExpense);
    }
    
    /**
     * Get expense by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Expense> getExpenseById(@PathVariable Long id) {
        Expense expense = expenseService.getExpenseById(id);
        return ResponseEntity.ok(expense);
    }
    
    /**
     * Update expense
     */
    @PutMapping("/{id}")
    public ResponseEntity<Expense> updateExpense(@PathVariable Long id, @RequestBody Expense expenseDetails) {
        Expense updatedExpense = expenseService.updateExpense(id, expenseDetails);
        return ResponseEntity.ok(updatedExpense);
    }
    
    /**
     * Delete expense
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Get expenses by user with pagination
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<Expense>> getExpensesByUser(@PathVariable Long userId, Pageable pageable) {
        Page<Expense> expenses = expenseService.getExpensesByUser(userId, pageable);
        return ResponseEntity.ok(expenses);
    }
    
    /**
     * Get expenses by user and date range
     */
    @GetMapping("/user/{userId}/date-range")
    public ResponseEntity<List<Expense>> getExpensesByUserAndDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        List<Expense> expenses = expenseService.getExpensesByUserAndDateRange(userId, startDate, endDate);
        return ResponseEntity.ok(expenses);
    }
    
    /**
     * Smart search using Trie
     */
    @GetMapping("/search")
    public ResponseEntity<List<String>> searchExpenses(
            @RequestParam String query,
            @RequestParam(defaultValue = "10") int maxResults) {
        
        List<String> suggestions = expenseService.searchExpenses(query, maxResults);
        return ResponseEntity.ok(suggestions);
    }
    
    /**
     * Get top spending categories using Max Heap
     */
    @GetMapping("/top-categories")
    public ResponseEntity<List<ExpenseService.CategoryAmount>> getTopSpendingCategories(
            @RequestParam(defaultValue = "5") int limit) {
        
        List<ExpenseService.CategoryAmount> topCategories = expenseService.getTopSpendingCategories(limit);
        return ResponseEntity.ok(topCategories);
    }
    
    /**
     * Get category-wise totals using HashMap
     */
    @GetMapping("/category-totals")
    public ResponseEntity<Map<String, BigDecimal>> getCategoryTotals() {
        Map<String, BigDecimal> categoryTotals = expenseService.getCategoryTotals();
        return ResponseEntity.ok(categoryTotals);
    }
    
    /**
     * Get monthly expense trend using Prefix Sum
     */
    @GetMapping("/monthly-trend/{monthIndex}")
    public ResponseEntity<Double> getMonthlyExpenseTotal(@PathVariable int monthIndex) {
        double monthlyTotal = expenseService.getMonthlyExpenseTotal(monthIndex);
        return ResponseEntity.ok(monthlyTotal);
    }
    
    /**
     * Get cumulative expenses for budget tracking
     */
    @GetMapping("/cumulative")
    public ResponseEntity<Double> getCumulativeExpenses(
            @RequestParam int startMonth,
            @RequestParam int endMonth) {
        
        double cumulative = expenseService.getCumulativeExpenses(startMonth, endMonth);
        return ResponseEntity.ok(cumulative);
    }
    
    /**
     * Get expenses by category
     */
    @GetMapping("/user/{userId}/category/{category}")
    public ResponseEntity<List<Expense>> getExpensesByCategory(
            @PathVariable Long userId,
            @PathVariable Expense.Category category) {
        
        List<Expense> expenses = expenseService.getExpensesByCategory(userId, category);
        return ResponseEntity.ok(expenses);
    }
    
    /**
     * Get total amount by user and date range
     */
    @GetMapping("/user/{userId}/total")
    public ResponseEntity<BigDecimal> getTotalAmountByUserAndDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        BigDecimal total = expenseService.getTotalAmountByUserAndDateRange(userId, startDate, endDate);
        return ResponseEntity.ok(total);
    }
    
    /**
     * Get category-wise totals by user and date range
     */
    @GetMapping("/user/{userId}/category-totals")
    public ResponseEntity<Map<String, BigDecimal>> getCategoryWiseTotalsByUserAndDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        Map<String, BigDecimal> categoryTotals = expenseService.getCategoryWiseTotalsByUserAndDateRange(userId, startDate, endDate);
        return ResponseEntity.ok(categoryTotals);
    }
    
    /**
     * Get monthly totals by user and year
     */
    @GetMapping("/user/{userId}/monthly/{year}")
    public ResponseEntity<Map<Integer, BigDecimal>> getMonthlyTotalsByUserAndYear(
            @PathVariable Long userId,
            @PathVariable int year) {
        
        Map<Integer, BigDecimal> monthlyTotals = expenseService.getMonthlyTotalsByUserAndYear(userId, year);
        return ResponseEntity.ok(monthlyTotals);
    }
    
    /**
     * Get recent expenses
     */
    @GetMapping("/user/{userId}/recent")
    public ResponseEntity<List<Expense>> getRecentExpenses(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        
        List<Expense> recentExpenses = expenseService.getRecentExpenses(userId, limit);
        return ResponseEntity.ok(recentExpenses);
    }
    
    /**
     * Get top expenses by amount
     */
    @GetMapping("/user/{userId}/top")
    public ResponseEntity<List<Expense>> getTopExpensesByAmount(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        
        List<Expense> topExpenses = expenseService.getTopExpensesByAmount(userId, limit);
        return ResponseEntity.ok(topExpenses);
    }
    
    /**
     * Search expenses by title
     */
    @GetMapping("/user/{userId}/search-title")
    public ResponseEntity<List<Expense>> searchExpensesByTitle(
            @PathVariable Long userId,
            @RequestParam String title) {
        
        List<Expense> expenses = expenseService.searchExpensesByTitle(userId, title);
        return ResponseEntity.ok(expenses);
    }
    
    /**
     * Get expense analytics summary
     */
    @GetMapping("/user/{userId}/analytics")
    public ResponseEntity<Map<String, Object>> getExpenseAnalytics(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        Map<String, Object> analytics = new java.util.HashMap<>();
        
        // Get various analytics
        BigDecimal totalAmount = expenseService.getTotalAmountByUserAndDateRange(userId, startDate, endDate);
        Map<String, BigDecimal> categoryTotals = expenseService.getCategoryWiseTotalsByUserAndDateRange(userId, startDate, endDate);
        List<ExpenseService.CategoryAmount> topCategories = expenseService.getTopSpendingCategories(5);
        List<Expense> recentExpenses = expenseService.getRecentExpenses(userId, 5);
        
        analytics.put("totalAmount", totalAmount);
        analytics.put("categoryTotals", categoryTotals);
        analytics.put("topCategories", topCategories);
        analytics.put("recentExpenses", recentExpenses);
        analytics.put("dateRange", Map.of("start", startDate, "end", endDate));
        
        return ResponseEntity.ok(analytics);
    }
}
