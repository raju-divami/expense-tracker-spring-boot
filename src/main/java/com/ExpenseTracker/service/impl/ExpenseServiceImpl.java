package com.ExpenseTracker.service.impl;

import com.ExpenseTracker.dto.ExpenseRequestDTO;
import com.ExpenseTracker.dto.ExpenseResponseDTO;
import com.ExpenseTracker.dto.TagResponseDTO;
import com.ExpenseTracker.entity.Expense;
import com.ExpenseTracker.entity.ExpenseCategory;
import com.ExpenseTracker.entity.Tag;
import com.ExpenseTracker.entity.User;
import com.ExpenseTracker.exception.ResourceNotFoundException;
import com.ExpenseTracker.repository.ExpenseCategoryRepository;
import com.ExpenseTracker.repository.ExpenseRepository;
import com.ExpenseTracker.repository.TagRepository;
import com.ExpenseTracker.repository.UserRepository;
import com.ExpenseTracker.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Implementation of the ExpenseService interface.
 * Handles complex business logic for expense management including:
 * - Full CRUD operations for expenses
 * - Managing relationships with users, categories, and tags
 * - Filtering and querying expenses by various criteria
 * - Tag association and removal operations
 * Uses Spring Data JPA for database operations and implements transaction management.
 * 
 * @see ExpenseService
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final ExpenseCategoryRepository categoryRepository;
    private final TagRepository tagRepository;

    /**
     * Creates a new expense in the system.
     * Validates the existence of user, category, and all tags before creating the expense.
     * Establishes relationships with the specified user, category, and tags.
     * 
     * @param requestDTO the expense creation data containing title, amount, date, user, category, and tags
     * @return the created expense response with all associated entities
     * @throws ResourceNotFoundException if the user, category, or any tags don't exist
     */
    @Override
    public ExpenseResponseDTO createExpense(ExpenseRequestDTO requestDTO) {
        log.info("Creating expense: {}", requestDTO.getTitle());

        // Validate and fetch the user entity
        User user = userRepository.findById(requestDTO.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", requestDTO.getUserId()));

        // Validate and fetch the category entity
        ExpenseCategory category = categoryRepository.findById(requestDTO.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("ExpenseCategory", "id", requestDTO.getCategoryId()));

        // Validate and fetch all specified tags if provided
        Set<Tag> tags = new HashSet<>();
        if (requestDTO.getTagIds() != null && !requestDTO.getTagIds().isEmpty()) {
            tags = tagRepository.findByIdIn(requestDTO.getTagIds());
            // Ensure all requested tags exist
            if (tags.size() != requestDTO.getTagIds().size()) {
                throw new ResourceNotFoundException("One or more tags not found");
            }
        }

        // Create and persist the expense with all relationships
        Expense expense = mapToEntity(requestDTO, user, category, tags);
        Expense savedExpense = expenseRepository.save(expense);

        log.info("Successfully created expense with ID: {}", savedExpense.getId());
        return mapToResponseDTO(savedExpense);
    }

    /**
     * Retrieves all expenses from the database.
     * Uses read-only transaction for optimized performance.
     * 
     * @return a list of all expenses as response DTOs with associated entities, empty list if no expenses exist
     */
    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponseDTO> getAllExpenses() {
        log.info("Fetching all expenses");
        
        // Fetch all expenses and transform to DTOs using Java streams
        return expenseRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a specific expense by its unique identifier.
     * Uses read-only transaction for optimized performance.
     * 
     * @param id the unique identifier of the expense to retrieve
     * @return the expense response DTO with all associated entities
     * @throws ResourceNotFoundException if no expense exists with the given ID
     */
    @Override
    @Transactional(readOnly = true)
    public ExpenseResponseDTO getExpenseById(Long id) {
        log.info("Fetching expense with ID: {}", id);
        
        // Find expense by ID or throw exception if not found
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", id));
        return mapToResponseDTO(expense);
    }

    /**
     * Updates an existing expense.
     * Can update all expense fields including associated user, category, and tags.
     * Validates the existence of user, category, and all tags before updating.
     * 
     * @param id the unique identifier of the expense to update
     * @param requestDTO the updated expense data containing all fields
     * @return the updated expense response DTO with all associated entities
     * @throws ResourceNotFoundException if the expense, user, category, or any tags don't exist
     */
    @Override
    public ExpenseResponseDTO updateExpense(Long id, ExpenseRequestDTO requestDTO) {
        log.info("Updating expense with ID: {}", id);

        // Verify expense exists before attempting update
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", id));

        // Validate and fetch the new user entity
        User user = userRepository.findById(requestDTO.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", requestDTO.getUserId()));

        // Validate and fetch the new category entity
        ExpenseCategory category = categoryRepository.findById(requestDTO.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("ExpenseCategory", "id", requestDTO.getCategoryId()));

        // Validate and fetch all specified tags if provided
        Set<Tag> tags = new HashSet<>();
        if (requestDTO.getTagIds() != null && !requestDTO.getTagIds().isEmpty()) {
            tags = tagRepository.findByIdIn(requestDTO.getTagIds());
            // Ensure all requested tags exist
            if (tags.size() != requestDTO.getTagIds().size()) {
                throw new ResourceNotFoundException("One or more tags not found");
            }
        }

        // Update all expense fields with new values
        expense.setTitle(requestDTO.getTitle());
        expense.setAmount(requestDTO.getAmount());
        expense.setExpenseDate(requestDTO.getExpenseDate());
        expense.setNotes(requestDTO.getNotes());
        expense.setUser(user);
        expense.setCategory(category);
        expense.setTags(tags);

        // Persist changes to database
        Expense updatedExpense = expenseRepository.save(expense);
        log.info("Successfully updated expense with ID: {}", id);
        return mapToResponseDTO(updatedExpense);
    }

    /**
     * Deletes an expense from the system.
     * Verifies expense existence before attempting deletion.
     * 
     * @param id the unique identifier of the expense to delete
     * @throws ResourceNotFoundException if no expense exists with the given ID
     */
    @Override
    public void deleteExpense(Long id) {
        log.info("Deleting expense with ID: {}", id);

        // Verify expense exists before deletion
        if (!expenseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Expense", "id", id);
        }

        // Remove expense from database
        expenseRepository.deleteById(id);
        log.info("Successfully deleted expense with ID: {}", id);
    }

    /**
     * Retrieves all expenses for a specific user.
     * Uses read-only transaction for optimized performance.
     * Useful for viewing a user's expense history.
     * 
     * @param userId the unique identifier of the user
     * @return a list of the user's expenses as response DTOs, empty list if user has no expenses
     * @throws ResourceNotFoundException if no user exists with the given userId
     */
    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponseDTO> getExpensesByUserId(Long userId) {
        log.info("Fetching expenses for user ID: {}", userId);

        // Verify user exists before querying their expenses
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", "id", userId);
        }

        // Fetch user's expenses and transform to DTOs
        return expenseRepository.findByUserId(userId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all expenses belonging to a specific category.
     * Uses read-only transaction for optimized performance.
     * Useful for analyzing expenses by category type.
     * 
     * @param categoryId the unique identifier of the category
     * @return a list of expenses in the category as response DTOs, empty list if category has no expenses
     * @throws ResourceNotFoundException if no category exists with the given categoryId
     */
    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponseDTO> getExpensesByCategoryId(Long categoryId) {
        log.info("Fetching expenses for category ID: {}", categoryId);

        // Verify category exists before querying its expenses
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("ExpenseCategory", "id", categoryId);
        }

        // Fetch category's expenses and transform to DTOs
        return expenseRepository.findByCategoryId(categoryId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Associates a tag with an expense.
     * Adds the tag to the expense's collection of tags.
     * 
     * @param expenseId the unique identifier of the expense
     * @param tagId the unique identifier of the tag to add
     * @return the updated expense response DTO with the new tag included
     * @throws ResourceNotFoundException if the expense or tag doesn't exist
     */
    @Override
    public ExpenseResponseDTO addTagToExpense(Long expenseId, Long tagId) {
        log.info("Adding tag {} to expense {}", tagId, expenseId);

        // Validate expense exists
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", expenseId));

        // Validate tag exists
        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", "id", tagId));

        // Add tag to expense's tag collection (Set handles duplicates automatically)
        expense.getTags().add(tag);
        Expense updatedExpense = expenseRepository.save(expense);

        log.info("Successfully added tag to expense");
        return mapToResponseDTO(updatedExpense);
    }

    /**
     * Removes a tag association from an expense.
     * Removes the tag from the expense's collection of tags.
     * 
     * @param expenseId the unique identifier of the expense
     * @param tagId the unique identifier of the tag to remove
     * @return the updated expense response DTO without the removed tag
     * @throws ResourceNotFoundException if the expense or tag doesn't exist
     */
    @Override
    public ExpenseResponseDTO removeTagFromExpense(Long expenseId, Long tagId) {
        log.info("Removing tag {} from expense {}", tagId, expenseId);

        // Validate expense exists
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", expenseId));

        // Validate tag exists
        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", "id", tagId));

        // Remove tag from expense's tag collection
        expense.getTags().remove(tag);
        Expense updatedExpense = expenseRepository.save(expense);

        log.info("Successfully removed tag from expense");
        return mapToResponseDTO(updatedExpense);
    }

    /**
     * Retrieves all tags associated with a specific expense.
     * Uses read-only transaction for optimized performance.
     * 
     * @param expenseId the unique identifier of the expense
     * @return a set of tags associated with the expense, empty set if expense has no tags
     * @throws ResourceNotFoundException if no expense exists with the given expenseId
     */
    @Override
    @Transactional(readOnly = true)
    public Set<TagResponseDTO> getExpenseTags(Long expenseId) {
        log.info("Fetching tags for expense ID: {}", expenseId);

        // Validate expense exists
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", expenseId));

        // Extract tags from expense and convert to DTOs
        return expense.getTags().stream()
                .map(tag -> new TagResponseDTO(tag.getId(), tag.getName()))
                .collect(Collectors.toSet());
    }

    /**
     * Maps an ExpenseRequestDTO to an Expense entity.
     * Helper method for converting request data transfer objects to domain entities.
     * Associates the expense with the provided user, category, and tags.
     * 
     * @param dto the expense request DTO containing expense data
     * @param user the User entity to associate with this expense
     * @param category the ExpenseCategory entity to associate with this expense
     * @param tags the Set of Tag entities to associate with this expense
     * @return a new Expense entity populated with data from the DTO and associated entities
     */
    private Expense mapToEntity(ExpenseRequestDTO dto, User user, ExpenseCategory category, Set<Tag> tags) {
        Expense expense = new Expense();
        expense.setTitle(dto.getTitle());
        expense.setAmount(dto.getAmount());
        expense.setExpenseDate(dto.getExpenseDate());
        expense.setNotes(dto.getNotes());
        expense.setUser(user);
        expense.setCategory(category);
        expense.setTags(tags);
        return expense;
    }

    /**
     * Maps an Expense entity to an ExpenseResponseDTO.
     * Helper method for converting domain entities to response data transfer objects.
     * Includes all associated entity information (user, category, tags) in the response.
     * 
     * @param expense the Expense entity to convert
     * @return an ExpenseResponseDTO containing expense information with all related entities suitable for API responses
     */
    private ExpenseResponseDTO mapToResponseDTO(Expense expense) {
        // Convert tags to DTOs
        Set<TagResponseDTO> tagDTOs = expense.getTags().stream()
                .map(tag -> new TagResponseDTO(tag.getId(), tag.getName()))
                .collect(Collectors.toSet());

        // Build complete expense response with all related data
        return new ExpenseResponseDTO(
                expense.getId(),
                expense.getTitle(),
                expense.getAmount(),
                expense.getExpenseDate(),
                expense.getNotes(),
                expense.getCreatedAt(),
                expense.getUser().getId(),
                expense.getUser().getName(),
                expense.getCategory().getId(),
                expense.getCategory().getName(),
                tagDTOs
        );
    }
}
