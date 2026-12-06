package com.naveen.student_library_management_system_app.controller;


import com.naveen.student_library_management_system_app.RequestDto.TransactionRequestDto;
import com.naveen.student_library_management_system_app.repository.TransactionRepository;
import com.naveen.student_library_management_system_app.service.TransactionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transaction")
public class TransactionController {

    TransactionService transactionService;

    TransactionController(TransactionService transactionService){
        this.transactionService=transactionService;
    }

    @PostMapping("/create")
    private ResponseEntity<Object> addTransaction(@RequestBody TransactionRequestDto transactionRequestDto){
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.addTransaction(transactionRequestDto));
    }
}
