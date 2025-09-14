package com.user.Service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.user.Model.User;
import com.user.Repository.UserRepository;
import com.user.dto.UserDto;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    UserRepository repo;

    @Autowired
    PasswordEncoder passwordEncoder;
    
    //post
    @Override
    public User addUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return repo.save(user);
    }
    
    //getall
    @Override
    public List<User> getAllUsers() {
        return repo.findAll();
    }

    //getbyId
    @Override
    public Optional<User> getUserById(Long id) {
        return repo.findById(id);
    }

    //put
    @Override
    public User updateUser(Long id, User user) {
        User existingUser = repo.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        existingUser.setUsername(user.getUsername());
        existingUser.setEmail(user.getEmail());
        return repo.save(existingUser);
    }

    //delete
    @Override
    public void deleteUser(Long id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("User not found");
        }
        repo.deleteById(id);
    }

    //patch
    public User updateUserDetails(Long id, UserDto updateDTO) {
        User user = repo.findById(id).orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        if (updateDTO.getPhone() != null) user.setPhone(updateDTO.getPhone());
        if (updateDTO.getDesignation() != null) user.setDesignation(updateDTO.getDesignation());
        return repo.save(user);
    }
}
