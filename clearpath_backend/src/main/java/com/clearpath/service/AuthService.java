package com.clearpath.service;
import com.clearpath.dto.LoginRequest;
import com.clearpath.dto.RegisterRequest;
import com.clearpath.entity.Role;
import com.clearpath.entity.User;
import com.clearpath.exception.EmailAlreadyRegisteredException;
import com.clearpath.exception.InvalidCredentialsException;
import com.clearpath.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                            JwtService jwtService){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }


    public void registerUser(RegisterRequest request){

        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());

        if(existingUser.isPresent()){
            throw new EmailAlreadyRegisteredException("Email already registered");
        }

        User user = new User() ;


        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());

        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.STUDENT);

        userRepository.save(user);


    }

    public String loginUser(LoginRequest request){

        Optional<User> existingUser =
                userRepository.findByEmail(request.getEmail());

        if(existingUser.isEmpty()){
            throw new InvalidCredentialsException("Invalid email or password.");
        }

        User user = existingUser.get();

        if(!passwordEncoder.matches(request.getPassword(), user.getPassword())){
            throw new InvalidCredentialsException("Invalid email or password.");
        }

        return jwtService.generateToken(user);


    }

}
