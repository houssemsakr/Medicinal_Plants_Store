package com.example.userservice.external.repositories;

import com.example.userservice.external.entities.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {

    @Query("SELECT t FROM Token t WHERE t.user.email = ?1")
    Token findByUserEmail(String email);

    void deleteByUserEmail(String email);
}