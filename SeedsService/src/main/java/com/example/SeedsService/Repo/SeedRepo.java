package com.example.SeedsService.Repo;

import com.example.SeedsService.seeds.Seeds;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SeedRepo extends JpaRepository<Seeds,Long> {
    Optional<Seeds> findById(Long seedsId);

}
