package org.example.service.interfaces;

import org.example.model.Role;
import org.example.model.User;

import java.util.List;

public interface UserService {
    User createUser(String username, String password, Role role);
    User findByUsername(String username);
    List<User> findAll();
}
