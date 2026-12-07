package ng.ourchemo.data.dto;

import ng.ourchemo.data.models.UserRole;

public record UserResponse(Integer id, String username, String fullName, UserRole role) {
}