package com.bootcamp.batch17.product_service.repository;

import com.bootcamp.batch17.product_service.domain.entity.PokemonCard;
import com.bootcamp.batch17.product_service.domain.projection.PokemonSimpleProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PokemonCardRepository extends JpaRepository<PokemonCard, String> {
    @Query("""
        SELECT p.id as id, p.name as name, p.rarity as rarity FROM PokemonCard p WHERE p.id = :id
    """)
    Optional<PokemonSimpleProjection> findByIdSimpleProjection(@Param("id") String id);

    @Query("""
        SELECT p.id as id, p.name as name, p.rarity as rarity FROM PokemonCard p
    """)
    List<PokemonSimpleProjection> findAllWithSimpleProjection();
}
