package com.naveen.student_library_management_system_app.model;


import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Builder
@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;

    @Column(nullable = false)
//    @CreationTimestamp
    private LocalDate issueDate;

    @Column(nullable = false)
    private LocalDate expiryDate;

    @Column(nullable = false)
    @Builder.Default
    private Integer penalty=0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean hasActiveBook=false;

    @JoinColumn(name = "student_id")
    @OneToOne
    @JsonBackReference
    private Student student;


    @OneToMany(cascade = CascadeType.ALL,mappedBy = "card")
    @JsonIgnore
    private List<Transaction> transaction;

    @PrePersist
    private void beforeSave(){
        this.issueDate= LocalDate.now();
        this.expiryDate=this.issueDate.plusYears(1);
    }
}
