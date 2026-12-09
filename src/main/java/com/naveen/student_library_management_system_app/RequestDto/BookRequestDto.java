package com.naveen.student_library_management_system_app.RequestDto;

import com.naveen.student_library_management_system_app.model.Book;
import lombok.AllArgsConstructor;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookRequestDto {
    private String name;
    private Integer availableCopies;
    private LocalDate publishingDate;

}
