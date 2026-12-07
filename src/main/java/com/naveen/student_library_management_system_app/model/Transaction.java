package com.naveen.student_library_management_system_app.model;


import com.fasterxml.jackson.annotation.JsonBackReference;
import com.naveen.student_library_management_system_app.enums.TransactionType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Entity
@Setter
@Getter

public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;

    @Column(nullable = false)
    private LocalDate transactionDate;

    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    private TransactionType transactionType;

    @JoinColumn(name = "card_id")
    @ManyToOne
    @JsonBackReference
    private Card card;

    @JoinColumn(name = "book_id")
    @ManyToOne
    @JsonBackReference
    private Book book;

    @PrePersist
    private void beforeSave(){
        this.transactionDate= LocalDate.now();
        if(this.transactionType==TransactionType.BORROW) {
            this.dueDate = this.transactionDate.plusDays(7);
        }
        else{
            this.dueDate=null;
        }
    }
}
