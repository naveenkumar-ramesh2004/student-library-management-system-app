package com.naveen.student_library_management_system_app.ResponseDto;


import com.naveen.student_library_management_system_app.model.Book;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class BookResponseDto {
    private Integer id;
    private String name;
    private Integer availableCopies;
    private LocalDate publishingDate;

    public static BookResponseDto fromEntity(Book book){
        return BookResponseDto.builder()
                .id(book.getId())
                .name(book.getName())
                .availableCopies(book.getAvailableCopies())
                .publishingDate(book.getPublishingDate())
                .build();
    }

}
