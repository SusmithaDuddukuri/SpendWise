package com.spendwise.service;

import com.spendwise.dto.TransactionRequest;
import com.spendwise.entity.Category;
import com.spendwise.entity.Transaction;
import com.spendwise.entity.TransactionType;
import com.spendwise.entity.User;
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
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;

    @Transactional
    public Transaction create(TransactionRequest req, User user) {
        Transaction.TransactionBuilder b = Transaction.builder()
                .title(req.getTitle().trim())
                .notes(req.getNotes())
                .amount(req.getAmount())
                .type(req.getType() != null ? req.getType() : TransactionType.EXPENSE)
                .transactionDate(req.getTransactionDate() != null ? req.getTransactionDate() : LocalDate.now())
                .user(user);
        if (req.getCategoryId() != null) {
            Category cat = categoryRepository.findById(req.getCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Category not found"));
            b.category(cat);
        }
        return transactionRepository.save(b.build());
    }

    @Transactional(readOnly = true)
    public List<Transaction> findByUser(User user) {
        return transactionRepository.findByUserOrderByTransactionDateDescCreatedAtDesc(user);
    }

    @Transactional(readOnly = true)
    public Transaction findById(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
    }

    @Transactional
    public Transaction update(Long id, TransactionRequest req, User user) {
        Transaction t = findById(id);
        if (!t.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Access denied");
        }
        t.setTitle(req.getTitle().trim());
        t.setNotes(req.getNotes());
        t.setAmount(req.getAmount());
        t.setType(req.getType());
        t.setTransactionDate(req.getTransactionDate());
        if (req.getCategoryId() != null) {
            t.setCategory(categoryRepository.findById(req.getCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Category not found")));
        } else {
            t.setCategory(null);
        }
        return transactionRepository.save(t);
    }

    @Transactional
    public void delete(Long id, User user) {
        Transaction t = findById(id);
        if (!t.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Access denied");
        }
        transactionRepository.delete(t);
    }

    @Transactional(readOnly = true)
    public BigDecimal getMonthIncome(User user, YearMonth ym) {
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        BigDecimal v = transactionRepository.sumByUserAndTypeAndDateRange(user, TransactionType.INCOME, start, end);
        return v != null ? v : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public BigDecimal getMonthExpense(User user, YearMonth ym) {
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        BigDecimal v = transactionRepository.sumByUserAndTypeAndDateRange(user, TransactionType.EXPENSE, start, end);
        return v != null ? v : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public List<Transaction> findRecent(User user, int limit) {
        List<Transaction> all = findByUser(user);
        return all.size() <= limit ? all : all.subList(0, limit);
    }
}
