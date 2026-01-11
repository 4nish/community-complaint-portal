package com.community.complaint.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ComplaintResponse {

    private Long id;
    private String description;
    private String photoPath;
    private String status;
    private LocalDateTime createdAt;

    // Raised by
    private Long userId;
    private String userName;
    private String userEmail;
}
