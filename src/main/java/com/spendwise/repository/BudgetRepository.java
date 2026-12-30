package com.spendwise.repository;

import com.spendwise.entity.Budget;
import com.spendwise.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {
    List<Budget> findByUserAndYearAndMonth(User user, int year, int month);
    Optional<Budget> findByUserAndYearAndMonthAndCategoryIsNull(User user, int year, int month);
    List<Budget> findByUserOrderByYearDescMonthDesc(User user);
}
