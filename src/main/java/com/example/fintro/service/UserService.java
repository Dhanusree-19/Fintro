package com.example.fintro.service;

import com.example.fintro.model.User;

public interface UserService {

    User registerUser(User user);

    User getUserById(Long id);

    User getUserByEmail(String email);
}
