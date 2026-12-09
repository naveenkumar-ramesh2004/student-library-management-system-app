package com.naveen.student_library_management_system_app.service;


import com.naveen.student_library_management_system_app.RequestDto.BookRequestDto;
import com.naveen.student_library_management_system_app.ResponseDto.BookResponseDto;
import com.naveen.student_library_management_system_app.model.Book;
import com.naveen.student_library_management_system_app.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;


@Service
public class BookService {
    BookRepository bookRepository;

    BookService(BookRepository bookRepository){
        this.bookRepository=bookRepository;
    }



    public BookResponseDto addBook(BookRequestDto bookRequestDto){
        Book book = new Book();
        book.setName(bookRequestDto.getName());
        book.setAvailableCopies(bookRequestDto.getAvailableCopies());
        book.setPublishingDate(bookRequestDto.getPublishingDate());

        book=bookRepository.save(book);

        BookResponseDto response=BookResponseDto.builder()
                .name(book.getName())
                .availableCopies(book.getAvailableCopies())
                .publishingDate(book.getPublishingDate())
                .build();

        return  response;
    }

    public void save(Book book){
        bookRepository.save(book);
    }
    public Book findById(Integer id){
        Book book=bookRepository.findById(id).orElse(null);
//        if(book!=null){
//            return BookResponseDto.builder().name(book.getName()).availableCopies(book.getAvailableCopies()).publishingDate(book.getPublishingDate()).build();
//        }
        return book;
    }

    public List<BookResponseDto> getAllBook(){
        List<BookResponseDto> listBook= bookRepository.findAll().stream().map(book -> BookResponseDto.fromEntity(book)).toList();
        return listBook;
    }
}
