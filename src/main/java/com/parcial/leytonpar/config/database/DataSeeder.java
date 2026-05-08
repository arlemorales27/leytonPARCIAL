package com.parcial.leytonpar.config.database;

import com.parcial.leytonpar.users.model.Role;
import com.parcial.leytonpar.users.model.RoleName;
import com.parcial.leytonpar.users.model.User;
import com.parcial.leytonpar.users.repository.RoleRepository;
import com.parcial.leytonpar.users.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
public class DataSeeder implements CommandLineRunner {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional("postgresTransactionManager")
    public void run(String... args) {
        Role adminRole = createRoleIfMissing(RoleName.ROLE_ADMIN);
        Role userRole = createRoleIfMissing(RoleName.ROLE_USER);

        if (userRepository.existsByEmail("admin@cafeteria.com")) {
            return;
        }

        User admin = new User();
        admin.setUsername("Admin");
        admin.setEmail("admin@cafeteria.com");
        admin.setPassword(passwordEncoder.encode("Admin123*"));
        admin.setRoles(Set.of(adminRole, userRole));
        userRepository.save(admin);
    }

    private Role createRoleIfMissing(RoleName roleName) {
        return roleRepository.findByName(roleName).orElseGet(() -> {
            Role role = new Role();
            role.setName(roleName);
            return roleRepository.save(role);
        });
    }
}

