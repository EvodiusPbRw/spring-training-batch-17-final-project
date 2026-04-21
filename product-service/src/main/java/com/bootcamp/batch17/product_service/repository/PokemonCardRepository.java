package com.bootcamp.batch17.product_service.repository;

import com.bootcamp.batch17.product_service.domain.entity.PokemonCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PokemonCardRepository extends JpaRepository<PokemonCard, String> {
}
