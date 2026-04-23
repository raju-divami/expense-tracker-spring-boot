package com.ExpenseTracker.controller;

import com.ExpenseTracker.dto.TagRequestDTO;
import com.ExpenseTracker.dto.TagResponseDTO;
import com.ExpenseTracker.service.TagService;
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

/**
 * REST Controller for Tag management operations.
 * Provides RESTful endpoints for managing tags that can be associated with expenses.
 * Tags provide flexible categorization and labeling of expenses beyond standard categories.
 * 
 * Base URL: /api/tags
 * 
 * Responsibilities:
 * - Creating new tags
 * - Retrieving tag information (single or all)
 * - Updating tag details
 * - Deleting tags
 * 
 * All endpoints return appropriate HTTP status codes and error responses.
 * Request validation is performed using Jakarta Bean Validation.
 * 
 * @see TagService for business logic implementation
 */
@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
@Tag(name = "Tag Management", description = "APIs for managing expense tags")
public class TagController {

    private final TagService tagService;

    /**
     * Creates a new tag.
     * Validates input data and ensures tag name uniqueness.
     * 
     * HTTP Method: POST
     * Endpoint: /api/tags
     * 
     * @param requestDTO the tag creation data containing name (validated)
     * @return ResponseEntity with created tag data and HTTP 201 (CREATED) status
     * @throws DuplicateResourceException if tag name already exists (returns HTTP 409)
     * @throws MethodArgumentNotValidException if validation fails (returns HTTP 400)
     */
    @PostMapping
    @Operation(summary = "Create tag", description = "Create a new expense tag")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tag created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "Tag name already exists")
    })
    public ResponseEntity<TagResponseDTO> createTag(@Valid @RequestBody TagRequestDTO requestDTO) {
        // Delegate to service layer for tag creation
        TagResponseDTO response = tagService.createTag(requestDTO);
        // Return 201 Created with the new tag data
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Retrieves all tags in the system.
     * 
     * HTTP Method: GET
     * Endpoint: /api/tags
     * 
     * @return ResponseEntity with list of all tags and HTTP 200 (OK) status
     */
    @GetMapping
    @Operation(summary = "Get all tags", description = "Retrieve all expense tags")
    @ApiResponse(responseCode = "200", description = "Tags retrieved successfully")
    public ResponseEntity<List<TagResponseDTO>> getAllTags() {
        // Fetch all tags from service
        List<TagResponseDTO> tags = tagService.getAllTags();
        // Return 200 OK with tag list
        return ResponseEntity.ok(tags);
    }

    /**
     * Retrieves a specific tag by its unique identifier.
     * 
     * HTTP Method: GET
     * Endpoint: /api/tags/{id}
     * 
     * @param id the unique identifier of the tag to retrieve (path variable)
     * @return ResponseEntity with tag data and HTTP 200 (OK) status
     * @throws ResourceNotFoundException if tag not found (returns HTTP 404)
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get tag by ID", description = "Retrieve a specific tag by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tag found"),
            @ApiResponse(responseCode = "404", description = "Tag not found")
    })
    public ResponseEntity<TagResponseDTO> getTagById(
            @Parameter(description = "ID of the tag to retrieve") @PathVariable Long id) {
        // Fetch tag by ID from service
        TagResponseDTO response = tagService.getTagById(id);
        // Return 200 OK with tag data
        return ResponseEntity.ok(response);
    }

    /**
     * Updates an existing tag.
     * Validates input and ensures tag name uniqueness if name is changed.
     * 
     * HTTP Method: PUT
     * Endpoint: /api/tags/{id}
     * 
     * @param id the unique identifier of the tag to update (path variable)
     * @param requestDTO the updated tag data containing name (validated)
     * @return ResponseEntity with updated tag data and HTTP 200 (OK) status
     * @throws ResourceNotFoundException if tag not found (returns HTTP 404)
     * @throws DuplicateResourceException if new name already exists (returns HTTP 409)
     * @throws MethodArgumentNotValidException if validation fails (returns HTTP 400)
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update tag", description = "Update an existing tag")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tag updated successfully"),
            @ApiResponse(responseCode = "404", description = "Tag not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "Tag name already exists")
    })
    public ResponseEntity<TagResponseDTO> updateTag(
            @Parameter(description = "ID of the tag to update") @PathVariable Long id,
            @Valid @RequestBody TagRequestDTO requestDTO) {
        // Update tag through service layer
        TagResponseDTO response = tagService.updateTag(id, requestDTO);
        // Return 200 OK with updated tag data
        return ResponseEntity.ok(response);
    }

    /**
     * Deletes a tag from the system.
     * 
     * HTTP Method: DELETE
     * Endpoint: /api/tags/{id}
     * 
     * @param id the unique identifier of the tag to delete (path variable)
     * @return ResponseEntity with no content and HTTP 204 (NO_CONTENT) status
     * @throws ResourceNotFoundException if tag not found (returns HTTP 404)
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete tag", description = "Delete a tag")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Tag deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Tag not found")
    })
    public ResponseEntity<Void> deleteTag(
            @Parameter(description = "ID of the tag to delete") @PathVariable Long id) {
        // Delete tag through service layer
        tagService.deleteTag(id);
        // Return 204 No Content (successful deletion)
        return ResponseEntity.noContent().build();
    }
}
