package com.greenmove.api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.greenmove.api.entity.Tarifa;

@Repository
public interface TarifaRepository extends JpaRepository<Tarifa, Integer> {
    Optional<Tarifa> findFirstByActivaTrue();

    List<Tarifa> findByActivaTrue();
}
