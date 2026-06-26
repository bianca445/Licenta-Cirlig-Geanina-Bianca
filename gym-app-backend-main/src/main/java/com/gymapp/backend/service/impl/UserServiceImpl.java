package com.gymapp.backend.service.impl;

import com.gymapp.backend.dto.LoginResponse;
import com.gymapp.backend.dto.UpdateUserRequest;
import com.gymapp.backend.dto.UserLoginDTO;
import com.gymapp.backend.dto.UserResponseDTO;
import com.gymapp.backend.entity.Subscription;
import com.gymapp.backend.entity.User;
import com.gymapp.backend.entity.enums.UserRole;
import com.gymapp.backend.exception.AccessDeniedException;
import com.gymapp.backend.exception.EmailAlreadyExistsException;
import com.gymapp.backend.exception.InvalidCredentialsException;
import com.gymapp.backend.exception.InvalidInputException;
import com.gymapp.backend.mapper.UserMapper;
import com.gymapp.backend.repository.SubscriptionRepository;
import com.gymapp.backend.repository.UserRepository;
import com.gymapp.backend.security.JwtService;
import com.gymapp.backend.service.UserService;
import com.gymapp.backend.service.model.UserModel;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService, UserDetailsService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SubscriptionRepository subscriptionRepository;

    @Override
    @Transactional
    public UserModel registerUser(UserModel userModel) {
        if(userRepository.existsByEmail(userModel.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

       if(userModel.getRole() == null) {
            userModel.setRole(UserRole.CLIENT);
        }

        userModel.setPassword(passwordEncoder.encode(userModel.getPassword()));

        User userEntity = userMapper.toEntity(userModel);
        User savedUserEntity = userRepository.save(userEntity);

        return userMapper.toModel(savedUserEntity);
    }

    @Override
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> {
                    return userMapper.toResponseDTO(userMapper.toModel(user));
                })
                .collect(Collectors.toList());
    }

    @Override
    public LoginResponse loginUser(UserLoginDTO userLoginDTO) {
        User user = userRepository.findByEmail(userLoginDTO.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if(!passwordEncoder.matches(userLoginDTO.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String subStatus;
        if (user.getRole() == UserRole.TRAINER || user.getRole() == UserRole.ADMIN){
            subStatus = "ACTIVE";
        } else{
            Subscription sub = subscriptionRepository.findFirstByUserOrderByStartDateDesc(user);
            subStatus = (sub != null) ? sub.getStatus().toString() : "NONE";
        }



        String token = jwtService.generateToken(user.getEmail());
        UserResponseDTO userResponse = new UserResponseDTO(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );

        return new LoginResponse(userResponse, token, subStatus);
    }

    @Override
    @Transactional
    public UserResponseDTO updateUser(UUID userId, UpdateUserRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentEmail = authentication.getName();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (!user.getEmail().equals(currentEmail)) {
            throw new AccessDeniedException("You are not allowed to change this user's email");
        }

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Current password does not match");
        }

        if (request.getFirstName() != null && !request.getFirstName().isBlank()) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null && !request.getLastName().isBlank()) {
            user.setLastName(request.getLastName());
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            if (!request.getEmail().equals(user.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
                throw new EmailAlreadyExistsException("Email is already taken by another user");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getNewPassword() != null && !request.getNewPassword().isBlank()) {
            if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
                throw new InvalidInputException("Passwords do not match");
            }
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        }

        User updatedUser = userRepository.save(user);

        return userMapper.toResponseDTO(userMapper.toModel(updatedUser));
    }

    @Override
    public UserResponseDTO getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return userMapper.toResponseDTO(userMapper.toModel(user));
    }

    @Override
    public UserResponseDTO promoteToTrainer(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        if(user.getRole() == UserRole.TRAINER) {
            throw new InvalidInputException("Selected user is already trainer");
        }
        if (subscriptionRepository.existsByUser(user)) {
            throw new InvalidInputException("User has an active or past subscription.");
        }

        user.setRole(UserRole.TRAINER);
        userRepository.save(user);

        return userMapper.toResponseDTO(userMapper.toModel(user));
    }

    @Override
    public List<UserResponseDTO> getAllUsersWithoutSubscription() {
        return userRepository.findAllUsersWithoutSubscription().stream()
                .map(user -> userMapper.toResponseDTO(userMapper.toModel(user)))
                .collect(Collectors.toList());
    }

    @Override
    public List<UserResponseDTO> getTrainers() {
        List<User> trainers = userRepository.findByRole(UserRole.TRAINER);
        return trainers.stream()
                .map(user -> userMapper.toResponseDTO(userMapper.toModel(user)))
                .collect(Collectors.toList());
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

}
