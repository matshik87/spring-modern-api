package com.modernapi.chpt04.service;

import java.util.UUID;

public interface BaseService {
    default UUID convertToUUID(String id) {
        return UUID.fromString(id);
    }
}
