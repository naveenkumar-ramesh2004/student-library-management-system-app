package com.naveen.student_library_management_system_app.ResponseDto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentResponseDto {
    private String name;
    private Integer cardId;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private Boolean hasActiveBook;
}
