/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package npc.model;

public class User {
    private final int id;
    private final String username;
    private final String password;
    private final String email;
    private final String role;
    private final String createdAt;

    // Старый конструктор (чтобы InMemoryStore и логин не сломались)
    public User(String username, String password) {
        this(0, username, password, "", "User", "");
    }

    // Новый конструктор под CSV
    public User(int id, String username, String password, String email, String role, String createdAt) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getCreatedAt() { return createdAt; }
}


