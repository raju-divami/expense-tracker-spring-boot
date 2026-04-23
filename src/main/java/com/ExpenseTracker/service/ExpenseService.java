package com.ExpenseTracker.service;

import com.ExpenseTracker.dto.ExpenseRequestDTO;
import com.ExpenseTracker.dto.ExpenseResponseDTO;
import com.ExpenseTracker.dto.TagResponseDTO;

import java.util.List;
import java.util.Set;

/**
 * Service interface for Expense operations.
 * Provides comprehensive business logic for managing expenses including:
 * - CRUD operations for expenses
 * - Filtering expenses by user and category
 * - Managing tags associated with expenses
 * - Retrieving expense details with related entities (user, category, tags)
 */
public interface ExpenseService {

    /**
     * Creates a new expense.
     * Associates the expense with a user, category, and optionally tags.
     * 
     * @param requestDTO the expense creation data containing title, amount, date, user, category, and tags
     * @return the created expense response with all associated entities
     * @throws ResourceNotFoundException if the user, category, or any tags don't exist
     */
    ExpenseResponseDTO createExpense(ExpenseRequestDTO requestDTO);

    /**
     * Retrieves all expenses from the system.
     * 
     * @return a list of all expenses as response DTOs with associated entities, empty list if no expenses exist
     */
    List<ExpenseResponseDTO> getAllExpenses();

    /**
     * Retrieves a specific expense by its unique identifier.
     * 
     * @param id the unique identifier of the expense to retrieve
     * @return the expense response DTO with all associated entities
     * @throws ResourceNotFoundException if no expense exists with the given ID
     */
    ExpenseResponseDTO getExpenseById(Long id);

    /**
     * Updates an existing expense.
     * Can update all expense fields including associated user, category, and tags.
     * 
     * @param id the unique identifier of the expense to update
     * @param requestDTO the updated expense data containing all fields
     * @return the updated expense response DTO with all associated entities
     * @throws ResourceNotFoundException if the expense, user, category, or any tags don't exist
     */
    ExpenseResponseDTO updateExpense(Long id, ExpenseRequestDTO requestDTO);

    /**
     * Deletes an expense from the system.
     * 
     * @param id the unique identifier of the expense to delete
     * @throws ResourceNotFoundException if no expense exists with the given ID
     */
    void deleteExpense(Long id);

    /**
     * Retrieves all expenses for a specific user.
     * Useful for viewing a user's expense history.
     * 
     * @param userId the unique identifier of the user
     * @return a list of the user's expenses as response DTOs, empty list if user has no expenses
     * @throws ResourceNotFoundException if no user exists with the given userId
     */
    List<ExpenseResponseDTO> getExpensesByUserId(Long userId);

    /**
     * Retrieves all expenses belonging to a specific category.
     * Useful for analyzing expenses by category type.
     * 
     * @param categoryId the unique identifier of the category
     * @return a list of expenses in the category as response DTOs, empty list if category has no expenses
     * @throws ResourceNotFoundException if no category exists with the given categoryId
     */
    List<ExpenseResponseDTO> getExpensesByCategoryId(Long categoryId);

    /**
     * Associates a tag with an expense.
     * Adds the tag to the expense's collection of tags if not already present.
     * 
     * @param expenseId the unique identifier of the expense
     * @param tagId the unique identifier of the tag to add
     * @return the updated expense response DTO with the new tag included
     * @throws ResourceNotFoundException if the expense or tag doesn't exist
     */
    ExpenseResponseDTO addTagToExpense(Long expenseId, Long tagId);

    /**
     * Removes a tag association from an expense.
     * Removes the tag from the expense's collection of tags if present.
     * 
     * @param expenseId the unique identifier of the expense
     * @param tagId the unique identifier of the tag to remove
     * @return the updated expense response DTO without the removed tag
     * @throws ResourceNotFoundException if the expense or tag doesn't exist
     */
    ExpenseResponseDTO removeTagFromExpense(Long expenseId, Long tagId);

    /**
     * Retrieves all tags associated with a specific expense.
     * 
     * @param expenseId the unique identifier of the expense
     * @return a set of tags associated with the expense, empty set if expense has no tags
     * @throws ResourceNotFoundException if no expense exists with the given expenseId
     */
    Set<TagResponseDTO> getExpenseTags(Long expenseId);
}
