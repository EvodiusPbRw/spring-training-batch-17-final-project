package com.bootcamp.batch17.user_service.controller;

import com.bootcamp.batch17.user_service.dto.response.BaseResponse;
import com.bootcamp.batch17.user_service.dto.response.ResFeignPokemonDetailDto;
import com.bootcamp.batch17.user_service.service.PokemonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pokemon")
@RequiredArgsConstructor
public class PokemonController {
    private final PokemonService pokemonService;

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<ResFeignPokemonDetailDto>> getDetailPokemon(
            @PathVariable("id") String id
    ){
        return ResponseEntity.ok(BaseResponse.success("Success get detail from pokemon service", pokemonService.getDetailPokemon(id)));
    }
}
