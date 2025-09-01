package com.expensetracker.repository;

import com.expensetracker.model.FamilyGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FamilyGroupRepository extends JpaRepository<FamilyGroup, Long> {
    
    /**
     * Find family groups by member user ID
     */
    @Query("SELECT fg FROM FamilyGroup fg JOIN fg.members m WHERE m.id = :userId")
    List<FamilyGroup> findByMemberId(@Param("userId") Long userId);
    
    /**
     * Find family groups by name containing (case-insensitive)
     */
    @Query("SELECT fg FROM FamilyGroup fg WHERE LOWER(fg.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<FamilyGroup> findByNameContainingIgnoreCase(@Param("name") String name);
    
    /**
     * Check if family group exists by name
     */
    boolean existsByName(String name);
    
    /**
     * Find family groups created after a specific date
     */
    @Query("SELECT fg FROM FamilyGroup fg WHERE fg.createdAt >= :date")
    List<FamilyGroup> findByCreatedAtAfter(@Param("date") java.time.LocalDateTime date);
    
    /**
     * Count family groups by member count
     */
    @Query("SELECT fg FROM FamilyGroup fg WHERE SIZE(fg.members) = :memberCount")
    List<FamilyGroup> findByMemberCount(@Param("memberCount") int memberCount);
}
