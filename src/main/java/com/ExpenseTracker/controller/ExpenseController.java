package com.ExpenseTracker.controller;

import com.ExpenseTracker.dto.ExpenseRequestDTO;
import com.ExpenseTracker.dto.ExpenseResponseDTO;
import com.ExpenseTracker.dto.TagResponseDTO;
import com.ExpenseTracker.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * REST Controller for Expense management operations.
 * Provides comprehensive RESTful endpoints for managing expenses in the system.
 * Handles expense CRUD operations, filtering, and tag associations.
 * 
 * Base URL: /api/expenses
 * 
 * Responsibilities:
 * - Creating expenses with user, category, and tag associations
 * - Retrieving expense information (single, all, or filtered)
 * - Updating expense details and relationships
 * - Deleting expenses
 * - Managing tag associations (add/remove tags)
 * - Filtering expenses by user or category
 * 
 * All endpoints return appropriate HTTP status codes and error responses.
 * Request validation is performed using Jakarta Bean Validation.
 * 
 * @see ExpenseService for business logic implementation
 */
@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
@Tag(name = "Expense Management", description = "APIs for managing expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    /**
     * Creates a new expense.
     * Associates the expense with a user, category, and optionally tags.
     * Validates that user, category, and all tags exist before creation.
     * 
     * HTTP Method: POST
     * Endpoint: /api/expenses
     * 
     * @param requestDTO the expense creation data containing title, amount, date, notes, userId, categoryId, and tagIds (validated)
     * @return ResponseEntity with created expense data and HTTP 201 (CREATED) status
     * @throws ResourceNotFoundException if user, category, or any tags not found (returns HTTP 404)
     * @throws MethodArgumentNotValidException if validation fails (returns HTTP 400)
     */
    @PostMapping
    @Operation(summary = "Create expense", description = "Create a new expense")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Expense created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "User or Category not found")
    })
    public ResponseEntity<ExpenseResponseDTO> createExpense(
            @Valid @RequestBody ExpenseRequestDTO requestDTO) {
        // Delegate to service layer for expense creation
        ExpenseResponseDTO response = expenseService.createExpense(requestDTO);
        // Return 201 Created with the new expense data
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Retrieves all expenses in the system.
     * 
     * HTTP Method: GET
     * Endpoint: /api/expenses
     * 
     * @return ResponseEntity with list of all expenses with their associated entities and HTTP 200 (OK) status
     */
    @GetMapping
    @Operation(summary = "Get all expenses", description = "Retrieve all expenses")
    @ApiResponse(responseCode = "200", description = "Expenses retrieved successfully")
    public ResponseEntity<List<ExpenseResponseDTO>> getAllExpenses() {
        // Fetch all expenses from service
        List<ExpenseResponseDTO> expenses = expenseService.getAllExpenses();
        // Return 200 OK with expense list
        return ResponseEntity.ok(expenses);
    }

    /**
     * Retrieves a specific expense by its unique identifier.
     * 
     * HTTP Method: GET
     * Endpoint: /api/expenses/{id}
     * 
     * @param id the unique identifier of the expense to retrieve (path variable)
     * @return ResponseEntity with expense data including all associated entities and HTTP 200 (OK) status
     * @throws ResourceNotFoundException if expense not found (returns HTTP 404)
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get expense by ID", description = "Retrieve a specific expense by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Expense found"),
            @ApiResponse(responseCode = "404", description = "Expense not found")
    })
    public ResponseEntity<ExpenseResponseDTO> getExpenseById(
            @Parameter(description = "ID of the expense to retrieve") @PathVariable Long id) {
        // Fetch expense by ID from service
        ExpenseResponseDTO response = expenseService.getExpenseById(id);
        // Return 200 OK with expense data
        return ResponseEntity.ok(response);
    }

    /**
     * Updates an existing expense.
     * Can update all expense fields including associated user, category, and tags.
     * 
     * HTTP Method: PUT
     * Endpoint: /api/expenses/{id}
     * 
     * @param id the unique identifier of the expense to update (path variable)
     * @param requestDTO the updated expense data containing all fields (validated)
     * @return ResponseEntity with updated expense data and HTTP 200 (OK) status
     * @throws ResourceNotFoundException if expense, user, category, or any tags not found (returns HTTP 404)
     * @throws MethodArgumentNotValidException if validation fails (returns HTTP 400)
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update expense", description = "Update an existing expense")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Expense updated successfully"),
            @ApiResponse(responseCode = "404", description = "Expense not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<ExpenseResponseDTO> updateExpense(
            @Parameter(description = "ID of the expense to update") @PathVariable Long id,
            @Valid @RequestBody ExpenseRequestDTO requestDTO) {
        // Update expense through service layer
        ExpenseResponseDTO response = expenseService.updateExpense(id, requestDTO);
        // Return 200 OK with updated expense data
        return ResponseEntity.ok(response);
    }

    /**
     * Deletes an expense from the system.
     * 
     * HTTP Method: DELETE
     * Endpoint: /api/expenses/{id}
     * 
     * @param id the unique identifier of the expense to delete (path variable)
     * @return ResponseEntity with no content and HTTP 204 (NO_CONTENT) status
     * @throws ResourceNotFoundException if expense not found (returns HTTP 404)
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete expense", description = "Delete an expense")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Expense deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Expense not found")
    })
    public ResponseEntity<Void> deleteExpense(
            @Parameter(description = "ID of the expense to delete") @PathVariable Long id) {
        // Delete expense through service layer
        expenseService.deleteExpense(id);
        // Return 204 No Content (successful deletion)
        return ResponseEntity.noContent().build();
    }

    /**
     * Retrieves all expenses for a specific user.
     * Useful for viewing a user's expense history and tracking.
     * 
     * HTTP Method: GET
     * Endpoint: /api/expenses/user/{userId}
     * 
     * @param userId the unique identifier of the user (path variable)
     * @return ResponseEntity with list of user's expenses and HTTP 200 (OK) status
     * @throws ResourceNotFoundException if user not found (returns HTTP 404)
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get expenses by user", description = "Retrieve all expenses for a specific user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Expenses retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<List<ExpenseResponseDTO>> getExpensesByUserId(
            @Parameter(description = "User ID") @PathVariable Long userId) {
        // Fetch expenses filtered by user ID from service
        List<ExpenseResponseDTO> expenses = expenseService.getExpensesByUserId(userId);
        // Return 200 OK with filtered expense list
        return ResponseEntity.ok(expenses);
    }

    /**
     * Retrieves all expenses in a specific category.
     * Useful for analyzing spending patterns by category type.
     * 
     * HTTP Method: GET
     * Endpoint: /api/expenses/category/{categoryId}
     * 
     * @param categoryId the unique identifier of the category (path variable)
     * @return ResponseEntity with list of expenses in the category and HTTP 200 (OK) status
     * @throws ResourceNotFoundException if category not found (returns HTTP 404)
     */
    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get expenses by category", description = "Retrieve all expenses in a specific category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Expenses retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Category not found")
    })
    public ResponseEntity<List<ExpenseResponseDTO>> getExpensesByCategoryId(
            @Parameter(description = "Category ID") @PathVariable Long categoryId) {
        // Fetch expenses filtered by category ID from service
        List<ExpenseResponseDTO> expenses = expenseService.getExpensesByCategoryId(categoryId);
        // Return 200 OK with filtered expense list
        return ResponseEntity.ok(expenses);
    }

    /**
     * Associates a tag with an expense.
     * Adds the tag to the expense's collection of tags for additional categorization.
     * 
     * HTTP Method: POST
     * Endpoint: /api/expenses/{expenseId}/tags/{tagId}
     * 
     * @param expenseId the unique identifier of the expense (path variable)
     * @param tagId the unique identifier of the tag to add (path variable)
     * @return ResponseEntity with updated expense data including the new tag and HTTP 200 (OK) status
     * @throws ResourceNotFoundException if expense or tag not found (returns HTTP 404)
     */
    @PostMapping("/{expenseId}/tags/{tagId}")
    @Operation(summary = "Add tag to expense", description = "Associate a tag with an expense")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tag added successfully"),
            @ApiResponse(responseCode = "404", description = "Expense or Tag not found")
    })
    public ResponseEntity<ExpenseResponseDTO> addTagToExpense(
            @Parameter(description = "Expense ID") @PathVariable Long expenseId,
            @Parameter(description = "Tag ID") @PathVariable Long tagId) {
        // Add tag to expense through service layer
        ExpenseResponseDTO response = expenseService.addTagToExpense(expenseId, tagId);
        // Return 200 OK with updated expense data
        return ResponseEntity.ok(response);
    }

    /**
     * Removes a tag association from an expense.
     * Removes the tag from the expense's collection while keeping the tag in the system.
     * 
     * HTTP Method: DELETE
     * Endpoint: /api/expenses/{expenseId}/tags/{tagId}
     * 
     * @param expenseId the unique identifier of the expense (path variable)
     * @param tagId the unique identifier of the tag to remove (path variable)
     * @return ResponseEntity with updated expense data without the removed tag and HTTP 200 (OK) status
     * @throws ResourceNotFoundException if expense or tag not found (returns HTTP 404)
     */
    @DeleteMapping("/{expenseId}/tags/{tagId}")
    @Operation(summary = "Remove tag from expense", description = "Remove a tag association from an expense")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tag removed successfully"),
            @ApiResponse(responseCode = "404", description = "Expense or Tag not found")
    })
    public ResponseEntity<ExpenseResponseDTO> removeTagFromExpense(
            @Parameter(description = "Expense ID") @PathVariable Long expenseId,
            @Parameter(description = "Tag ID") @PathVariable Long tagId) {
        // Remove tag from expense through service layer
        ExpenseResponseDTO response = expenseService.removeTagFromExpense(expenseId, tagId);
        // Return 200 OK with updated expense data
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all tags associated with a specific expense.
     * 
     * HTTP Method: GET
     * Endpoint: /api/expenses/{expenseId}/tags
     * 
     * @param expenseId the unique identifier of the expense (path variable)
     * @return ResponseEntity with set of tags associated with the expense and HTTP 200 (OK) status
     * @throws ResourceNotFoundException if expense not found (returns HTTP 404)
     */
    @GetMapping("/{expenseId}/tags")
    @Operation(summary = "Get expense tags", description = "Retrieve all tags associated with an expense")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tags retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Expense not found")
    })
    public ResponseEntity<Set<TagResponseDTO>> getExpenseTags(
            @Parameter(description = "Expense ID") @PathVariable Long expenseId) {
        // Fetch tags associated with the expense from service
        Set<TagResponseDTO> tags = expenseService.getExpenseTags(expenseId);
        // Return 200 OK with tag collection
        return ResponseEntity.ok(tags);
    }
}
