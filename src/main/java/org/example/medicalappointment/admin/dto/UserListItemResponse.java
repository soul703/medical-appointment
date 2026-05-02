package org.example.medicalappointment.admin.dto;

import org.example.medicalappointment.user.entity.User;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserListItemResponse {
    private Long id;
    private String email;
    private String role;
    private String status;
    private String fullName;
    private String lockReason;
    private LocalDateTime lockedAt;
    private LocalDateTime createdAt;

    public static UserListItemResponse fromEntity(User user, String fullName) {
        return UserListItemResponse.builder()
            .id(user.getId())
            .email(user.getEmail())
            .role(user.getRole().name())
            .status(user.getStatus().name())
            .fullName(fullName)
            .createdAt(user.getCreatedAt())
            .build();
    }
}
