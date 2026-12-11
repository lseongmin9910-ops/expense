package com.mysite.expense.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExpenseDTO {

    private Long id;

    private String expenseId;

    @NotBlank(message = "이름을 입력해 주세요")
    @Size(min = 3, message = "이름을 3자 이상 적어주세요")
    private String name;

    private String description;

    @NotNull(message = "비용을 입력해 주세요")
    @Min(value = 10, message = "비용은 최소 10원 이상입니다")
    private Long amount;

    private Date date;

    private String dateString;

}