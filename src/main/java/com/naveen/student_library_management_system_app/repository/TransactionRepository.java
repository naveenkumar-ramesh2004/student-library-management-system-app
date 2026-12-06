package com.naveen.student_library_management_system_app.repository;

import com.naveen.student_library_management_system_app.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction,Integer> {
    Transaction findTopByCardIdOrderByIdDesc(Integer cardId);
}
