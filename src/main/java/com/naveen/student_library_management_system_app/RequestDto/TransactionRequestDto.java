package com.naveen.student_library_management_system_app.RequestDto;

import com.naveen.student_library_management_system_app.enums.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionRequestDto {
    private Integer cardId;
    private Integer bookId;
    private TransactionType transactionType;
}
