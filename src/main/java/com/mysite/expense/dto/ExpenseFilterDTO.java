package com.mysite.expense.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExpenseFilterDTO {

    //검색 키워드
    private String keyword;
    // 정렬 옵션
    private String sortBy;
    //시작일
    private String startDate;
    // 종료일
    private String endDate;
    //시작시 한달 시작일과 현재날짜를 입력하는 생성자
    public ExpenseFilterDTO(String startDate, String endDate) {
        this.startDate = startDate;
        this.endDate = endDate;
    }
}