package com.tekup.rh_management.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tekup.rh_management.dto.UserDTO;
import com.tekup.rh_management.entities.Role;
import com.tekup.rh_management.entities.User;
import com.tekup.rh_management.exceptions.UserNotFoundException;
import com.tekup.rh_management.repositories.RoleRepository;
import com.tekup.rh_management.repositories.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;


@Service
@Transactional
public class UserServiceImpl implements IUserService {

    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;


    public UserServiceImpl(UserRepository userRepository,PasswordEncoder passwordEncoder, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
    }


    @Override
    public User createUser(UserDTO userDTO) {
    // Check if email exists
    if (userRepository.existsByEmail(userDTO.getEmail())) {
        throw new IllegalArgumentException("Email already exists");
    }
    
    // Check if username exists
    if (userRepository.existsByUsername(userDTO.getUsername())) {
        throw new IllegalArgumentException("Username already exists");
    }
    
    // Convert DTO to Entity
    User user = new User();
    user.setUsername(userDTO.getUsername());
    user.setEmail(userDTO.getEmail());
    user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
    user.setFirstname(userDTO.getFirstName());
    user.setLastname(userDTO.getLastName());
    user.setPoste(userDTO.getPoste());
    
    user.setDateEmbauche(userDTO.getDateEmbauche());
    user.setSalaireBrut(userDTO.getSalaireBrut());
    user.setSoldeConge(userDTO.getSoldeConge());
    user.setDateFinPeriodeEssai(userDTO.getDateFinPeriodeEssai());
    
    // Set role (single role)
    if (userDTO.getRole() != null && !userDTO.getRole().isEmpty()) {
        Role role = roleRepository.findByName(userDTO.getRole())
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + userDTO.getRole()));
        user.setRole(role);

        // Gestion du manager selon le rôle
        if ("ROLE_EMPLOYEE".equals(userDTO.getRole())) {
            // Pour les employés, un manager est obligatoire
            assignManagerToEmployee(user, userDTO.getManagerId());
        } else {
            // Pour les autres rôles (MANAGER, RH, etc.), ignorer le managerId même s'il est fourni
            user.setManager(null);
        }
    }

    return userRepository.save(user);
}

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long id) throws UserNotFoundException {
        return userRepository.findByIdWithRoles(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsernameContainingIgnoreCase(username);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
public User updateUser(Long id, UserDTO userDTO) throws UserNotFoundException {
    User existingUser = userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
    
    // Check email uniqueness
    if (!existingUser.getEmail().equals(userDTO.getEmail()) && 
        userRepository.existsByEmail(userDTO.getEmail())) {
        throw new IllegalArgumentException("Email already exists");
    }
    
    // Check username uniqueness
    if (!existingUser.getUsername().equals(userDTO.getUsername()) && 
        userRepository.existsByUsername(userDTO.getUsername())) {
        throw new IllegalArgumentException("Username already exists");
    }
    
    // Update fields
    existingUser.setUsername(userDTO.getUsername());
    existingUser.setEmail(userDTO.getEmail());
    
    // Only update password if provided
    if (userDTO.getPassword() != null && !userDTO.getPassword().isEmpty()) {
        existingUser.setPassword(passwordEncoder.encode(userDTO.getPassword()));
    }
    
    existingUser.setFirstname(userDTO.getFirstName());
    existingUser.setLastname(userDTO.getLastName());
    existingUser.setPoste(userDTO.getPoste());
    existingUser.setDateEmbauche(userDTO.getDateEmbauche());
    existingUser.setDateFinPeriodeEssai(userDTO.getDateFinPeriodeEssai());
    existingUser.setSalaireBrut(userDTO.getSalaireBrut());
    existingUser.setSoldeConge(userDTO.getSoldeConge());
 
    if (userDTO.getRole() != null && !userDTO.getRole().isEmpty()) {
        Role role = roleRepository.findByName(userDTO.getRole())
                .orElseThrow(() -> new IllegalArgumentException("Invalid role: " + userDTO.getRole()));
        existingUser.setRole(role);

        if ("EMPLOYEE".equals(userDTO.getRole())) {
            assignManagerToEmployee(existingUser, userDTO.getManagerId());
        } else {
            existingUser.setManager(null);
        }
    }

    return userRepository.save(existingUser);
}
    @Override
    public void deleteUser(Long id) throws UserNotFoundException {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getUsersByRole(String roleName) {
        return userRepository.findByRole_Name(roleName);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> searchUsersByName(String searchTerm) {
        return userRepository.findByFirstnameContainingIgnoreCaseOrLastnameContainingIgnoreCase(
                searchTerm, searchTerm);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllManagers() {
        return userRepository.findAllManagers();
    }

    /**
     * Assigne un manager à un employé
     * @param employee L'employé à qui assigner un manager
     * @param managerId L'ID du manager (obligatoire)
     */
    private void assignManagerToEmployee(User employee, Long managerId) {
        if (managerId == null) {
            throw new IllegalArgumentException("Un manager est obligatoire pour les employés");
        }

        User manager = userRepository.findById(managerId)
                .orElseThrow(() -> new IllegalArgumentException("Manager not found with id: " + managerId));

        // Vérifier que le manager a bien le rôle MANAGER
        if (manager.getRole() == null || !"ROLE_MANAGER".equals(manager.getRole().getName())) {
            throw new IllegalArgumentException("L'utilisateur spécifié n'est pas un manager");
        }

        employee.setManager(manager);
    }
}