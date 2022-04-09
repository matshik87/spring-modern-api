package com.modernapi.chpt04.service;

import com.modernapi.chpt04.entity.CardEntity;
import com.modernapi.model.dto.CardDto;

import java.util.Optional;

public interface CardService extends BaseService {
    Iterable<CardEntity> retrieveAll();

    Optional<CardEntity> register(CardDto cardDto);

    Optional<CardEntity> retrieveById(String id);

    void deleteById(String id);

}
