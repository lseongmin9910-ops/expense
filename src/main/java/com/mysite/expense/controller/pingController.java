package com.mysite.expense.controller;

import com.mysite.expense.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class pingController {

    private final ExpenseRepository expRepo;

    @GetMapping("/ping")
    public String ping() {
        expRepo.findAll();
        return "ok";
    }
}

