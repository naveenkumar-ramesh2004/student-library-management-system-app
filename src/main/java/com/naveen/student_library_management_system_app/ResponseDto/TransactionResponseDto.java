package com.naveen.student_library_management_system_app.ResponseDto;

import com.naveen.student_library_management_system_app.enums.TransactionType;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TransactionResponseDto {
    private Integer cardId;
    private Integer bookId;
    private TransactionType transactionType;
    private String message;
    private String penalty;
}
