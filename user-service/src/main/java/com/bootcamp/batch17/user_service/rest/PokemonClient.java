package com.bootcamp.batch17.user_service.rest;

import com.bootcamp.batch17.user_service.dto.response.BaseResponse;
import com.bootcamp.batch17.user_service.dto.response.ResFeignPokemonDetailDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

//@FeignClient(
//        name = "pokemon-service",
//        url = "http://localhost:8081/pokemon/api/products"
//) // tanpa eureka
@FeignClient(
        name = "product-service",
        path = "/product/api/products"
) // dengan eureka
public interface PokemonClient {
    @GetMapping("/{id}")
    BaseResponse<ResFeignPokemonDetailDto> getDetailPokemon(
        @PathVariable("id") String id
    );
}
