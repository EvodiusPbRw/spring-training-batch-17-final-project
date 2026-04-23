package com.bootcamp.batch17.user_service.service;

import com.bootcamp.batch17.user_service.dto.response.ResFeignPokemonDetailDto;

public interface PokemonService {
    ResFeignPokemonDetailDto getDetailPokemon(String id);
}
