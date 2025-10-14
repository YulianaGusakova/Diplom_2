package ru.yandex.praktikum.pojo;

public class User {
    private String email;
    private String password;
    private String name;

    public String getAccessToken() {
        return accessToken;
    }

    public User withAccessToken(String accessToken) {
        this.accessToken = accessToken;
        return this;
    }

    private String accessToken;

    public String getEmail() {
        return email;
    }

    public User withEmail(String email) {
        this.email = email;
        return this;
    }

    public String getPassword() {
        return password;
    }

    public User withPassword(String password) {
        this.password = password;
        return this;
    }

    public String getName() {
        return name;
    }

    public User withName(String name) {
        this.name = name;
        return this;
    }

    }

