package com.spendwise.service;

import com.spendwise.dto.GoalRequest;
import com.spendwise.entity.Goal;
import com.spendwise.entity.User;
import com.spendwise.repository.GoalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GoalService {
    private final GoalRepository goalRepository;

    @Transactional
    public Goal create(GoalRequest req, User user) {
        BigDecimal current = req.getCurrentAmount() != null ? req.getCurrentAmount() : BigDecimal.ZERO;
        Goal goal = Goal.builder()
                .name(req.getName().trim())
                .description(req.getDescription())
                .targetAmount(req.getTargetAmount())
                .currentAmount(current)
                .targetDate(req.getTargetDate())
                .color(req.getColor() != null && !req.getColor().isBlank() ? req.getColor() : "#10b981")
                .user(user)
                .completed(current.compareTo(req.getTargetAmount()) >= 0)
                .build();
        return goalRepository.save(goal);
    }

    @Transactional(readOnly = true)
    public List<Goal> findByUser(User user) {
        return goalRepository.findByUserOrderByCompletedAscTargetDateAsc(user);
    }

    @Transactional(readOnly = true)
    public Goal findById(Long id) {
        return goalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Goal not found"));
    }

    @Transactional
    public Goal update(Long id, GoalRequest req, User user) {
        Goal g = findById(id);
        if (!g.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Access denied");
        }
        g.setName(req.getName().trim());
        g.setDescription(req.getDescription());
        g.setTargetAmount(req.getTargetAmount());
        if (req.getCurrentAmount() != null) {
            g.setCurrentAmount(req.getCurrentAmount());
        }
        g.setTargetDate(req.getTargetDate());
        if (req.getColor() != null && !req.getColor().isBlank()) {
            g.setColor(req.getColor());
        }
        g.setCompleted(g.getCurrentAmount().compareTo(g.getTargetAmount()) >= 0);
        return goalRepository.save(g);
    }

    @Transactional
    public Goal addProgress(Long id, BigDecimal amount, User user) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        Goal g = findById(id);
        if (!g.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Access denied");
        }
        g.setCurrentAmount(g.getCurrentAmount().add(amount));
        if (g.getCurrentAmount().compareTo(g.getTargetAmount()) >= 0) {
            g.setCompleted(true);
        }
        return goalRepository.save(g);
    }

    @Transactional
    public void delete(Long id, User user) {
        Goal g = findById(id);
        if (!g.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Access denied");
        }
        goalRepository.delete(g);
    }
}
