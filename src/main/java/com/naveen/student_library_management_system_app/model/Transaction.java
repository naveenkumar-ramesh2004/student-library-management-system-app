package com.naveen.student_library_management_system_app.model;


import com.naveen.student_library_management_system_app.enums.TransactionType;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Date;

@Entity
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;

    @Column(nullable = false)
    private LocalDate transactionDate;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    private TransactionType transactionType;

    @JoinColumn(name = "card_id")
    @ManyToOne
    private Card card;

    @JoinColumn(name = "book_id")
    @ManyToOne
    private Book book;

    @PrePersist
    private void beforeSave(){
        this.transactionDate= LocalDate.now();
        this.dueDate=this.transactionDate.plusDays(7);
    }
}
