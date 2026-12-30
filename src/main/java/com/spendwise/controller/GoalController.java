package com.spendwise.controller;

import com.spendwise.dto.GoalRequest;
import com.spendwise.entity.Goal;
import com.spendwise.entity.User;
import com.spendwise.security.CustomUserDetails;
import com.spendwise.service.GoalService;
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

@Controller
@RequestMapping("/goals")
@RequiredArgsConstructor
@Slf4j
public class GoalController {
    private final GoalService goalService;
    private final UserService userService;

    @GetMapping
    public String list(@AuthenticationPrincipal CustomUserDetails ud, Model model) {
        User user = userService.findByUsername(ud.getUsername());
        model.addAttribute("goals", goalService.findByUser(user));
        return "goals/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        GoalRequest req = new GoalRequest();
        req.setCurrentAmount(BigDecimal.ZERO);
        model.addAttribute("goalRequest", req);
        return "goals/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("goalRequest") GoalRequest req,
                         BindingResult result,
                         @AuthenticationPrincipal CustomUserDetails ud,
                         RedirectAttributes ra, Model model) {
        if (result.hasErrors()) {
            log.warn("Goal validation errors: {}", result.getAllErrors());
            return "goals/form";
        }
        try {
            User user = userService.findByUsername(ud.getUsername());
            goalService.create(req, user);
            ra.addFlashAttribute("successMessage", "Goal saved successfully");
            return "redirect:/goals";
        } catch (Exception e) {
            log.error("Create goal failed", e);
            model.addAttribute("errorMessage", e.getMessage());
            return "goals/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Goal g = goalService.findById(id);
        GoalRequest req = new GoalRequest();
        req.setName(g.getName());
        req.setDescription(g.getDescription());
        req.setTargetAmount(g.getTargetAmount());
        req.setCurrentAmount(g.getCurrentAmount());
        req.setTargetDate(g.getTargetDate());
        req.setColor(g.getColor());
        model.addAttribute("goalRequest", req);
        model.addAttribute("goalId", id);
        return "goals/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("goalRequest") GoalRequest req,
                         BindingResult result,
                         @AuthenticationPrincipal CustomUserDetails ud,
                         RedirectAttributes ra, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("goalId", id);
            return "goals/form";
        }
        User user = userService.findByUsername(ud.getUsername());
        goalService.update(id, req, user);
        ra.addFlashAttribute("successMessage", "Goal updated");
        return "redirect:/goals";
    }

    @PostMapping("/{id}/add")
    public String addProgress(@PathVariable Long id,
                              @RequestParam("amount") BigDecimal amount,
                              @AuthenticationPrincipal CustomUserDetails ud,
                              RedirectAttributes ra) {
        User user = userService.findByUsername(ud.getUsername());
        goalService.addProgress(id, amount, user);
        ra.addFlashAttribute("successMessage", "Progress added");
        return "redirect:/goals";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails ud, RedirectAttributes ra) {
        User user = userService.findByUsername(ud.getUsername());
        goalService.delete(id, user);
        ra.addFlashAttribute("successMessage", "Goal deleted");
        return "redirect:/goals";
    }
}
