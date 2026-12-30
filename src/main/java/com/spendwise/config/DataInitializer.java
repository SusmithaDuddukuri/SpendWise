package com.spendwise.config;

import com.spendwise.entity.*;
import com.spendwise.repository.*;
import com.spendwise.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Seeds demo users/data on first start.
 * Intentionally NOT @Transactional on run() — a caught exception inside
 * @Transactional marks the TX rollback-only and kills application startup.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final GoalRepository goalRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final CategoryService categoryService;

    @Override
    public void run(String... args) {
        try {
            if (userRepository.count() > 0) {
                log.info("Database already has data – skipping seed");
                return;
            }
            log.info("Seeding SpendWise demo data...");
            seed();
            log.info("Demo data seeded successfully. Login: demo / demo123  or  admin / admin123");
        } catch (Exception e) {
            // Never fail application startup because of seed data
            log.error("Failed to seed demo data (app will still start): {}", e.getMessage(), e);
        }
    }

    private void seed() {
        User demo = userRepository.save(User.builder()
                .username("demo")
                .email("demo@spendwise.app")
                .password(passwordEncoder.encode("demo123"))
                .fullName("Demo User")
                .currency("INR")
                .monthlyIncomeGoal(new BigDecimal("80000.00"))
                .role(Role.ROLE_USER)
                .enabled(true)
                .build());
        categoryService.seedDefaults(demo);

        User admin = userRepository.save(User.builder()
                .username("admin")
                .email("admin@spendwise.app")
                .password(passwordEncoder.encode("admin123"))
                .fullName("Admin User")
                .currency("INR")
                .role(Role.ROLE_ADMIN)
                .enabled(true)
                .build());
        categoryService.seedDefaults(admin);

        List<Category> cats = categoryRepository.findByUserOrderByNameAsc(demo);
        Category food = findCat(cats, "food");
        Category salary = findCat(cats, "salary");
        Category transport = findCat(cats, "transport");

        YearMonth ym = YearMonth.now();
        LocalDate today = LocalDate.now();

        if (salary != null) {
            transactionRepository.save(Transaction.builder()
                    .title("Monthly Salary")
                    .amount(new BigDecimal("75000.00"))
                    .type(TransactionType.INCOME)
                    .transactionDate(ym.atDay(1))
                    .category(salary)
                    .user(demo)
                    .build());
        }
        if (food != null) {
            transactionRepository.save(Transaction.builder()
                    .title("Groceries")
                    .amount(new BigDecimal("3200.00"))
                    .type(TransactionType.EXPENSE)
                    .transactionDate(today.minusDays(2))
                    .category(food)
                    .user(demo)
                    .build());
            transactionRepository.save(Transaction.builder()
                    .title("Restaurant")
                    .amount(new BigDecimal("850.00"))
                    .type(TransactionType.EXPENSE)
                    .transactionDate(today.minusDays(1))
                    .category(food)
                    .user(demo)
                    .build());
        }
        if (transport != null) {
            transactionRepository.save(Transaction.builder()
                    .title("Uber / Cab")
                    .amount(new BigDecimal("420.00"))
                    .type(TransactionType.EXPENSE)
                    .transactionDate(today)
                    .category(transport)
                    .user(demo)
                    .build());
        }

        budgetRepository.save(Budget.builder()
                .year(ym.getYear())
                .month(ym.getMonthValue())
                .amount(new BigDecimal("25000.00"))
                .user(demo)
                .notes("Overall monthly expense budget")
                .build());

        if (food != null) {
            budgetRepository.save(Budget.builder()
                    .year(ym.getYear())
                    .month(ym.getMonthValue())
                    .amount(new BigDecimal("8000.00"))
                    .category(food)
                    .user(demo)
                    .build());
        }

        goalRepository.save(Goal.builder()
                .name("Emergency Fund")
                .description("6 months of expenses")
                .targetAmount(new BigDecimal("300000.00"))
                .currentAmount(new BigDecimal("85000.00"))
                .targetDate(today.plusMonths(12))
                .color("#10b981")
                .user(demo)
                .completed(false)
                .build());

        goalRepository.save(Goal.builder()
                .name("New Laptop")
                .targetAmount(new BigDecimal("90000.00"))
                .currentAmount(new BigDecimal("35000.00"))
                .targetDate(today.plusMonths(4))
                .color("#6366f1")
                .user(demo)
                .completed(false)
                .build());
    }

    private Category findCat(List<Category> cats, String keyword) {
        return cats.stream()
                .filter(c -> c.getName() != null && c.getName().toLowerCase().contains(keyword))
                .findFirst()
                .orElse(null);
    }
}
