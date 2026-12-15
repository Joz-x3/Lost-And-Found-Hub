package com.capstone.lostfound.service;

import com.capstone.lostfound.entity.LostItem;
import com.capstone.lostfound.entity.User;
import com.capstone.lostfound.repository.LostItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LostItemService {

    private final LostItemRepository lostItemRepository;

    public LostItemService(LostItemRepository lostItemRepository) {
        this.lostItemRepository = lostItemRepository;
    }

    public LostItem saveLostItem(LostItem lostItem) {
        return lostItemRepository.save(lostItem);
    }

    public List<LostItem> getAllLostItems() {
        return lostItemRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<LostItem> searchLostItems(String keyword, String category, String location, String status) {
        return lostItemRepository.searchLostItems(keyword, category, location, status);
    }

    public List<LostItem> getLostItemsByReporter(User reporter) {
        return lostItemRepository.findByReporterOrderByCreatedAtDesc(reporter);
    }

    public Optional<LostItem> getLostItemById(Long id) {
        return lostItemRepository.findById(id);
    }

    public void closeLostItem(Long id, User currentUser) {
        LostItem item = lostItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lost item not found with id: " + id));
        if (item.getReporter().getId().equals(currentUser.getId()) || "ADMIN".equals(currentUser.getRole())) {
            item.setStatus("CLOSED");
            lostItemRepository.save(item);
        }
    }

    public void deleteLostItem(Long id, User currentUser) {
        LostItem item = lostItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lost item not found with id: " + id));
        if (item.getReporter().getId().equals(currentUser.getId()) || "ADMIN".equals(currentUser.getRole())) {
            lostItemRepository.deleteById(id);
        }
    }
}
