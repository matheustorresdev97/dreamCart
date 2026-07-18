package com.matheustorres.dreamCart.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.matheustorres.dreamCart.domain.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
