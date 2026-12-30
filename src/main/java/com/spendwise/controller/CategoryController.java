package com.spendwise.controller;

import com.spendwise.dto.CategoryRequest;
import com.spendwise.entity.TransactionType;
import com.spendwise.entity.User;
import com.spendwise.security.CustomUserDetails;
import com.spendwise.service.CategoryService;
import com.spendwise.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;
    private final UserService userService;

    @GetMapping
    public String list(@AuthenticationPrincipal CustomUserDetails ud, Model model) {
        User user = userService.findByUsername(ud.getUsername());
        model.addAttribute("categories", categoryService.findByUser(user));
        return "categories/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("categoryRequest", new CategoryRequest());
        model.addAttribute("types", TransactionType.values());
        return "categories/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("categoryRequest") CategoryRequest req,
                         BindingResult result,
                         @AuthenticationPrincipal CustomUserDetails ud,
                         RedirectAttributes ra, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("types", TransactionType.values());
            return "categories/form";
        }
        User user = userService.findByUsername(ud.getUsername());
        categoryService.create(req, user);
        ra.addFlashAttribute("successMessage", "Category created");
        return "redirect:/categories";
    }
}
