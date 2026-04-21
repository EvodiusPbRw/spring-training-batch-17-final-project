package com.bootcamp.batch17.product_service.controller;

import com.bootcamp.batch17.product_service.domain.dto.response.BaseResponse;
import com.bootcamp.batch17.product_service.domain.dto.response.ResSyncPokemonDataDto;
import com.bootcamp.batch17.product_service.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @PutMapping("/sync")
    public ResponseEntity<BaseResponse<ResSyncPokemonDataDto>> syncPokemonData() {
        BaseResponse<ResSyncPokemonDataDto> response = BaseResponse.ok(productService.createPokemonDataByThirdPartyComputableFuture());
        return ResponseEntity.ok(response);
    }
}
