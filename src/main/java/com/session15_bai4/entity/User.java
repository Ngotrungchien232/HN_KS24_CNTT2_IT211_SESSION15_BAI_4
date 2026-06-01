package com.session15_bai4.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    // Luu nhieu role cach nhau boi dau phay, vi du: "USER,LIBRARIAN"
    @Column(nullable = false)
    private String roles;
}
