package com.capstone.lostfound;

import com.capstone.lostfound.entity.ClaimRequest;
import com.capstone.lostfound.entity.FoundItem;
import com.capstone.lostfound.entity.LostItem;
import com.capstone.lostfound.entity.User;
import com.capstone.lostfound.service.*;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DemoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private LostItemService lostItemService;

    @Autowired
    private FoundItemService foundItemService;

    @Autowired
    private ClaimService claimService;

    @Autowired
    private NotificationService notificationService;

    @Test
    void allRolesAreSeededAndAvailable() {
        assertEquals("STUDENT", userService.findByEmail("arjun@college.edu").orElseThrow().getRole());
        assertEquals("FACULTY", userService.findByEmail("faculty@college.edu").orElseThrow().getRole());
        assertEquals("STAFF", userService.findByEmail("staff@college.edu").orElseThrow().getRole());
        assertEquals("ADMIN", userService.findByEmail("admin@college.edu").orElseThrow().getRole());
    }

    @Test
    void endToEndClaimVerificationAndHandoverRemovesItemFromActiveListings() {
        User owner = userService.findByEmail("faculty@college.edu").orElseThrow();
        User finder = userService.findByEmail("priya@college.edu").orElseThrow();

        // 1. Finder registers a found item with confidential notes
        FoundItem found = new FoundItem();
        found.setTitle("Test Faculty Tablet");
        found.setCategory("Electronics");
        found.setPublicDescription("Grey tablet found in Seminar Hall");
        found.setFoundLocation("Seminar Hall 1");
        found.setFoundDate(LocalDate.now());
        found.setPrivateVerificationNotes("Lock screen shows CSE Dept logo, serial XYZ123");
        found.setCustodyDesk("Library Admin Counter");
        found.setReportedBy(finder);
        FoundItem savedFound = foundItemService.saveFoundItem(found);

        assertTrue(foundItemService.getActiveFoundItems().stream()
                .anyMatch(f -> f.getId().equals(savedFound.getId())));

        // Finder cannot claim their own registered found item
        assertThrows(RuntimeException.class, () ->
                claimService.submitClaim(savedFound.getId(), finder, "I found it", "STU-001"));

        // 2. Owner submits a claim
        ClaimRequest claim = claimService.submitClaim(
                savedFound.getId(), owner, "CSE Dept logo on lock screen, serial XYZ123", "FAC-101");
        assertEquals("PENDING_VERIFICATION", claim.getStatus());

        // 3. Duplicate active claim by same owner is rejected
        assertThrows(RuntimeException.class, () ->
                claimService.submitClaim(savedFound.getId(), owner, "Duplicate", "FAC-101"));

        // 4. Admin/Staff approves claim -> status becomes VERIFIED and disappears from active public list
        claimService.approveClaim(claim.getId(), "Verified at desk");
        FoundItem afterApproval = foundItemService.getFoundItemById(savedFound.getId()).orElseThrow();
        assertEquals("VERIFIED", afterApproval.getStatus());
        assertFalse(foundItemService.getActiveFoundItems().stream()
                .anyMatch(f -> f.getId().equals(savedFound.getId())));

        // 5. Staff completes physical handover -> status becomes RETURNED and notifications are sent
        claimService.markItemReturned(savedFound.getId());
        FoundItem afterReturn = foundItemService.getFoundItemById(savedFound.getId()).orElseThrow();
        assertEquals("RETURNED", afterReturn.getStatus());
        assertTrue(notificationService.getUserNotifications(owner).stream()
                .anyMatch(n -> n.getMessage().contains("RETURNED")));
    }

    @Test
    void lostItemReportSearchAndCloseWorkflow() {
        User student = userService.findByEmail("arjun@college.edu").orElseThrow();

        LostItem lost = new LostItem();
        lost.setTitle("Test Blue Umbrella");
        lost.setCategory("Accessories");
        lost.setDescription("Compact blue umbrella");
        lost.setLostLocation("Cafeteria");
        lost.setLostDate(LocalDate.now());
        lost.setReporter(student);
        LostItem saved = lostItemService.saveLostItem(lost);

        List<LostItem> found = lostItemService.searchLostItems("Umbrella", "Accessories", "Cafeteria", "LOST");
        assertFalse(found.isEmpty());

        lostItemService.closeLostItem(saved.getId(), student);
        assertEquals("CLOSED", lostItemService.getLostItemById(saved.getId()).orElseThrow().getStatus());
    }

    @Test
    @WithMockUser(username = "admin@college.edu", roles = {"ADMIN"})
    void adminDashboardAndPagesRenderWithoutErrors() throws Exception {
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isOk());
        mockMvc.perform(get("/found-items")).andExpect(status().isOk());
        mockMvc.perform(get("/lost-items")).andExpect(status().isOk());
        mockMvc.perform(get("/notifications")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "staff@college.edu", roles = {"STAFF"})
    void staffDeskAndVerifyOwnershipPageRenderWithoutErrors() throws Exception {
        User finder = userService.findByEmail("staff@college.edu").orElseThrow();
        User owner = userService.findByEmail("arjun@college.edu").orElseThrow();

        FoundItem item = new FoundItem();
        item.setTitle("Staff Test Item");
        item.setCategory("Keys");
        item.setPublicDescription("Silver key");
        item.setFoundLocation("Library");
        item.setFoundDate(LocalDate.now());
        item.setPrivateVerificationNotes("Tag 101");
        item.setCustodyDesk("Library Desk");
        item.setReportedBy(finder);
        FoundItem saved = foundItemService.saveFoundItem(item);

        ClaimRequest claim = claimService.submitClaim(saved.getId(), owner, "Tag 101", "21CS045");

        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/claims/" + claim.getId())).andExpect(status().isOk());
        mockMvc.perform(get("/found-items/new")).andExpect(status().isOk());
        mockMvc.perform(get("/found-items/" + saved.getId())).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "arjun@college.edu", roles = {"STUDENT"})
    void studentPagesRenderWithoutErrors() throws Exception {
        mockMvc.perform(get("/dashboard")).andExpect(status().isOk());
        mockMvc.perform(get("/found-items")).andExpect(status().isOk());
        mockMvc.perform(get("/lost-items")).andExpect(status().isOk());
        mockMvc.perform(get("/claims/my")).andExpect(status().isOk());
        mockMvc.perform(get("/notifications")).andExpect(status().isOk());
    }

    @Test
    void registrationRejectsShortNameAndAcceptsValidName() {
        User shortNameUser = new User("Ab", "ab@college.edu", "pass123", "STUDENT", "CSE", "9999999999");
        assertThrows(RuntimeException.class, () -> userService.registerUser(shortNameUser));

        User validUser = new User("Abi", "abi@college.edu", "pass123", "STUDENT", "CSE", "9999999998");
        User saved = userService.registerUser(validUser);
        assertEquals("Abi", saved.getFullName());
    }
}
