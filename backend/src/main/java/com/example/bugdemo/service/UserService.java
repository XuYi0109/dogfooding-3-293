package com.example.bugdemo.service;

import com.example.bugdemo.entity.User;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class UserService {

    private static final int MAX_CACHE_SIZE = 1000;
    private static final Map<Long, User> userCache = new LinkedHashMap<Long, User>(MAX_CACHE_SIZE, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, User> eldest) {
            return size() > MAX_CACHE_SIZE;
        }
    };

    private final List<User> userList = new CopyOnWriteArrayList<>();

    public List<User> getAllUsers() {
        return userList;
    }

    public User addUser(User user) {
        userList.add(user);
        userCache.put(user.getId(), user);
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
        for (int i = 0; i < count; i++) {
            User user = new User();
            user.setId((long) i);
            user.setUsername("user" + i);
            userCache.put(user.getId(), user);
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
