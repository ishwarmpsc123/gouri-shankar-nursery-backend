
package com.example.AuthService.Services;

import com.example.AuthService.Dtos.*;
import com.example.AuthService.entities.User;
import com.example.AuthService.repositories.UserRepo;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CustomUserDetailService customUserDetailService;

    public UserService(
            UserRepo userRepo,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            CustomUserDetailService customUserDetailService) {

        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.customUserDetailService = customUserDetailService;
    }

    // Signup User
    public String addUser(UserRegesterDto userRegesterDto) {

        Optional<User> response =
                userRepo.findByEmail(userRegesterDto.getEmail());

        if (response.isPresent()) {
            return "User already exists";
        }

        User newUser = new User();

        newUser.setEmail(userRegesterDto.getEmail());

        newUser.setPassword(
                passwordEncoder.encode(userRegesterDto.getPassword())
        );

        newUser.setName(userRegesterDto.getName());
        newUser.setAddress(userRegesterDto.getAddress());
        newUser.setMobile(userRegesterDto.getMobile());

        newUser.setRole("USER");
        newUser.setStatus("ACTIVE");

        newUser.setCreatedAt(LocalDateTime.now());
        newUser.setUpdatedAt(LocalDateTime.now());

        userRepo.save(newUser);

        return "User added successfully";
    }

    // Login User and Generate JWT Token
    public String loginUser(UserLoginDto userLoginDto) {

        Optional<User> response =
                userRepo.findByEmail(userLoginDto.getEmail());

        if (response.isPresent()) {

            User user = response.get();

            if (passwordEncoder.matches(
                    userLoginDto.getPassword(),
                    user.getPassword())) {

                UserDetails userDetails =
                        customUserDetailService.loadUserByUsername(
                                user.getEmail()
                        );

                String token = jwtService.generateToken(userDetails);

                return token;

            } else {
                return "Wrong password";
            }

        } else {
            return "Wrong password";
        }
    }

    // Get User By ID
    public UserResponseDto getUserById(Long id) {

        User user = userRepo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        UserResponseDto dto = new UserResponseDto();

        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setName(user.getName());
        dto.setAddress(user.getAddress());
        dto.setRole(user.getRole());
        dto.setStatus(user.getStatus());
        dto.setMobile(user.getMobile());
        dto.setImage(user.getImage());

        return dto;
    }

    // Update User
    public String updateUser(Long id, UserUpdateDto userUpdateDto) {

        User user = userRepo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // Check email
        if (userUpdateDto.getEmail() == null ||
                userUpdateDto.getEmail().trim().isEmpty()) {

            throw new RuntimeException("Email cannot be empty");
        }

        String newEmail = userUpdateDto.getEmail().trim();

        // Check duplicate email
        Optional<User> existingUser =
                userRepo.findByEmail(newEmail);

        if (existingUser.isPresent() &&
                !existingUser.get().getId().equals(id)) {

            throw new RuntimeException("Email already exists");
        }

        // Update User Details
        user.setName(userUpdateDto.getName());
        user.setEmail(newEmail);
        user.setAddress(userUpdateDto.getAddress());
        user.setMobile(userUpdateDto.getMobile());

        // Update Image only when new image path is provided
        if (userUpdateDto.getImage() != null &&
                !userUpdateDto.getImage().trim().isEmpty()) {

            user.setImage(userUpdateDto.getImage());
        }

        user.setUpdatedAt(LocalDateTime.now());

        userRepo.save(user);

        return "User updated successfully";
    }

    // Get Logged In User
    public UserResponseDto getLoggedInUser(String email) {

        Optional<User> response = userRepo.findByEmail(email);

        if (response.isPresent()) {

            User user = response.get();

            UserResponseDto dto = new UserResponseDto();

            dto.setId(user.getId());
            dto.setEmail(user.getEmail());
            dto.setName(user.getName());
            dto.setAddress(user.getAddress());
            dto.setRole(user.getRole());
            dto.setStatus(user.getStatus());
            dto.setMobile(user.getMobile());
            dto.setImage(user.getImage());

            return dto;

        } else {
            throw new RuntimeException("User not found");
        }
    }
}
