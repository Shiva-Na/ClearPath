package com.clearpath.controller;


import com.clearpath.dto.LoginRequest;
import com.clearpath.dto.RegisterRequest;
import com.clearpath.dto.response.ApiResponse;
import com.clearpath.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    public AuthController(AuthService authService){
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(
            @Valid @RequestBody RegisterRequest request){

        authService.registerUser(request);

        ApiResponse<Void> response =
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("User registered successfully.")
                        .data(null)
                        .build();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<String>> login(
            @Valid @RequestBody LoginRequest request){

        String token = authService.loginUser(request);

        ApiResponse<String> response =
                 ApiResponse.<String>builder()
                         .success(true)
                         .message("Login successful.")
                         .data(token)
                         .build();

       return ResponseEntity.ok(response);

        
    }
}
