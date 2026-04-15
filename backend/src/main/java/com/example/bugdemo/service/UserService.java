package com.example.bugdemo.service;

import com.example.bugdemo.entity.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class UserService {

    private static final List<User> userCache = new ArrayList<>();

    private final List<User> userList = new CopyOnWriteArrayList<>();

    public List<User> getAllUsers() {
        return userList;
    }

    public User addUser(User user) {
        userList.add(user);
        userCache.add(user);
        return user;
    }

    public int calculateAverageAge() {
        if (userList.isEmpty()) {
            return 0;
        }
        int totalAge = 0;
        for (User user : userList) {
            totalAge += user.getAge();
        }
        return totalAge / userList.size();
    }

    public void addUsersConcurrently(List<User> users) throws InterruptedException {
        Runnable task = () -> {
            for (User user : users) {
                userList.add(user);
            }
        };

        Thread thread1 = new Thread(task);
        Thread thread2 = new Thread(task);
        Thread thread3 = new Thread(task);

        thread1.start();
        thread2.start();
        thread3.start();

        thread1.join();
        thread2.join();
        thread3.join();
    }

    public void processLargeData(int count) {
        userCache.clear();
        for (int i = 0; i < count; i++) {
            User user = new User();
            user.setId((long) i);
            user.setUsername("user" + i);
            userCache.add(user);
        }
    }

    public User getUserById(Long id) {
        for (User user : userList) {
            if (user.getId() == id) {
                return user;
            }
        }
        return null;
    }
}
