package com.campusdrive.auth.service;
import com.campusdrive.auth.repository.UserRepository;
import com.campusdrive.auth.dto.RegisterRequest;
import com.campusdrive.auth.entity.User;
import com.campusdrive.auth.dto.LoginRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;


import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class AuthService{

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    public boolean isEmailRegistered(String email) {
        return userRepository.existsByEmail(email);
    }

        public void register(RegisterRequest request){

        boolean exist = isEmailRegistered(request.getEmail());
                if(exist){
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Email already registered");
                }

//                hashing
        String hashedPassword =passwordEncoder.encode(request.getPassword());

//                user object
        User user =new User(
            request.getName(),
            request.getEmail(),
            hashedPassword
        );
        userRepository.save(user);


    }

//    login check
public void login(LoginRequest request) {

    User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid credentials"
            ));

    if (!passwordEncoder.matches(
            request.getPassword(),
            user.getPasswordHash())) {

        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid credentials"
        );
    }
}
}