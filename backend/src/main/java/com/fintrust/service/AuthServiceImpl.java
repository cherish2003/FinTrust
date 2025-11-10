package com.fintrust.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fintrust.config.JwtUtils;
import com.fintrust.dto.AuthResponse;
import com.fintrust.dto.LoginRequest;
import com.fintrust.dto.RegisterRequest;
import com.fintrust.model.AuditLog;
import com.fintrust.model.Customer;
import com.fintrust.model.User;
import com.fintrust.repository.CustomerRepository;
import com.fintrust.repository.UserRepository;

@Service
public class AuthServiceImpl implements AuthService {
    
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final AuditLogService auditLogService;

    @Autowired
    public AuthServiceImpl(UserRepository userRepository,
                           CustomerRepository customerRepository,
                           PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager,
                           JwtUtils jwtUtils,
                           AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.auditLogService = auditLogService;
    }
    
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Check if username or email already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        // Create user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(User.Role.CUSTOMER);
        user = userRepository.save(user);
        
        // Create customer profile
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setUser(user);
        customerRepository.save(customer);
        
        // Log registration
        auditLogService.logSuccess(user.getUsername(), AuditLog.ActionType.AUTHENTICATION,
                "USER_REGISTER", "User registered successfully", null);
        
        // Generate token
        String token = jwtUtils.generateToken(user.getUsername());
        
        return new AuthResponse(token, user.getUsername(), user.getEmail(), 
                                user.getRole().name(), user.getId());
    }
    
    @Override
    public AuthResponse login(LoginRequest request) {
        // Authenticate user
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
        
        // Get user details
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Log login
        auditLogService.logSuccess(user.getUsername(), AuditLog.ActionType.AUTHENTICATION,
                "USER_LOGIN", "User logged in successfully", null);
        
        // Generate token
        String token = jwtUtils.generateToken(user.getUsername());
        
        return new AuthResponse(token, user.getUsername(), user.getEmail(), 
                                user.getRole().name(), user.getId());
    }
}
