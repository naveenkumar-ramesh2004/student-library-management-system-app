package com.naveen.student_library_management_system_app.controller;


import com.naveen.student_library_management_system_app.RequestDto.BookRequestDto;
import com.naveen.student_library_management_system_app.ResponseDto.BookResponseDto;
import com.naveen.student_library_management_system_app.service.AIService;
import com.naveen.student_library_management_system_app.service.BookService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/book")
public class BookController {

    private BookService bookService;
    private AIService aiService;

    BookController(BookService bookService, AIService aiService){
        this.bookService=bookService;
        this.aiService=aiService;
    }

    @PostMapping("/save")
    private ResponseEntity<BookResponseDto> addBook(@RequestBody BookRequestDto bookRequestDto){
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body
                        (bookService.addBook(bookRequestDto));
    }
    @PostMapping("/ai/description/{id}")
    private ResponseEntity<String> getBookDescription(@PathVariable Integer id){
        return aiService.getBookDescription(id);
    }

    @GetMapping("/all")
    private List<BookResponseDto> getAllBook(){
        return bookService.getAllBook();
    }
}
