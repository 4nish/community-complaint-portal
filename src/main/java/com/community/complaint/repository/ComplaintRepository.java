package com.community.complaint.repository;

import com.community.complaint.entity.Complaint;
import com.community.complaint.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    List<Complaint> findByRaisedBy(User user);

    List<Complaint> findByStatus(String status);
}
