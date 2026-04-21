package com.bootcamp.batch17.product_service.service.impl;

import com.bootcamp.batch17.product_service.domain.dto.response.ResSyncPokemonDataDto;
import com.bootcamp.batch17.product_service.domain.entity.PokemonCard;
import com.bootcamp.batch17.product_service.exception.DataNotFoundException;
import com.bootcamp.batch17.product_service.repository.PokemonCardRepository;
import com.bootcamp.batch17.product_service.rest.PokemonClient;
import com.bootcamp.batch17.product_service.service.ProductService;
import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.collect.Lists;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final PokemonCardRepository pokemonCardRepository;
    private final PokemonClient pokemonClient;
    private final Executor pokemonTaskExecutor;

    @Async
    @Override
    public void createPokemonDataByThirdPartyAsync() {
        JsonNode response = pokemonClient.searchCards(null);
        JsonNode cardList = response.get("data");

        if (cardList == null && !cardList.isArray())
            return;

        List<PokemonCard> cards = new ArrayList<>();

        for (JsonNode node : cardList) {
            PokemonCard card = mapToEntity(node);
            cards.add(card);
        }
        pokemonCardRepository.saveAll(cards);

        log.info("Done processing all pokemon data!");
    }

    @Override
    public ResSyncPokemonDataDto createPokemonDataByThirdPartyComputableFuture() {
        JsonNode response = pokemonClient.searchCards(null);
        JsonNode cardList = response.get("data");

        if (cardList == null && !cardList.isArray())
            throw new DataNotFoundException("Card list not found!");

        List<PokemonCard> allCards = new ArrayList<>();
        cardList.forEach(node -> allCards.add(mapToEntity(node)));

        AtomicInteger totalSuccess = new AtomicInteger(0);
        AtomicInteger totalFailed = new AtomicInteger(0);

        List<CompletableFuture<Void>> futures = Lists.partition(allCards, 100).stream()
                .map(batch -> CompletableFuture.runAsync(() -> {
                    log.info("Processing batch of {} cards on {}", batch.size(), Thread.currentThread().getName());
                    try{
                        pokemonCardRepository.saveAll(batch);
                        totalSuccess.addAndGet(batch.size());
                    }catch (Exception e){
                        totalFailed.addAndGet(batch.size());
                    }
                }, pokemonTaskExecutor)).collect(Collectors.toList());

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenRun(() -> log.info("Done! {} all cards success to proceed!", allCards.size()))
                .join();

        ResSyncPokemonDataDto resSyncPokemonDataDto = new ResSyncPokemonDataDto();
        resSyncPokemonDataDto.setTotalDataSync(allCards.size());
        resSyncPokemonDataDto.setTotalSuccess(totalSuccess.get());
        resSyncPokemonDataDto.setTotalFailed(totalFailed.get());

        return resSyncPokemonDataDto;
    }

    private PokemonCard mapToEntity(JsonNode node) {
        PokemonCard card = new PokemonCard();
        card.setId(node.get("id").asText());
        card.setName(node.get("name").asText());
        card.setRarity(node.path("rarity").asText("Common"));
        card.setRawData(node);
        return card;
    }
}
