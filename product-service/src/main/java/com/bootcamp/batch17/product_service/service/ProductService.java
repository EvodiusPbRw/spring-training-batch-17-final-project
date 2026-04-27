package com.bootcamp.batch17.product_service.service;

import com.bootcamp.batch17.product_service.domain.dto.response.ResReadPokemonDto;
import com.bootcamp.batch17.product_service.domain.dto.response.ResSyncPokemonDataDto;

import java.util.List;

public interface ProductService {
    void createPokemonDataByThirdPartyAsync();
    ResSyncPokemonDataDto createPokemonDataByThirdPartyComputableFuture();
    List<ResReadPokemonDto> findAll();
    ResReadPokemonDto findById(String id);
}
