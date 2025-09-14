package com.user.Controller;

import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.user.Model.Authority;
import com.user.Model.User;
import com.user.Repository.UserRepository;
import com.user.dto.SignupRequest;
import com.user.enums.Role;

@RestController
@CrossOrigin(origins="http://localhost:3000")
public class SignupController {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@PostMapping("/signup")
	public String userregister(@RequestBody SignupRequest request) {
		return register(request,Role.ROLE_USER);
	}
	
	@PostMapping("/signup/admin")
	public String adminregister(@RequestBody SignupRequest request) {
		return register(request,Role.ROLE_ADMIN);
	}

	public String register(@RequestBody SignupRequest request, Role role) {
		if (userRepository.existsByUsername(request.getUsername())) {
			return "Username already exists!";
		}
		User user = new User();
		user.setUsername(request.getUsername());
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setEmail(request.getEmail());

		Authority authority = new Authority(role, user);
		user.setAuthorities(Set.of(authority));

		userRepository.save(user);
		return "User registered successfully!";
	}
}
