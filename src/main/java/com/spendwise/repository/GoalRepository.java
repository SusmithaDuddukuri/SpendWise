package com.spendwise.repository;

import com.spendwise.entity.Goal;
import com.spendwise.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GoalRepository extends JpaRepository<Goal, Long> {
    List<Goal> findByUserOrderByCompletedAscTargetDateAsc(User user);
}
