package com.community.complaint.service;

import com.community.complaint.entity.Complaint;
import com.community.complaint.entity.User;
import com.community.complaint.exception.ResourceNotFoundException;
import com.community.complaint.exception.UnauthorizedException;
import com.community.complaint.repository.ComplaintRepository;
import com.community.complaint.repository.UserRepository;
import com.community.complaint.util.FileUploadUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;

    public Complaint raiseComplaint(String description,
                                    MultipartFile photo,
                                    String email) throws Exception {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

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

    public List<Complaint> getMyComplaints(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return complaintRepository.findByRaisedBy(user);
    }

    public List<Complaint> getActiveComplaints() {
        return complaintRepository.findByStatus("ACTIVE");
    }

    public Complaint updateComplaint(Long id,
                                     String description,
                                     MultipartFile photo,
                                     String email) throws Exception {

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        if (!complaint.getRaisedBy().getEmail().equals(email)) {
            throw new UnauthorizedException("Not authorized to update this complaint");
        }

        complaint.setDescription(description);

        if (photo != null && !photo.isEmpty()) {
            complaint.setPhotoPath(FileUploadUtil.saveFile(photo));
        }

        return complaintRepository.save(complaint);
    }

    public void deleteComplaint(Long id, String email) {

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        if (!complaint.getRaisedBy().getEmail().equals(email)) {
            throw new UnauthorizedException("Not authorized to delete this complaint");
        }

        complaintRepository.delete(complaint);
    }
}
