package com.bootcamp.user_service.dto.response;

import lombok.Data;

@Data
public class ResFeignPokemonDetailDto {
    private String id;
    private String name;
    private String rarity;
}
