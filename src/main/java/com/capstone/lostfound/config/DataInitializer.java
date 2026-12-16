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
        User admin = ensureUser("Campus Admin (Ashwath Desk)", "admin@college.edu", "admin123", "ADMIN", "Student Welfare Office", "9000000001");
        User staff1 = ensureUser("Ramesh (Library Desk Staff)", "staff@college.edu", "staff123", "STAFF", "Central Library Desk", "9000000002");
        ensureUser("Suresh (Main Gate Security)", "security@college.edu", "staff123", "STAFF", "Main Gate Security", "9000000003");

        User arjun = ensureUser("Arjun Kumar", "arjun@college.edu", "student123", "STUDENT", "CSE - 3rd Year", "9876543210");
        User priya = ensureUser("Priya Sharma", "priya@college.edu", "student123", "STUDENT", "ECE - 3rd Year", "9876543211");
        ensureUser("Beno Jacinth Raj N", "beno@college.edu", "student123", "STUDENT", "CSE - Final Year", "7845538539");

        ensureUser("Dr. Kavitha (Faculty)", "faculty@college.edu", "faculty123", "FACULTY", "Computer Science", "9876500001");
        ensureUser("Prof. Karthik (Faculty)", "karthik.faculty@college.edu", "faculty123", "FACULTY", "Electronics & Comm.", "9876500002");

        if (lostItemRepository.count() == 0) {
            LostItem lostWallet = new LostItem();
            lostWallet.setTitle("Brown Leather Bifold Wallet");
            lostWallet.setCategory("Wallet & ID");
            lostWallet.setDescription("Brown bifold leather wallet containing college ID card and personal cards.");
            lostWallet.setLostLocation("Library and Cafeteria Pathway");
            lostWallet.setLostDate(LocalDate.now());
            lostWallet.setStatus("LOST");
            lostWallet.setReporter(arjun);
            lostItemRepository.save(lostWallet);
        }

        if (foundItemRepository.count() == 0) {
            FoundItem foundWallet = new FoundItem();
            foundWallet.setTitle("Brown Leather Wallet");
            foundWallet.setCategory("Wallet & ID");
            foundWallet.setPublicDescription("Brown leather wallet found near the library entrance wooden bench.");
            foundWallet.setFoundLocation("Library Entrance Bench");
            foundWallet.setFoundDate(LocalDate.now());
            foundWallet.setPrivateVerificationNotes("Contains College ID (Roll: 21CS045), HDFC debit card, and a small scratch near inner fold.");
            foundWallet.setCustodyDesk("Library Admin Counter");
            foundWallet.setStatus("FOUND");
            foundWallet.setReportedBy(priya != null ? priya : staff1);
            foundItemRepository.save(foundWallet);
        }
    }

    private User ensureUser(String fullName, String email, String rawPassword, String role, String department, String mobile) {
        return userRepository.findByEmail(email).orElseGet(() ->
                userRepository.save(new User(fullName, email, passwordEncoder.encode(rawPassword), role, department, mobile))
        );
    }
}
