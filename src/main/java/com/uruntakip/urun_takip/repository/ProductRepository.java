package com.uruntakip.urun_takip.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.uruntakip.urun_takip.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}