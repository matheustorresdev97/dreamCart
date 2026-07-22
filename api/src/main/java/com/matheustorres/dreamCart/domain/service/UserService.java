package com.matheustorres.dreamCart.domain.service;

import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.matheustorres.dreamCart.domain.exception.InvalidCredentialsException;
import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Role;
import com.matheustorres.dreamCart.domain.model.User;
import com.matheustorres.dreamCart.domain.repository.RoleRepository;
import com.matheustorres.dreamCart.domain.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final String DEFAULT_ROLE_NAME = "USER";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com id: " + id));
    }

    public User create(User user) {
        Role defaultRole = roleRepository.findByName(DEFAULT_ROLE_NAME)
                .orElseThrow(() -> new ResourceNotFoundException("Role não encontrada: " + DEFAULT_ROLE_NAME));
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRoles(Set.of(defaultRole));
        return userRepository.save(user);
    }

    public User updateProfile(Long id, String firstName, String lastName, String email) {
        User existing = findById(id);
        existing.setFirstName(firstName);
        existing.setLastName(lastName);
        existing.setEmail(email);
        return userRepository.save(existing);
    }

    public User updatePassword(Long id, String currentPassword, String newPassword) {
        User existing = findById(id);
        if (!passwordEncoder.matches(currentPassword, existing.getPassword())) {
            throw new InvalidCredentialsException("Senha atual incorreta");
        }
        existing.setPassword(passwordEncoder.encode(newPassword));
        return userRepository.save(existing);
    }

    public void delete(Long id) {
        User existing = findById(id);
        userRepository.delete(existing);
    }
}
