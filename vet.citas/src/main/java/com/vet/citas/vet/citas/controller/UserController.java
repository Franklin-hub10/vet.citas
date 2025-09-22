package com.vet.citas.vet.citas.controller;

import com.vet.citas.vet.citas.model.User;
import com.vet.citas.vet.citas.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @GetMapping
    public List<User> list() {
        return users.listAll();
    }
}
