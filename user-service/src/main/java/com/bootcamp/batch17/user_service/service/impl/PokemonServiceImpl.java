package com.bootcamp.batch17.user_service.service.impl;

import com.bootcamp.batch17.user_service.dto.response.ResFeignPokemonDetailDto;
import com.bootcamp.batch17.user_service.rest.PokemonClient;
import com.bootcamp.batch17.user_service.service.PokemonService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PokemonServiceImpl implements PokemonService {
    private final PokemonClient pokemonClient;
    @Override
    public ResFeignPokemonDetailDto getDetailPokemon(String id) {
        return pokemonClient.getDetailPokemon(id).getData();
    }
}
