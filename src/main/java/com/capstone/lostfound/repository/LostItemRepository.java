package com.capstone.lostfound.repository;

import com.capstone.lostfound.entity.LostItem;
import com.capstone.lostfound.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LostItemRepository extends JpaRepository<LostItem, Long> {

    List<LostItem> findByReporterOrderByCreatedAtDesc(User reporter);

    List<LostItem> findAllByOrderByCreatedAtDesc();

    @Query("SELECT l FROM LostItem l WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR LOWER(l.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(l.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:category IS NULL OR :category = '' OR l.category = :category) AND " +
           "(:location IS NULL OR :location = '' OR LOWER(l.lostLocation) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:status IS NULL OR :status = '' OR l.status = :status) " +
           "ORDER BY l.createdAt DESC")
    List<LostItem> searchLostItems(@Param("keyword") String keyword,
                                   @Param("category") String category,
                                   @Param("location") String location,
                                   @Param("status") String status);
}
