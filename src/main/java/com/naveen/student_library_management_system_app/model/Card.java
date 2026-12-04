package com.naveen.student_library_management_system_app.model;


import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Entity
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;

    @Column(nullable = false)
//    @CreationTimestamp
    private LocalDate issueDate;

    @Column(nullable = false)
    private LocalDate expiryDate;

    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean hasActiveBook;

    @JoinColumn(name = "student_id")
    @OneToOne
    private Student student;


    @OneToMany(cascade = CascadeType.ALL,mappedBy = "card")
    private List<Transaction> transaction;

    @PrePersist
    private void beforeSave(){
        this.issueDate= LocalDate.now();
        this.expiryDate=this.issueDate.plusYears(1);
    }
}
