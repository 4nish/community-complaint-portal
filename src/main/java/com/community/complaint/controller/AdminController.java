package com.community.complaint.controller;

import com.community.complaint.entity.Complaint;
import com.community.complaint.entity.User;
import com.community.complaint.repository.ComplaintRepository;
import com.community.complaint.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final ComplaintRepository complaintRepository;

    // Users
    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @DeleteMapping("/users/{id}")
    public String deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return "User deleted";
    }

    // Complaints
    @GetMapping("/complaints")
    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll();
    }

    @PutMapping("/complaints/{id}/status")
    public Complaint updateStatus(@PathVariable Long id,
                                  @RequestParam String status) {

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        complaint.setStatus(status.toUpperCase());
        return complaintRepository.save(complaint);
    }

    @DeleteMapping("/complaints/{id}")
    public String deleteComplaint(@PathVariable Long id) {
        complaintRepository.deleteById(id);
        return "Complaint deleted";
    }
}
