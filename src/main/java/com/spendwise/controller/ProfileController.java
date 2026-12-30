package com.spendwise.controller;

import com.spendwise.dto.ProfileUpdateRequest;
import com.spendwise.entity.User;
import com.spendwise.security.CustomUserDetails;
import com.spendwise.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {
    private final UserService userService;

    @GetMapping
    public String view(@AuthenticationPrincipal CustomUserDetails ud, Model model) {
        User user = userService.findByUsername(ud.getUsername());
        ProfileUpdateRequest req = new ProfileUpdateRequest();
        req.setFullName(user.getFullName());
        req.setCurrency(user.getCurrency());
        req.setMonthlyIncomeGoal(user.getMonthlyIncomeGoal());
        model.addAttribute("user", user);
        model.addAttribute("profileRequest", req);
        return "profile/view";
    }

    @PostMapping
    public String update(@Valid @ModelAttribute("profileRequest") ProfileUpdateRequest req,
                         BindingResult result,
                         @AuthenticationPrincipal CustomUserDetails ud,
                         RedirectAttributes ra, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("user", userService.findByUsername(ud.getUsername()));
            return "profile/view";
        }
        userService.updateProfile(ud.getUsername(), req);
        ra.addFlashAttribute("successMessage", "Profile updated");
        return "redirect:/profile";
    }
}
