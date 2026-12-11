package com.mysite.expense.repository;

import com.mysite.expense.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

public interface ExpenseRepository  extends JpaRepository<Expense, Long> {
    //SELECT * FROM tbl_expense WHERE user_id = ?
    Optional<Expense> findByExpenseId(String expenseId);
    //SELECT * FROM tbl_expense WHERE date BETWEEN startDate AND endDate
    List<Expense> findByUserIdAndDateBetween(Long userId,Date startDate, Date endDate);
    //키워드로 모든 이름 조회
    List<Expense>findByNameContaining(String keyword);
    //키워드 시작일과 종료일 사이의 값으로 조회
    List<Expense> findByNameContainingAndDateBetweenAndUserId(String keyword, Date startDate, Date endDate, Long id);
    //SELECT * FROM tbl_expense WHERE user_id = ?
    List<Expense> findByUserId(Long id);
}
