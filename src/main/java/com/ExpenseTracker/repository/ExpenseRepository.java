package com.ExpenseTracker.repository;

import com.ExpenseTracker.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Expense entity
 */
@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    /**
     * Find all expenses by user ID
     * @param userId the user ID
     * @return list of expenses for the user
     */
    List<Expense> findByUserId(Long userId);

    /**
     * Find all expenses by category ID
     * @param categoryId the category ID
     * @return list of expenses in the category
     */
    List<Expense> findByCategoryId(Long categoryId);

    /**
     * Find expenses by user ID and category ID
     * @param userId the user ID
     * @param categoryId the category ID
     * @return list of expenses matching both criteria
     */
    List<Expense> findByUserIdAndCategoryId(Long userId, Long categoryId);
}
