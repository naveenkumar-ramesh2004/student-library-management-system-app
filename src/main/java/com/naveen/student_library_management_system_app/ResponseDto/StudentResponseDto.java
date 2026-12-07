package com.naveen.student_library_management_system_app.ResponseDto;


import com.naveen.student_library_management_system_app.model.Student;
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

    public static StudentResponseDto fromEntity(Student student){
       return StudentResponseDto.builder()
                .name(student.getName())
                .cardId(student.getCard().getId())
                .hasActiveBook(student.getCard().getHasActiveBook())
                .expiryDate(student.getCard().getExpiryDate())
                .issueDate(student.getCard().getIssueDate())
                .build();
    }
}
