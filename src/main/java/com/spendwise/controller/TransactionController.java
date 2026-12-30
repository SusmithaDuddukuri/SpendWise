package com.spendwise.controller;

import com.spendwise.dto.TransactionRequest;
import com.spendwise.entity.Transaction;
import com.spendwise.entity.TransactionType;
import com.spendwise.entity.User;
import com.spendwise.security.CustomUserDetails;
import com.spendwise.service.CategoryService;
import com.spendwise.service.TransactionService;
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

@Controller
@RequestMapping("/transactions")
@RequiredArgsConstructor
@Slf4j
public class TransactionController {
    private final TransactionService transactionService;
    private final CategoryService categoryService;
    private final UserService userService;

    @GetMapping
    public String list(@AuthenticationPrincipal CustomUserDetails ud, Model model) {
        User user = userService.findByUsername(ud.getUsername());
        model.addAttribute("transactions", transactionService.findByUser(user));
        return "transactions/list";
    }

    @GetMapping("/new")
    public String createForm(@AuthenticationPrincipal CustomUserDetails ud, Model model) {
        User user = userService.findByUsername(ud.getUsername());
        TransactionRequest req = new TransactionRequest();
        model.addAttribute("txRequest", req);
        model.addAttribute("categories", categoryService.findByUser(user));
        model.addAttribute("types", TransactionType.values());
        return "transactions/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("txRequest") TransactionRequest req,
                         BindingResult result,
                         @AuthenticationPrincipal CustomUserDetails ud,
                         RedirectAttributes ra, Model model) {
        User user = userService.findByUsername(ud.getUsername());
        if (result.hasErrors()) {
            log.warn("Transaction validation errors: {}", result.getAllErrors());
            model.addAttribute("categories", categoryService.findByUser(user));
            model.addAttribute("types", TransactionType.values());
            return "transactions/form";
        }
        try {
            transactionService.create(req, user);
            ra.addFlashAttribute("successMessage", "Transaction saved successfully");
            return "redirect:/transactions";
        } catch (Exception e) {
            log.error("Create transaction failed", e);
            model.addAttribute("categories", categoryService.findByUser(user));
            model.addAttribute("types", TransactionType.values());
            model.addAttribute("errorMessage", e.getMessage());
            return "transactions/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails ud, Model model) {
        User user = userService.findByUsername(ud.getUsername());
        Transaction t = transactionService.findById(id);
        TransactionRequest req = new TransactionRequest();
        req.setTitle(t.getTitle());
        req.setNotes(t.getNotes());
        req.setAmount(t.getAmount());
        req.setType(t.getType());
        req.setTransactionDate(t.getTransactionDate());
        if (t.getCategory() != null) req.setCategoryId(t.getCategory().getId());
        model.addAttribute("txRequest", req);
        model.addAttribute("txId", id);
        model.addAttribute("categories", categoryService.findByUser(user));
        model.addAttribute("types", TransactionType.values());
        return "transactions/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("txRequest") TransactionRequest req,
                         BindingResult result,
                         @AuthenticationPrincipal CustomUserDetails ud,
                         RedirectAttributes ra, Model model) {
        User user = userService.findByUsername(ud.getUsername());
        if (result.hasErrors()) {
            model.addAttribute("txId", id);
            model.addAttribute("categories", categoryService.findByUser(user));
            model.addAttribute("types", TransactionType.values());
            return "transactions/form";
        }
        transactionService.update(id, req, user);
        ra.addFlashAttribute("successMessage", "Transaction updated");
        return "redirect:/transactions";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails ud, RedirectAttributes ra) {
        User user = userService.findByUsername(ud.getUsername());
        transactionService.delete(id, user);
        ra.addFlashAttribute("successMessage", "Transaction deleted");
        return "redirect:/transactions";
    }
}
