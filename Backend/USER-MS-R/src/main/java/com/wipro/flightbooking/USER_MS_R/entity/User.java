package com.wipro.flightbooking.USER_MS_R.entity;

import jakarta.persistence.*;

import lombok.Data;


@Entity
@Table(name = "users_read")
@Data

public class User {

    @Id
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "email", unique = true)
    private String email;

    @Column(name = "password")
    private String password;
}