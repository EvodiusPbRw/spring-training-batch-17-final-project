package com.bootcamp.batch17.product_service.controller;

import com.bootcamp.batch17.product_service.domain.dto.response.BaseResponse;
import com.bootcamp.batch17.product_service.domain.dto.response.ResReadPokemonDto;
import com.bootcamp.batch17.product_service.domain.dto.response.ResSyncPokemonDataDto;
import com.bootcamp.batch17.product_service.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @PutMapping("/pokemon/sync")
    public ResponseEntity<BaseResponse<ResSyncPokemonDataDto>> syncPokemonData() {
        BaseResponse<ResSyncPokemonDataDto> response = BaseResponse.ok(productService.createPokemonDataByThirdPartyComputableFuture());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/pokemon/async")
    public ResponseEntity<BaseResponse<Object>> asyncPokemonData() {
        productService.createPokemonDataByThirdPartyAsync();
        return ResponseEntity.ok(BaseResponse.ok(null));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<ResReadPokemonDto>> getProductById(
        @PathVariable("id") String id
    ){
        return ResponseEntity.ok(BaseResponse.ok(productService.findById(id)));
    }

    @GetMapping
    public ResponseEntity<BaseResponse<List<ResReadPokemonDto>>> getAllProduct(){
        return ResponseEntity.ok(BaseResponse.ok(productService.findAll()));
    }
}
