package com.ExpenseTracker.repository;

import com.ExpenseTracker.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

/**
 * Repository interface for Tag entity
 */
@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {

    /**
     * Find tag by name
     * @param name the tag name
     * @return Optional containing tag if found
     */
    Optional<Tag> findByName(String name);

    /**
     * Check if tag exists by name
     * @param name the tag name
     * @return true if exists, false otherwise
     */
    boolean existsByName(String name);

    /**
     * Find tags by IDs
     * @param ids set of tag IDs
     * @return set of tags
     */
    Set<Tag> findByIdIn(Set<Long> ids);
}
