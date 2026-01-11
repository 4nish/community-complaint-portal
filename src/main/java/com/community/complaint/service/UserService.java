package com.community.complaint.service;

import com.community.complaint.entity.User;
import com.community.complaint.exception.ResourceNotFoundException;
import com.community.complaint.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User getCurrentUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public void deleteCurrentUser(String email) {
        User user = getCurrentUser(email);
        userRepository.delete(user);
    }
}
