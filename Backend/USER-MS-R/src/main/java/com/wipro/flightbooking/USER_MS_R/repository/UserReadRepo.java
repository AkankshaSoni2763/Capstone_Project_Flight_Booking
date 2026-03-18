package com.wipro.flightbooking.USER_MS_R.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.wipro.flightbooking.USER_MS_R.entity.User;

@Repository
public interface UserReadRepo extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    
}