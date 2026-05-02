package org.example.medicalappointment.security;

import org.example.medicalappointment.exception.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Security helper for extracting authenticated principal metadata from Spring Security context.
 */
@Component
public class SecurityUtils {

    public Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails)) {
            throw new BusinessException("FORBIDDEN", "Không tìm thấy thông tin xác thực");
        }
        return ((CustomUserDetails) auth.getPrincipal()).getUserId();
    }

    public String getCurrentUserEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            throw new BusinessException("FORBIDDEN", "Không tìm thấy thông tin xác thực");
        }
        return auth.getName();
    }

    public String getCurrentUserRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities().isEmpty()) {
            throw new BusinessException("FORBIDDEN", "Không tìm thấy thông tin xác thực");
        }
        return auth.getAuthorities().iterator().next()
            .getAuthority().replace("ROLE_", "");
    }
}
