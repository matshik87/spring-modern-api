package com.modernapi.chpt04.repository;

import com.modernapi.chpt04.entity.ShipmentEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ShipmentRepository extends CrudRepository<ShipmentEntity, UUID> {
}
