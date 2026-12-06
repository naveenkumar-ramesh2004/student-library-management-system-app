package com.naveen.student_library_management_system_app.ResponseDto;


import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class CardResponseDto {
    private Integer id;
    private Boolean hasActiveBook;
    private Integer penalty;
    private LocalDate expiryDate;
    private LocalDate issueDate;

}
