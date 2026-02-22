package org.example.controller;


import lombok.RequiredArgsConstructor;
import org.example.model.User;
import org.example.model.dto.CreateUserRequest;
import org.example.service.interfaces.UserService;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public User createUser(@RequestBody CreateUserRequest request) {
        return userService.createUser(request.username(), request.password(), request.role());
    }

    @GetMapping("/{username}")
    public User getUserByUsername(@PathVariable String username) {
        return userService.findByUsername(username);
    }

    @GetMapping
    public Iterable<User> getAllUsers() {
        return userService.findAll();
    }
}
