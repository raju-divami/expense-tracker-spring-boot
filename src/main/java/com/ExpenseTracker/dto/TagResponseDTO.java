package com.ExpenseTracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for Tag
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TagResponseDTO {

    private Long id;
    private String name;
}
