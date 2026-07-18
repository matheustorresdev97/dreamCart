package com.matheustorres.dreamCart.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.matheustorres.dreamCart.domain.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
}
