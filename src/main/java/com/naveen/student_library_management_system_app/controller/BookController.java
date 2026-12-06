package com.naveen.student_library_management_system_app.controller;


import com.naveen.student_library_management_system_app.RequestDto.BookRequestDto;
import com.naveen.student_library_management_system_app.ResponseDto.BookResponseDto;
import com.naveen.student_library_management_system_app.model.Book;
import com.naveen.student_library_management_system_app.service.BookService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/book")
public class BookController {
    private BookService bookService;

    BookController(BookService bookService){
        this.bookService=bookService;
    }

    @PostMapping("/save")
    private ResponseEntity<BookResponseDto> addBook(@RequestBody BookRequestDto bookRequestDto){
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body
                        (bookService.addBook(bookRequestDto));
    }
}
