package soa;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import soa.config.JwtUtil;
import soa.dto.AuthResponse;
import soa.dto.LoginRequest;
import soa.dto.RegisterRequest;
import soa.dto.RegisterResponse;
import soa.dto.UserResponse;
import soa.entity.Role;
import soa.entity.User;
import soa.exception.AuthException;
import soa.repository.UserRepository;
import soa.service.AuthService;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User();
        sampleUser.setId(1L);
        sampleUser.setUsername("alice");
        sampleUser.setEmail("alice@example.com");
        sampleUser.setPassword("encodedPassword");
        sampleUser.setRole(Role.BUYER);
    }

    @Test
    void register_success() {
        RegisterRequest request = new RegisterRequest("alice", "alice@example.com", "Plain@123", Role.BUYER);

        when(userRepository.existsByUsername("alice")).thenReturn(false);
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Plain@123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        RegisterResponse response = authService.register(request);

        assertThat(response).isNotNull();
        assertThat(response.userId()).isEqualTo(1L);
        assertThat(response.username()).isEqualTo("alice");
        assertThat(response.role()).isEqualTo("BUYER");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void register_asAdmin_throwsException() {
        RegisterRequest request = new RegisterRequest("adminUser", "admin@dam.local", "Admin@123", Role.ADMIN);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("Cannot self-register as ADMIN");
    }

    @Test
    void register_duplicateUsername_throwsException() {
        RegisterRequest request = new RegisterRequest("alice", "diff@example.com", "Plain@123", Role.BUYER);
        when(userRepository.existsByUsername("alice")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("Username already taken");
    }

    @Test
    void register_duplicateEmail_throwsException() {
        RegisterRequest request = new RegisterRequest("bob", "alice@example.com", "Plain@123", Role.BUYER);
        when(userRepository.existsByUsername("bob")).thenReturn(false);
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("Email already registered");
    }

    @Test
    void login_success() {
        LoginRequest request = new LoginRequest("alice", "Plain@123");

        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(sampleUser));
        when(jwtUtil.generateToken(1L, "alice", "BUYER")).thenReturn("mock-jwt-token");

        AuthResponse response = authService.login(request);

        assertThat(response).isNotNull();
        assertThat(response.token()).isEqualTo("mock-jwt-token");
        assertThat(response.userId()).isEqualTo(1L);
        assertThat(response.role()).isEqualTo("BUYER");
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void login_userNotFound_throwsException() {
        LoginRequest request = new LoginRequest("unknown", "pwd");
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void getAllUsers_returnsList() {
        when(userRepository.findAll()).thenReturn(List.of(sampleUser));

        List<UserResponse> users = authService.getAllUsers();

        assertThat(users).hasSize(1);
        assertThat(users.get(0).username()).isEqualTo("alice");
    }

    @Test
    void getUserById_whenFound_returnsUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));

        UserResponse user = authService.getUserById(1L);

        assertThat(user.id()).isEqualTo(1L);
        assertThat(user.username()).isEqualTo("alice");
    }

    @Test
    void getUserById_whenNotFound_throwsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.getUserById(99L))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("User not found with id: 99");
    }
}
