
package com.example.AuthService.controllers;

import com.example.AuthService.Dtos.*;
import com.example.AuthService.Services.UserService;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:5173")

public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Signup
    @PostMapping("/signup")
    public String addUser(@RequestBody UserRegesterDto userRegesterDto) {

        return userService.addUser(userRegesterDto);
    }

    // Login
    @PostMapping("/login")
    public String login(@RequestBody UserLoginDto userLoginDto) {

        return userService.loginUser(userLoginDto);
    }

    // Get User By ID
    @GetMapping("/{id}")
    public UserResponseDto getUserById(
            @PathVariable Long id,
            Authentication authentication) {

        UserResponseDto user = userService.getUserById(id);

        // Check ADMIN Role
        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        // Check User Ownership
        boolean isOwner = user.getEmail()
                .equals(authentication.getName());

        // Allow only ADMIN or Owner
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException(
                    "You cannot access this user"
            );
        }

        return user;
    }

    // Update User
    @PutMapping("/{id}")
    public String updateUser(@PathVariable Long id, @RequestBody UserUpdateDto userUpdateDto,Authentication authentication) {

        UserResponseDto user = userService.getUserById(id);

        // Check ADMIN Role
        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        // Check User Ownership
        boolean isOwner = user.getEmail()
                .equals(authentication.getName());

        // Allow only ADMIN or Owner
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException(
                    "You cannot update this user"
            );
        }

        return userService.updateUser(id, userUpdateDto);
    }
    @GetMapping("/me")
    public UserResponseDto getLoggedInUser(
            Authentication authentication) {

        return userService.getLoggedInUser(
                authentication.getName()
        );
    }
}
