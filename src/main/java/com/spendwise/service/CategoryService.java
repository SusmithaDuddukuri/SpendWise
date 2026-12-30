package com.spendwise.service;

import com.spendwise.dto.CategoryRequest;
import com.spendwise.entity.Category;
import com.spendwise.entity.TransactionType;
import com.spendwise.entity.User;
import com.spendwise.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;

    @Transactional
    public void seedDefaults(User user) {
        String[][] expense = {
                {"Food & Dining", "bi-cup-hot", "#f97316"},
                {"Transport", "bi-car-front", "#3b82f6"},
                {"Shopping", "bi-bag", "#ec4899"},
                {"Bills & Utilities", "bi-lightning", "#eab308"},
                {"Entertainment", "bi-film", "#8b5cf6"},
                {"Health", "bi-heart-pulse", "#ef4444"},
                {"Education", "bi-book", "#14b8a6"},
                {"Other Expense", "bi-three-dots", "#64748b"}
        };
        String[][] income = {
                {"Salary", "bi-wallet2", "#10b981"},
                {"Freelance", "bi-laptop", "#06b6d4"},
                {"Investment", "bi-graph-up-arrow", "#22c55e"},
                {"Other Income", "bi-cash", "#84cc16"}
        };
        for (String[] c : expense) {
            categoryRepository.save(Category.builder()
                    .name(c[0]).icon(c[1]).color(c[2])
                    .type(TransactionType.EXPENSE).user(user).systemDefault(true).build());
        }
        for (String[] c : income) {
            categoryRepository.save(Category.builder()
                    .name(c[0]).icon(c[1]).color(c[2])
                    .type(TransactionType.INCOME).user(user).systemDefault(true).build());
        }
    }

    @Transactional(readOnly = true)
    public List<Category> findByUser(User user) {
        return categoryRepository.findByUserOrderByNameAsc(user);
    }

    @Transactional(readOnly = true)
    public List<Category> findByUserAndType(User user, TransactionType type) {
        return categoryRepository.findByUserAndTypeOrderByNameAsc(user, type);
    }

    @Transactional
    public Category create(CategoryRequest req, User user) {
        return categoryRepository.save(Category.builder()
                .name(req.getName())
                .icon(req.getIcon() != null ? req.getIcon() : "bi-tag")
                .color(req.getColor() != null ? req.getColor() : "#6366f1")
                .type(req.getType() != null ? req.getType() : TransactionType.EXPENSE)
                .user(user)
                .build());
    }

    @Transactional(readOnly = true)
    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
    }
}
