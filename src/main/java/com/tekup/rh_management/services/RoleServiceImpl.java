package com.tekup.rh_management.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tekup.rh_management.entities.Role;
import com.tekup.rh_management.entities.User;
import com.tekup.rh_management.repositories.RoleRepository;
import com.tekup.rh_management.repositories.UserRepository;

import jakarta.persistence.EntityNotFoundException;
@Service
public class RoleServiceImpl implements IRoleService {

    private RoleRepository roleRepository;
    private UserRepository userRepository;

    public RoleServiceImpl(RoleRepository roleRepository, UserRepository userRepository) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
    }


    @Override
    public Role createRole(Role role) {
        return roleRepository.save(role);
    }

    @Override
    public Role updateRole(Long id, Role updatedRole) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Role not found"));
        role.setName(updatedRole.getName());
        return roleRepository.save(role);
    }

    @Override
    public void deleteRole(Long id) {
        if (!roleRepository.existsById(id)) {
            throw new EntityNotFoundException("Role not found");
        }
        roleRepository.deleteById(id);
    }

    @Override
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    public List<User> getUsersByRoleId(Long roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new EntityNotFoundException("Role not found"));
        return userRepository.findByRole_Name(role.getName());
    }

    @Override
    public void assignRoleToUser(Long roleId, Long userId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new EntityNotFoundException("Role not found"));
        User user = userRepository.findByIdWithRoles(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        // Assign the single role to the user
        user.setRole(role);
        userRepository.save(user);
    }

    @Override
    public void removeRoleFromUser(Long roleId, Long userId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new EntityNotFoundException("Role not found"));
        User user = userRepository.findByIdWithRoles(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        // Remove the role from the user if it matches
        if (user.getRole() != null && user.getRole().getId().equals(roleId)) {
            user.setRole(null);
        }
        userRepository.save(user);
    }


}
