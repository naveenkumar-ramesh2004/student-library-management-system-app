package com.naveen.student_library_management_system_app.ResponseDto;


import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class BookResponseDto {
    private String name;
    private Integer availableCopies;
    private LocalDate publishingDate;

}
