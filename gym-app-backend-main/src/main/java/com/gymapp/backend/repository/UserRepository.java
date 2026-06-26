package com.gymapp.backend.repository;

import com.gymapp.backend.entity.User;
import com.gymapp.backend.entity.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.id NOT IN (SELECT s.user.id FROM Subscription s)")
    List<User> findAllUsersWithoutSubscription();
    List<User> findByRole(UserRole role);
}
