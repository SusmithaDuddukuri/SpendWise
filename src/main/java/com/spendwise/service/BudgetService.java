package com.spendwise.service;

import com.spendwise.dto.BudgetRequest;
import com.spendwise.entity.Budget;
import com.spendwise.entity.Category;
import com.spendwise.entity.User;
import com.spendwise.repository.BudgetRepository;
import com.spendwise.repository.CategoryRepository;
import com.spendwise.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BudgetService {
    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public Budget create(BudgetRequest req, User user) {
        Budget.BudgetBuilder b = Budget.builder()
                .year(req.getYear())
                .month(req.getMonth())
                .amount(req.getAmount())
                .notes(req.getNotes())
                .user(user);
        if (req.getCategoryId() != null) {
            Category cat = categoryRepository.findById(req.getCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Category not found"));
            b.category(cat);
        }
        return budgetRepository.save(b.build());
    }

    @Transactional(readOnly = true)
    public List<Budget> findByUser(User user) {
        return budgetRepository.findByUserOrderByYearDescMonthDesc(user);
    }

    @Transactional(readOnly = true)
    public List<Budget> findCurrentMonth(User user) {
        YearMonth ym = YearMonth.now();
        return budgetRepository.findByUserAndYearAndMonth(user, ym.getYear(), ym.getMonthValue());
    }

    @Transactional(readOnly = true)
    public Budget findById(Long id) {
        return budgetRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Budget not found"));
    }

    @Transactional
    public void delete(Long id, User user) {
        Budget b = findById(id);
        if (!b.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Access denied");
        }
        budgetRepository.delete(b);
    }

    @Transactional(readOnly = true)
    public BigDecimal getSpentForBudget(Budget budget) {
        YearMonth ym = YearMonth.of(budget.getYear(), budget.getMonth());
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        BigDecimal spent;
        if (budget.getCategory() != null) {
            spent = transactionRepository.sumExpenseByCategoryAndDateRange(
                    budget.getUser(), budget.getCategory().getId(), start, end);
        } else {
            spent = transactionRepository.sumByUserAndTypeAndDateRange(
                    budget.getUser(), com.spendwise.entity.TransactionType.EXPENSE, start, end);
        }
        return spent != null ? spent : BigDecimal.ZERO;
    }
}
