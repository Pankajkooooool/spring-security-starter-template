package com.bookmanagement.service;

import com.bookmanagement.dto.AuthRequest;
import com.bookmanagement.dto.AuthResponse;
import com.bookmanagement.dto.RegisterRequest;

public interface AuthService {
    
    AuthResponse register(RegisterRequest request);
    
    AuthResponse login(AuthRequest request);
}