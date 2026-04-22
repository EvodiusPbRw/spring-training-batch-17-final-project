package com.bootcamp.batch17.product_service.service;

import com.bootcamp.batch17.product_service.domain.dto.response.ResFeignPokemonDetailDto;
import com.bootcamp.batch17.product_service.domain.dto.response.ResSyncPokemonDataDto;

public interface ProductService {
    void createPokemonDataByThirdPartyAsync();
    ResSyncPokemonDataDto createPokemonDataByThirdPartyComputableFuture();
    ResFeignPokemonDetailDto findById(String id);
}
