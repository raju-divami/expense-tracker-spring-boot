package com.ExpenseTracker.service;

import com.ExpenseTracker.dto.TagRequestDTO;
import com.ExpenseTracker.dto.TagResponseDTO;

import java.util.List;

/**
 * Service interface for Tag operations.
 * Provides business logic for managing tags that can be associated with expenses.
 * Tags provide flexible categorization and labeling of expenses beyond categories.
 */
public interface TagService {

    /**
     * Creates a new tag.
     * Validates that the tag name is unique before creation.
     * 
     * @param requestDTO the tag creation data containing name
     * @return the created tag response with generated ID
     * @throws DuplicateResourceException if a tag with the given name already exists
     */
    TagResponseDTO createTag(TagRequestDTO requestDTO);

    /**
     * Retrieves all tags from the system.
     * 
     * @return a list of all tags as response DTOs, empty list if no tags exist
     */
    List<TagResponseDTO> getAllTags();

    /**
     * Retrieves a specific tag by its unique identifier.
     * 
     * @param id the unique identifier of the tag to retrieve
     * @return the tag response DTO
     * @throws ResourceNotFoundException if no tag exists with the given ID
     */
    TagResponseDTO getTagById(Long id);

    /**
     * Updates an existing tag.
     * Validates that the new name (if changed) is unique before updating.
     * 
     * @param id the unique identifier of the tag to update
     * @param requestDTO the updated tag data containing name
     * @return the updated tag response DTO
     * @throws ResourceNotFoundException if no tag exists with the given ID
     * @throws DuplicateResourceException if the new name already exists for another tag
     */
    TagResponseDTO updateTag(Long id, TagRequestDTO requestDTO);

    /**
     * Deletes a tag from the system.
     * 
     * @param id the unique identifier of the tag to delete
     * @throws ResourceNotFoundException if no tag exists with the given ID
     */
    void deleteTag(Long id);
}
