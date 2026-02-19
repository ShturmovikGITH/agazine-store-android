package com.example.magazine2;

public class User {
    private int id;
    private String name;
    private String login;
    private String phone;
    private String password;
    private String role;
    private boolean isStaff; // true - сотрудник, false - клиент

    // Конструктор для сотрудников
    public User(int id, String name, String login, String phone, String password, String role) {
        this.id = id;
        this.name = name;
        this.login = login;
        this.phone = phone;
        this.password = password;
        this.role = role;
        this.isStaff = true;
    }

    // Конструктор для клиентов
    public User(int id, String name, String login, String phone, String password, boolean isStaff) {
        this.id = id;
        this.name = name;
        this.login = login;
        this.phone = phone;
        this.password = password;
        this.role = "Клиент";
        this.isStaff = false;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getLogin() { return login; }
    public String getPhone() { return phone; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public boolean isStaff() { return isStaff; }

    @Override
    public String toString() {
        return name + " (" + role + ")";
    }
}