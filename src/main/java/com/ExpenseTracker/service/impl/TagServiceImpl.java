package com.ExpenseTracker.service.impl;

import com.ExpenseTracker.dto.TagRequestDTO;
import com.ExpenseTracker.dto.TagResponseDTO;
import com.ExpenseTracker.entity.Tag;
import com.ExpenseTracker.exception.DuplicateResourceException;
import com.ExpenseTracker.exception.ResourceNotFoundException;
import com.ExpenseTracker.repository.TagRepository;
import com.ExpenseTracker.service.TagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of the TagService interface.
 * Handles all business logic related to tag management including CRUD operations.
 * Ensures tag names are unique across the system.
 * Uses Spring Data JPA for database operations and implements transaction management.
 * 
 * @see TagService
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;

    /**
     * Creates a new tag.
     * Validates tag name uniqueness before persisting to the database.
     * 
     * @param requestDTO the tag creation data containing name
     * @return the created tag response with generated ID
     * @throws DuplicateResourceException if a tag with the given name already exists
     */
    @Override
    public TagResponseDTO createTag(TagRequestDTO requestDTO) {
        log.info("Creating tag: {}", requestDTO.getName());

        // Validate name uniqueness - ensure no duplicate tag names in the system
        if (tagRepository.existsByName(requestDTO.getName())) {
            throw new DuplicateResourceException("Tag", "name", requestDTO.getName());
        }

        // Convert DTO to entity and persist to database
        Tag tag = mapToEntity(requestDTO);
        Tag savedTag = tagRepository.save(tag);

        log.info("Successfully created tag with ID: {}", savedTag.getId());
        return mapToResponseDTO(savedTag);
    }

    /**
     * Retrieves all tags from the database.
     * Uses read-only transaction for optimized performance.
     * 
     * @return a list of all tags as response DTOs, empty list if no tags exist
     */
    @Override
    @Transactional(readOnly = true)
    public List<TagResponseDTO> getAllTags() {
        log.info("Fetching all tags");
        
        // Fetch all tags and transform to DTOs using Java streams
        return tagRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a specific tag by its unique identifier.
     * Uses read-only transaction for optimized performance.
     * 
     * @param id the unique identifier of the tag to retrieve
     * @return the tag response DTO
     * @throws ResourceNotFoundException if no tag exists with the given ID
     */
    @Override
    @Transactional(readOnly = true)
    public TagResponseDTO getTagById(Long id) {
        log.info("Fetching tag with ID: {}", id);
        
        // Find tag by ID or throw exception if not found
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", "id", id));
        return mapToResponseDTO(tag);
    }

    /**
     * Updates an existing tag.
     * Validates that the new name (if changed) is not already in use by another tag.
     * 
     * @param id the unique identifier of the tag to update
     * @param requestDTO the updated tag data containing name
     * @return the updated tag response DTO
     * @throws ResourceNotFoundException if no tag exists with the given ID
     * @throws DuplicateResourceException if the new name already exists for another tag
     */
    @Override
    public TagResponseDTO updateTag(Long id, TagRequestDTO requestDTO) {
        log.info("Updating tag with ID: {}", id);

        // Verify tag exists before attempting update
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", "id", id));

        // Validate name uniqueness if name is being changed
        // Only check if the new name is different from current name
        if (!tag.getName().equals(requestDTO.getName()) && 
            tagRepository.existsByName(requestDTO.getName())) {
            throw new DuplicateResourceException("Tag", "name", requestDTO.getName());
        }

        // Update tag name with new value
        tag.setName(requestDTO.getName());

        // Persist changes to database
        Tag updatedTag = tagRepository.save(tag);
        log.info("Successfully updated tag with ID: {}", id);
        return mapToResponseDTO(updatedTag);
    }

    /**
     * Deletes a tag from the system.
     * Verifies tag existence before attempting deletion.
     * 
     * @param id the unique identifier of the tag to delete
     * @throws ResourceNotFoundException if no tag exists with the given ID
     */
    @Override
    public void deleteTag(Long id) {
        log.info("Deleting tag with ID: {}", id);

        // Verify tag exists before deletion
        if (!tagRepository.existsById(id)) {
            throw new ResourceNotFoundException("Tag", "id", id);
        }

        // Remove tag from database
        tagRepository.deleteById(id);
        log.info("Successfully deleted tag with ID: {}", id);
    }

    /**
     * Maps a TagRequestDTO to a Tag entity.
     * Helper method for converting request data transfer objects to domain entities.
     * 
     * @param dto the tag request DTO containing tag data
     * @return a new Tag entity populated with data from the DTO
     */
    private Tag mapToEntity(TagRequestDTO dto) {
        Tag tag = new Tag();
        tag.setName(dto.getName());
        return tag;
    }

    /**
     * Maps a Tag entity to a TagResponseDTO.
     * Helper method for converting domain entities to response data transfer objects.
     * 
     * @param tag the Tag entity to convert
     * @return a TagResponseDTO containing tag information suitable for API responses
     */
    private TagResponseDTO mapToResponseDTO(Tag tag) {
        return new TagResponseDTO(
                tag.getId(),
                tag.getName()
        );
    }
}
