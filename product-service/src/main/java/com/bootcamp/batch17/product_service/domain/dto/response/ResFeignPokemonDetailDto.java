package com.bootcamp.batch17.product_service.domain.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResFeignPokemonDetailDto {
    private String id;
    private String name;
    private String rarity;
}
