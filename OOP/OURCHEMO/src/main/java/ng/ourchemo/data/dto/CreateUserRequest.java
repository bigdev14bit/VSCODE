package ng.ourchemo.data.dto;

import ng.ourchemo.data.models.UserRole;

public record CreateUserRequest(String username, String password, String fullName, UserRole role) {
}