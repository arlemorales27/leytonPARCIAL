package com.parcial.leytonpar.users.service;

import com.parcial.leytonpar.shared.exception.BadRequestException;
import com.parcial.leytonpar.shared.exception.ResourceNotFoundException;
import com.parcial.leytonpar.users.dto.UserDTO;
import com.parcial.leytonpar.users.model.Role;
import com.parcial.leytonpar.users.model.RoleName;
import com.parcial.leytonpar.users.model.User;
import com.parcial.leytonpar.users.repository.RoleRepository;
import com.parcial.leytonpar.users.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional("postgresTransactionManager")
    public UserDTO.Response create(UserDTO.Request request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoles(resolveRoles(request.getRoles()));
        return toResponse(userRepository.save(user));
    }

    @Transactional("postgresTransactionManager")
    public UserDTO.Response update(Long id, UserDTO.Request request) {
        User user = findEntityById(id);
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        if (request.getRoles() != null && !request.getRoles().isEmpty()) {
            user.setRoles(resolveRoles(request.getRoles()));
        }
        return toResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true, transactionManager = "postgresTransactionManager")
    public UserDTO.Response findById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Transactional(readOnly = true, transactionManager = "postgresTransactionManager")
    public UserDTO.Response findByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return toResponse(user);
    }

    @Transactional(readOnly = true, transactionManager = "postgresTransactionManager")
    public List<UserDTO.Response> findAll() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional("postgresTransactionManager")
    public void delete(Long id) {
        User user = findEntityById(id);
        userRepository.delete(user);
    }

    private User findEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    private Set<Role> resolveRoles(Set<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {
            return Set.of(getRole(RoleName.ROLE_USER));
        }
        return roleNames.stream()
                .map(RoleName::valueOf)
                .map(this::getRole)
                .collect(Collectors.toSet());
    }

    private Role getRole(RoleName roleName) {
        return roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));
    }

    private UserDTO.Response toResponse(User user) {
        UserDTO.Response dto = new UserDTO.Response();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setRoles(user.getRoles().stream().map(role -> role.getName().name()).collect(Collectors.toSet()));
        return dto;
    }
}
