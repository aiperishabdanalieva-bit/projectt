package com.example.projectt.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * The manager's account. Login and password come from application.properties
 * (store.admin.username / store.admin.password) and can be changed in local.properties.
 */
@Component
public class AdminAccount {

    private final String username;
    private final String password;

    public AdminAccount(@Value("${store.admin.username}") String username,
                        @Value("${store.admin.password}") String password) {
        this.username = username;
        this.password = password;
    }

    /** True if the login and password are the manager's. Spaces around them are ignored. */
    public boolean matches(String login, String password) {
        return login != null && password != null
                && login.trim().equalsIgnoreCase(this.username)
                && password.trim().equals(this.password);
    }
}
