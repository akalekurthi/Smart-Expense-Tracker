package com.expensetracker.repository;

import com.expensetracker.model.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    
    /**
     * Find expenses by user ID
     */
    List<Expense> findByUserId(Long userId);
    
    /**
     * Find expenses by user ID with pagination
     */
    Page<Expense> findByUserId(Long userId, Pageable pageable);
    
    /**
     * Find expenses by user ID and date range
     */
    List<Expense> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Find expenses by user ID and category
     */
    List<Expense> findByUserIdAndCategory(Long userId, Expense.Category category);
    
    /**
     * Find expenses by user ID and type (expense/income)
     */
    List<Expense> findByUserIdAndType(Long userId, Expense.ExpenseType type);
    
    /**
     * Find expenses by user ID and payment mode
     */
    List<Expense> findByUserIdAndPaymentMode(Long userId, Expense.PaymentMode paymentMode);
    
    /**
     * Find expenses by user ID and amount greater than
     */
    List<Expense> findByUserIdAndAmountGreaterThan(Long userId, BigDecimal amount);
    
    /**
     * Find expenses by user ID and amount less than
     */
    List<Expense> findByUserIdAndAmountLessThan(Long userId, BigDecimal amount);
    
    /**
     * Find expenses by title containing (case-insensitive)
     */
    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId AND LOWER(e.title) LIKE LOWER(CONCAT('%', :title, '%'))")
    List<Expense> findByUserIdAndTitleContainingIgnoreCase(@Param("userId") Long userId, @Param("title") String title);
    
    /**
     * Get total amount by user ID and date range
     */
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user.id = :userId AND e.date BETWEEN :startDate AND :endDate")
    BigDecimal getTotalAmountByUserIdAndDateRange(@Param("userId") Long userId, 
                                                 @Param("startDate") LocalDate startDate, 
                                                 @Param("endDate") LocalDate endDate);
    
    /**
     * Get total amount by user ID, category and date range
     */
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user.id = :userId AND e.category = :category AND e.date BETWEEN :startDate AND :endDate")
    BigDecimal getTotalAmountByUserIdAndCategoryAndDateRange(@Param("userId") Long userId, 
                                                            @Param("category") Expense.Category category,
                                                            @Param("startDate") LocalDate startDate, 
                                                            @Param("endDate") LocalDate endDate);
    
    /**
     * Get category-wise totals for a user in date range
     */
    @Query("SELECT e.category, SUM(e.amount) FROM Expense e WHERE e.user.id = :userId AND e.date BETWEEN :startDate AND :endDate GROUP BY e.category")
    List<Object[]> getCategoryWiseTotalsByUserIdAndDateRange(@Param("userId") Long userId, 
                                                            @Param("startDate") LocalDate startDate, 
                                                            @Param("endDate") LocalDate endDate);
    
    /**
     * Get payment mode-wise totals for a user in date range
     */
    @Query("SELECT e.paymentMode, SUM(e.amount) FROM Expense e WHERE e.user.id = :userId AND e.date BETWEEN :startDate AND :endDate GROUP BY e.paymentMode")
    List<Object[]> getPaymentModeWiseTotalsByUserIdAndDateRange(@Param("userId") Long userId, 
                                                               @Param("startDate") LocalDate startDate, 
                                                               @Param("endDate") LocalDate endDate);
    
    /**
     * Get monthly totals for a user in year
     */
    @Query("SELECT MONTH(e.date), SUM(e.amount) FROM Expense e WHERE e.user.id = :userId AND YEAR(e.date) = :year GROUP BY MONTH(e.date) ORDER BY MONTH(e.date)")
    List<Object[]> getMonthlyTotalsByUserIdAndYear(@Param("userId") Long userId, @Param("year") int year);
    
    /**
     * Get daily totals for a user in month
     */
    @Query("SELECT e.date, SUM(e.amount) FROM Expense e WHERE e.user.id = :userId AND YEAR(e.date) = :year AND MONTH(e.date) = :month GROUP BY e.date ORDER BY e.date")
    List<Object[]> getDailyTotalsByUserIdAndMonth(@Param("userId") Long userId, 
                                                 @Param("year") int year, 
                                                 @Param("month") int month);
    
    /**
     * Get top expenses by amount for a user
     */
    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId ORDER BY e.amount DESC")
    List<Expense> findTopExpensesByUserIdOrderByAmountDesc(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * Get recent expenses for a user
     */
    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId ORDER BY e.date DESC, e.createdAt DESC")
    List<Expense> findRecentExpensesByUserIdOrderByDateDesc(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * Get expenses by family group
     */
    List<Expense> findByFamilyGroupId(Long familyGroupId);
    
    /**
     * Get expenses by family group and date range
     */
    List<Expense> findByFamilyGroupIdAndDateBetween(Long familyGroupId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Get total amount by family group and date range
     */
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.familyGroup.id = :familyGroupId AND e.date BETWEEN :startDate AND :endDate")
    BigDecimal getTotalAmountByFamilyGroupAndDateRange(@Param("familyGroupId") Long familyGroupId, 
                                                      @Param("startDate") LocalDate startDate, 
                                                      @Param("endDate") LocalDate endDate);
    
    /**
     * Get category-wise totals for a family group in date range
     */
    @Query("SELECT e.category, SUM(e.amount) FROM Expense e WHERE e.familyGroup.id = :familyGroupId AND e.date BETWEEN :startDate AND :endDate GROUP BY e.category")
    List<Object[]> getCategoryWiseTotalsByFamilyGroupAndDateRange(@Param("familyGroupId") Long familyGroupId, 
                                                                 @Param("startDate") LocalDate startDate, 
                                                                 @Param("endDate") LocalDate endDate);
    
    /**
     * Count expenses by user ID and date range
     */
    @Query("SELECT COUNT(e) FROM Expense e WHERE e.user.id = :userId AND e.date BETWEEN :startDate AND :endDate")
    long countByUserIdAndDateRange(@Param("userId") Long userId, 
                                  @Param("startDate") LocalDate startDate, 
                                  @Param("endDate") LocalDate endDate);
    
    /**
     * Count expenses by user ID and category
     */
    long countByUserIdAndCategory(Long userId, Expense.Category category);
    
    /**
     * Get average daily expense for a user in date range
     */
    @Query("SELECT AVG(daily.total) FROM (SELECT e.date, SUM(e.amount) as total FROM Expense e WHERE e.user.id = :userId AND e.date BETWEEN :startDate AND :endDate GROUP BY e.date) daily")
    BigDecimal getAverageDailyExpenseByUserIdAndDateRange(@Param("userId") Long userId, 
                                                         @Param("startDate") LocalDate startDate, 
                                                         @Param("endDate") LocalDate endDate);
}
