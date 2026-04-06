package entity;

import java.util.List;

public class User {
    private String username;
    private String fullname;
    private String email;
    private String phone;
    private String password;
    private List<Integer> doors;

    public User() {
    }

    public User(String username, String fullname, String email, String phone, String password, List<Integer> doors) {
        this.username = username;
        this.fullname = fullname;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.doors = doors;
    }

    
    
    public User(String username, String fullname, String email, String phone, String password) {
        this.username = username;
        this.fullname = fullname;
        this.email = email;
        this.phone = phone;
        this.password = password;
    }

    // Getters & Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public List<Integer> getDoors() {
        return doors;
    }

    public void setDoors(List<Integer> doors) {
        this.doors = doors;
    }
    
    
}


