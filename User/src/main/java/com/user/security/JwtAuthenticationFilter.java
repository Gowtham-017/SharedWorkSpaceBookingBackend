package com.user.security;

import java.io.IOException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.user.Model.User;
import com.user.Repository.UserRepository;
import com.user.dto.LoginRequest;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtAuthenticationFilter extends UsernamePasswordAuthenticationFilter {
	private final AuthenticationManager authManager;
	private final JwtUtil jwtUtil;
	
	private final UserRepository repo;
	
	public JwtAuthenticationFilter(AuthenticationManager authManager, JwtUtil jwtUtil, UserRepository repo) {
		this. authManager = authManager;
		this.jwtUtil = jwtUtil;
		this.repo = repo;
		setFilterProcessesUrl("/login");
	}

	@Override
	public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) {
		try {
			LoginRequest creds = new ObjectMapper().readValue(request.getInputStream(), LoginRequest.class);
			return authManager.authenticate(new UsernamePasswordAuthenticationToken(creds.getUsername(), creds.getPassword()));
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
	
	@Override
	protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response,
	                                        FilterChain chain, Authentication authResult) throws IOException {

	    String username = authResult.getName(); // or username, whatever you use
	    User user = repo.findByUsername(username) // fetch full user by email
	            .orElseThrow(() -> new RuntimeException("User not found"));

	    String token = jwtUtil.generateToken(authResult.getName(), authResult.getAuthorities(),user);

	    // send token + user info in JSON
	    response.setContentType("application/json");
	    response.getWriter().write("{\"token\":\"" + token + "\","
	            + "\"user\":{"
	            + "\"id\":\"" + user.getUserId() + "\","
	            + "\"username\":\"" + user.getUsername() + "\","
	            + "\"email\":\"" + user.getEmail() + "\","
	            + "\"name\":\"" + user.getUsername() + "\""
	            + "}}");
	}
}