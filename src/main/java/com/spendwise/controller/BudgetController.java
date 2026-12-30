package com.spendwise.controller;

import com.spendwise.dto.BudgetRequest;
import com.spendwise.entity.TransactionType;
import com.spendwise.entity.User;
import com.spendwise.security.CustomUserDetails;
import com.spendwise.service.BudgetService;
import com.spendwise.service.CategoryService;
import com.spendwise.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/budgets")
@RequiredArgsConstructor
@Slf4j
public class BudgetController {
    private final BudgetService budgetService;
    private final CategoryService categoryService;
    private final UserService userService;

    @GetMapping
    public String list(@AuthenticationPrincipal CustomUserDetails ud, Model model) {
        User user = userService.findByUsername(ud.getUsername());
        var budgets = budgetService.findByUser(user);
        Map<Long, BigDecimal> spent = new HashMap<>();
        for (var b : budgets) {
            spent.put(b.getId(), budgetService.getSpentForBudget(b));
        }
        model.addAttribute("budgets", budgets);
        model.addAttribute("spentMap", spent);
        return "budgets/list";
    }

    @GetMapping("/new")
    public String createForm(@AuthenticationPrincipal CustomUserDetails ud, Model model) {
        User user = userService.findByUsername(ud.getUsername());
        BudgetRequest req = new BudgetRequest();
        YearMonth now = YearMonth.now();
        req.setYear(now.getYear());
        req.setMonth(now.getMonthValue());
        model.addAttribute("budgetRequest", req);
        model.addAttribute("categories", categoryService.findByUserAndType(user, TransactionType.EXPENSE));
        return "budgets/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("budgetRequest") BudgetRequest req,
                         BindingResult result,
                         @AuthenticationPrincipal CustomUserDetails ud,
                         RedirectAttributes ra, Model model) {
        User user = userService.findByUsername(ud.getUsername());
        if (result.hasErrors()) {
            log.warn("Budget validation errors: {}", result.getAllErrors());
            model.addAttribute("categories", categoryService.findByUserAndType(user, TransactionType.EXPENSE));
            return "budgets/form";
        }
        try {
            budgetService.create(req, user);
            ra.addFlashAttribute("successMessage", "Budget saved successfully");
            return "redirect:/budgets";
        } catch (Exception e) {
            log.error("Create budget failed", e);
            model.addAttribute("categories", categoryService.findByUserAndType(user, TransactionType.EXPENSE));
            model.addAttribute("errorMessage", e.getMessage());
            return "budgets/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails ud, RedirectAttributes ra) {
        User user = userService.findByUsername(ud.getUsername());
        budgetService.delete(id, user);
        ra.addFlashAttribute("successMessage", "Budget deleted");
        return "redirect:/budgets";
    }
}
