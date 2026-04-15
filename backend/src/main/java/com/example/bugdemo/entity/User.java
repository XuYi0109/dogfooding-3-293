package com.example.bugdemo.entity;

import lombok.Data;

@Data
public class User {
    private Long id;
    private String username;
    private String email;
    private int age;
}
