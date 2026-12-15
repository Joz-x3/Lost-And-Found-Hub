package com.capstone.lostfound.config;

import com.capstone.lostfound.entity.FoundItem;
import com.capstone.lostfound.entity.LostItem;
import com.capstone.lostfound.entity.User;
import com.capstone.lostfound.repository.FoundItemRepository;
import com.capstone.lostfound.repository.LostItemRepository;
import com.capstone.lostfound.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final LostItemRepository lostItemRepository;
    private final FoundItemRepository foundItemRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           LostItemRepository lostItemRepository,
                           FoundItemRepository foundItemRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.lostItemRepository = lostItemRepository;
        this.foundItemRepository = foundItemRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = new User(
                "Campus Admin (Ashwath Desk)",
                "admin@college.edu",
                passwordEncoder.encode("admin123"),
                "ADMIN",
                "Student Welfare Office",
                "9000000001"
        );
        userRepository.save(admin);

        User arjun = new User(
                "Arjun Kumar",
                "arjun@college.edu",
                passwordEncoder.encode("student123"),
                "STUDENT",
                "CSE - 3rd Year",
                "9876543210"
        );
        userRepository.save(arjun);

        User priya = new User(
                "Priya Sharma",
                "priya@college.edu",
                passwordEncoder.encode("student123"),
                "STUDENT",
                "ECE - 3rd Year",
                "9876543211"
        );
        userRepository.save(priya);

        // Seed sample Lost Item (from Project Synopsis Scene 2)
        LostItem lostWallet = new LostItem();
        lostWallet.setTitle("Brown Leather Bifold Wallet");
        lostWallet.setCategory("Wallet & ID");
        lostWallet.setDescription("Brown bifold leather wallet containing college ID card and personal cards.");
        lostWallet.setLostLocation("Library and Cafeteria Pathway");
        lostWallet.setLostDate(LocalDate.now());
        lostWallet.setStatus("LOST");
        lostWallet.setReporter(arjun);
        lostItemRepository.save(lostWallet);

        // Seed sample Found Item (from Project Synopsis Scene 4)
        FoundItem foundWallet = new FoundItem();
        foundWallet.setTitle("Brown Leather Wallet");
        foundWallet.setCategory("Wallet & ID");
        foundWallet.setPublicDescription("Brown leather wallet found near the library entrance wooden bench.");
        foundWallet.setFoundLocation("Library Entrance Bench");
        foundWallet.setFoundDate(LocalDate.now());
        foundWallet.setPrivateVerificationNotes("Contains College ID (Roll: 21CS045), HDFC debit card, and a small scratch near inner fold.");
        foundWallet.setCustodyDesk("Library Admin Counter");
        foundWallet.setStatus("FOUND");
        foundWallet.setReportedBy(priya);
        foundItemRepository.save(foundWallet);
    }
}
