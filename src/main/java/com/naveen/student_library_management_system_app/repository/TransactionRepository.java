package com.naveen.student_library_management_system_app.repository;

import com.naveen.student_library_management_system_app.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TransactionRepository extends JpaRepository<Transaction,Integer> {
    Transaction findTopByCardIdOrderByIdDesc(Integer cardId);
    @Query(nativeQuery = true,value="select * from transaction where transaction_type='BORROW'and card_id=:cardId order by id desc limit 1;")
    public Transaction findLastBorrow(Integer cardId);
}
