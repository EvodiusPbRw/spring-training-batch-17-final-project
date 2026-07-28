package com.bootcamp.batch17.product_service.domain.dto.message;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PokemonTrendingTopFiveMessage {
    private List<PokemonTrendingStatistic> top5;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class PokemonTrendingStatistic {
        private String pokemon;
        private Integer score;
    }
}
