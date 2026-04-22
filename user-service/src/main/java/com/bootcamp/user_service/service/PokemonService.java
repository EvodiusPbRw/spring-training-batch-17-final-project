package com.bootcamp.user_service.service;

import com.bootcamp.user_service.dto.response.ResFeignPokemonDetailDto;

public interface PokemonService {
    ResFeignPokemonDetailDto getDetailPokemon(String id);
}
