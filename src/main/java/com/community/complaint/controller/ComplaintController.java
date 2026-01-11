package com.community.complaint.controller;

import com.community.complaint.entity.Complaint;
import com.community.complaint.entity.User;
import com.community.complaint.repository.ComplaintRepository;
import com.community.complaint.repository.UserRepository;
import com.community.complaint.util.FileUploadUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;

    // Raise complaint
    @PostMapping
    public Complaint raiseComplaint(@RequestParam String description,
                                    @RequestParam(required = false) MultipartFile photo,
                                    Principal principal) throws Exception {

        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Complaint complaint = new Complaint();
        complaint.setDescription(description);
        complaint.setStatus("ACTIVE");
        complaint.setCreatedAt(LocalDateTime.now());
        complaint.setRaisedBy(user);

        if (photo != null && !photo.isEmpty()) {
            complaint.setPhotoPath(FileUploadUtil.saveFile(photo));
        }

        return complaintRepository.save(complaint);
    }

    // My complaints
    @GetMapping("/my")
    public List<Complaint> myComplaints(Principal principal) {
        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return complaintRepository.findByRaisedBy(user);
    }

    // Dashboard – all active complaints
    @GetMapping("/active")
    public List<Complaint> activeComplaints() {
        return complaintRepository.findByStatus("ACTIVE");
    }

    // Edit my complaint
    @PutMapping("/{id}")
    public Complaint updateComplaint(@PathVariable Long id,
                                     @RequestParam String description,
                                     @RequestParam(required = false) MultipartFile photo,
                                     Principal principal) throws Exception {

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        if (!complaint.getRaisedBy().getEmail().equals(principal.getName())) {
            throw new RuntimeException("Not authorized");
        }

        complaint.setDescription(description);

        if (photo != null && !photo.isEmpty()) {
            complaint.setPhotoPath(FileUploadUtil.saveFile(photo));
        }

        return complaintRepository.save(complaint);
    }

    // Delete my complaint
    @DeleteMapping("/{id}")
    public String deleteComplaint(@PathVariable Long id, Principal principal) {

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        if (!complaint.getRaisedBy().getEmail().equals(principal.getName())) {
            throw new RuntimeException("Not authorized");
        }

        complaintRepository.delete(complaint);
        return "Complaint deleted";
    }
}
