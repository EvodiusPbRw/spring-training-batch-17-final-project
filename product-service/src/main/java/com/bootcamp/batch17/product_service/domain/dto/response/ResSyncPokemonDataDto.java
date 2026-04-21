package com.bootcamp.batch17.product_service.domain.dto.response;

import lombok.Data;

@Data
public class ResSyncPokemonDataDto {
    private Integer totalSuccess;
    private Integer totalFailed;
    private Integer totalDataSync;
}
