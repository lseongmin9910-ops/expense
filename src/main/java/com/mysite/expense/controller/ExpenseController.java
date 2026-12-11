package com.mysite.expense.controller;

import com.mysite.expense.dto.ExpenseDTO;
import com.mysite.expense.dto.ExpenseFilterDTO;
import com.mysite.expense.service.ExpenseService;
import com.mysite.expense.util.DateTimeUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expService;

    @GetMapping("/expenses")
    public String showExpenseList(Model model) {
        List<ExpenseDTO> list = expService.getAllExpenses();
        model.addAttribute("expenses", expService.getAllExpenses());
        model.addAttribute("filter",
                new ExpenseFilterDTO(DateTimeUtil.getCurrentMonthStartDate(), DateTimeUtil.getCurrentMonthDate()));
        Long total = expService.totalExpenses(list); // 총 합계
        model.addAttribute("total", total);
        return "expenses-list";
    }
    //새 비용
    @GetMapping("/createExpense")
    public String createExpense(Model model) {
        model.addAttribute("expense", new ExpenseDTO());
        return "expense-form";
    }
    @PostMapping("/saveOrUpdateExpense")
    public String saveOrUpdateExpense(@Valid @ModelAttribute("expense") ExpenseDTO expenseDTO,
                                       BindingResult result) throws ParseException {
        System.out.println("입력한 expenseDTO 객체 : " + expenseDTO);
        if(result.hasErrors()){
            return "expense-form";
        }
        //서비스의 메서드로 expensDTO를 DB에 저장
        expService.saveExpenseDetails(expenseDTO);
        return "redirect:/expenses";
    }
    //삭제
    @GetMapping("/deleteExpense")
    public String deleteExpense(@RequestParam String id) {
        System.out.println("삭제 비용 번호 : " + id);
        expService.deleteExpense(id);
        return "redirect:/expenses";
    }
    // 수정
    @GetMapping("/updateExpense")
    public String updateExpense(@RequestParam String id, Model model) {
        System.out.println("업데이트 아이템 : " + id);
        model.addAttribute("expense", expService.getExpenseById(id));
        return "expense-form";
    }

}