package com.campusdrive.auth.controller;
import com.campusdrive.auth.dto.RegisterRequest;
import com.campusdrive.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.ResponseEntity;
import com.campusdrive.auth.dto.LoginRequest;



  @RestController


@RequestMapping("/api/auth")
public class AuthController{

//      registration
      @PostMapping("/register")
 public ResponseEntity<String> register( @Valid @RequestBody RegisterRequest request){
    authService.register(request);
     return ResponseEntity.ok("Registration successful");

 }
      private final AuthService authService;
      public AuthController(AuthService authService) {
          this.authService = authService;
      }

//      login
      @PostMapping("/login")
      public ResponseEntity<String> login(
              @Valid @RequestBody LoginRequest request){
          String token = authService.login(request);

          return ResponseEntity.ok(token);
      }

  }
