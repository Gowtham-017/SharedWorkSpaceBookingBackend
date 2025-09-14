package com.user.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.user.Model.User;
import com.user.Repository.UserRepository;

@Component
public class CurrentUserUtil {

	@Autowired
	private UserRepository userRepository;

	public User getUser() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated()) {
			return null;
		}
		return userRepository.findByUsername(auth.getName()).orElse(null);
	}
}
