package com.tekup.rh_management.services;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.tekup.rh_management.dto.UserDTO;
import com.tekup.rh_management.entities.User;
import com.tekup.rh_management.exceptions.UserNotFoundException;


public interface IUserService {


    
    List<User> getAllUsers();
    
    Page<User> getAllUsers(Pageable pageable);
    
    User getUserById(Long id) throws UserNotFoundException;
    
    Optional<User> getUserByUsername(String username);
    
    Optional<User> getUserByEmail(String email);
    
    User updateUser(Long id, UserDTO updatedUser) throws UserNotFoundException;
    
    void deleteUser(Long id) throws UserNotFoundException;
    
    List<User> getUsersByRole(String roleName);
    
    List<User> searchUsersByName(String searchTerm);
    
    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    public User createUser(UserDTO userDTO);

    List<User> getAllManagers();
    
}