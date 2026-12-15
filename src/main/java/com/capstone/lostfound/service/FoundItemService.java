package com.capstone.lostfound.service;

import com.capstone.lostfound.entity.FoundItem;
import com.capstone.lostfound.entity.User;
import com.capstone.lostfound.repository.FoundItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FoundItemService {

    private final FoundItemRepository foundItemRepository;

    public FoundItemService(FoundItemRepository foundItemRepository) {
        this.foundItemRepository = foundItemRepository;
    }

    public FoundItem saveFoundItem(FoundItem foundItem) {
        return foundItemRepository.save(foundItem);
    }

    public List<FoundItem> getAllFoundItems() {
        return foundItemRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<FoundItem> searchFoundItems(String keyword, String category, String location, String status) {
        return foundItemRepository.searchFoundItems(keyword, category, location, status);
    }

    public List<FoundItem> getFoundItemsByFinder(User finder) {
        return foundItemRepository.findByReportedByOrderByCreatedAtDesc(finder);
    }

    public Optional<FoundItem> getFoundItemById(Long id) {
        return foundItemRepository.findById(id);
    }

    public void deleteFoundItem(Long id) {
        foundItemRepository.deleteById(id);
    }
}
