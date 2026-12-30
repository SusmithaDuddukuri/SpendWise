package com.spendwise.controller;

import com.spendwise.entity.User;
import com.spendwise.security.CustomUserDetails;
import com.spendwise.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.YearMonth;

@Controller
@RequiredArgsConstructor
public class DashboardController {
    private final UserService userService;
    private final TransactionService transactionService;
    private final BudgetService budgetService;
    private final GoalService goalService;

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails ud, Model model) {
        User user = userService.findByUsername(ud.getUsername());
        userService.updateLastLogin(user.getUsername());

        YearMonth now = YearMonth.now();
        BigDecimal income = transactionService.getMonthIncome(user, now);
        BigDecimal expense = transactionService.getMonthExpense(user, now);
        if (income == null) income = BigDecimal.ZERO;
        if (expense == null) expense = BigDecimal.ZERO;
        BigDecimal balance = income.subtract(expense);

        model.addAttribute("user", user);
        model.addAttribute("monthIncome", income);
        model.addAttribute("monthExpense", expense);
        model.addAttribute("monthBalance", balance);
        model.addAttribute("recentTx", transactionService.findRecent(user, 8));
        model.addAttribute("budgets", budgetService.findCurrentMonth(user));
        model.addAttribute("goals", goalService.findByUser(user));
        model.addAttribute("currentMonth", now.toString());
        return "dashboard/index";
    }
}
