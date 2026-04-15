package com.example.bugdemo.controller;

import com.example.bugdemo.entity.User;
import com.example.bugdemo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @PostMapping
    public User addUser(@RequestBody User user) {
        return userService.addUser(user);
    }

    @GetMapping("/average-age")
    public Map<String, Object> getAverageAge() {
        Map<String, Object> result = new HashMap<>();
        result.put("averageAge", userService.calculateAverageAge());
        return result;
    }

    @PostMapping("/batch-concurrent")
    public Map<String, Object> addUsersConcurrently(@RequestBody List<User> users) throws InterruptedException {
        userService.addUsersConcurrently(users);
        Map<String, Object> result = new HashMap<>();
        result.put("message", "Users added");
        result.put("totalUsers", userService.getAllUsers().size());
        return result;
    }

    @PostMapping("/process-large/{count}")
    public Map<String, Object> processLargeData(@PathVariable int count) {
        userService.processLargeData(count);
        Map<String, Object> result = new HashMap<>();
        result.put("message", "Processed " + count + " records");
        return result;
    }

    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }
}
