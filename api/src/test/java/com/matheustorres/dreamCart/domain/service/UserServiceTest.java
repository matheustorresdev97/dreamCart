package com.matheustorres.dreamCart.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.matheustorres.dreamCart.domain.exception.InvalidCredentialsException;
import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Role;
import com.matheustorres.dreamCart.domain.model.User;
import com.matheustorres.dreamCart.domain.repository.RoleRepository;
import com.matheustorres.dreamCart.domain.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void findAllReturnsPageFromRepository() {
        User user = new User();
        Pageable pageable = PageRequest.of(0, 10);
        when(userRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(user)));

        Page<User> result = userService.findAll(pageable);

        assertThat(result.getContent()).containsExactly(user);
    }

    @Test
    void findByIdReturnsUserWhenFound() {
        User user = new User();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        User result = userService.findById(1L);

        assertThat(result).isEqualTo(user);
    }

    @Test
    void findByIdThrowsWhenNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createEncodesPasswordAssignsDefaultRoleAndSaves() {
        Role defaultRole = new Role();
        defaultRole.setName("USER");
        User user = new User();
        user.setPassword("plain");

        when(roleRepository.findByName("USER")).thenReturn(Optional.of(defaultRole));
        when(passwordEncoder.encode("plain")).thenReturn("encoded");
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.create(user);

        assertThat(result.getPassword()).isEqualTo("encoded");
        assertThat(result.getRoles()).containsExactly(defaultRole);
        verify(userRepository).save(user);
    }

    @Test
    void createThrowsWhenDefaultRoleIsMissing() {
        User user = new User();
        when(roleRepository.findByName("USER")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.create(user))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateProfileChangesDataOfExistingUserWithoutTouchingPassword() {
        User existing = new User();
        existing.setId(1L);
        existing.setPassword("unchangedHash");
        existing.setRoles(Set.of(new Role()));

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(existing)).thenReturn(existing);

        User result = userService.updateProfile(1L, "Novo", "Nome", "novo@example.com");

        assertThat(result.getFirstName()).isEqualTo("Novo");
        assertThat(result.getLastName()).isEqualTo("Nome");
        assertThat(result.getEmail()).isEqualTo("novo@example.com");
        assertThat(result.getPassword()).isEqualTo("unchangedHash");
    }

    @Test
    void updatePasswordReencodesPasswordWhenCurrentPasswordMatches() {
        User existing = new User();
        existing.setId(1L);
        existing.setPassword("oldHash");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("oldPlain", "oldHash")).thenReturn(true);
        when(passwordEncoder.encode("newPlain")).thenReturn("newHash");
        when(userRepository.save(existing)).thenReturn(existing);

        User result = userService.updatePassword(1L, "oldPlain", "newPlain");

        assertThat(result.getPassword()).isEqualTo("newHash");
    }

    @Test
    void updatePasswordThrowsWhenCurrentPasswordDoesNotMatch() {
        User existing = new User();
        existing.setId(1L);
        existing.setPassword("oldHash");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("wrongPlain", "oldHash")).thenReturn(false);

        assertThatThrownBy(() -> userService.updatePassword(1L, "wrongPlain", "newPlain"))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void deleteRemovesExistingUser() {
        User existing = new User();
        existing.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        userService.delete(1L);

        verify(userRepository).delete(existing);
    }
}
