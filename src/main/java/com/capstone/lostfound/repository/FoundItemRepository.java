package com.capstone.lostfound.repository;

import com.capstone.lostfound.entity.FoundItem;
import com.capstone.lostfound.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoundItemRepository extends JpaRepository<FoundItem, Long> {

    List<FoundItem> findByReportedByOrderByCreatedAtDesc(User reportedBy);

    List<FoundItem> findAllByOrderByCreatedAtDesc();

    List<FoundItem> findByStatusOrderByCreatedAtDesc(String status);

    List<FoundItem> findByStatusInOrderByCreatedAtDesc(List<String> statuses);

    @Query("SELECT f FROM FoundItem f WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR LOWER(f.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(f.publicDescription) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:category IS NULL OR :category = '' OR f.category = :category) AND " +
           "(:location IS NULL OR :location = '' OR LOWER(f.foundLocation) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:status IS NULL OR :status = '' OR f.status = :status) " +
           "ORDER BY f.createdAt DESC")
    List<FoundItem> searchFoundItems(@Param("keyword") String keyword,
                                     @Param("category") String category,
                                     @Param("location") String location,
                                     @Param("status") String status);
}
