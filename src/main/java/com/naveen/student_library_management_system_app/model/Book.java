package com.naveen.student_library_management_system_app.model;


import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.List;

@Entity
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private LocalDate publishingDate;

    @Column(nullable = false)
    private Integer availableCopies;

    @OneToMany(cascade = CascadeType.ALL,mappedBy = "book")
    private List<Transaction> transaction;
}
