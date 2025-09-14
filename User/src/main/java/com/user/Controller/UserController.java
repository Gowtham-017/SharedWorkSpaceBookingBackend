package com.user.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.user.Model.User;
import com.user.Service.UserService;
import com.user.dto.UserDto;
import com.user.security.CurrentUserUtil;

@RestController
@RequestMapping("api/users")
@CrossOrigin(origins="http://localhost:3000")
public class UserController {
	
	@Autowired
	UserService service;
	
	@Autowired
	CurrentUserUtil currentUserUtil;
	
	//post
	@PostMapping
	public User addUser(@RequestBody User user) {
		return service.addUser(user);
	}
	
	//getall
	@PreAuthorize("hasRole('ROLE_ADMIN')")
	@GetMapping
	public ResponseEntity<List<User>> getAllUsers(){
		return ResponseEntity.ok(service.getAllUsers());				
	}
	
	//getbyId
	@GetMapping("/{id}")
	public ResponseEntity<User> getUserById(@PathVariable Long id){
		return service.getUserById(id)
					  .map(ResponseEntity::ok)
					  .orElse(ResponseEntity.notFound().build());					
	}
	
	//put
	@PutMapping("/{id}")
	public User updateUser(@PathVariable Long id, @RequestBody UserDto userDto) {
		return service.updateUserDetails(id, userDto);
	}	

	//delete
	@PreAuthorize("hasRole('ROLE_ADMIN')")
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteUser(@PathVariable Long id){
		service.deleteUser(id);
		return ResponseEntity.noContent().build();
	}
}
