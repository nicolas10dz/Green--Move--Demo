package com.greenmove.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.greenmove.api.entity.Pago;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Integer> {
}
