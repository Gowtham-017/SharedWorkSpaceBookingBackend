package com.user.Service;

import java.util.List;
import java.util.Optional;

import com.user.Model.User;
import com.user.dto.UserDto;

public interface UserService {
	
	//post
	User addUser(User user);
	
	//getall
	List<User> getAllUsers();
	
	//getbyId
	Optional<User> getUserById(Long id);
	
	//update
	User updateUser(Long id, User user);
	
	//delete
	void deleteUser(Long id);
	
	//patch
	User updateUserDetails(Long id, UserDto updateDTO);
}
