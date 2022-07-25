package com.modernapi.chpt04.repository;

import com.modernapi.chpt04.entity.AuthorizationEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AuthorizationRepository extends CrudRepository<AuthorizationEntity, UUID> {
    @Query("select a from AuthorizationEntity a join fetch a.order o where o.id = :orderId")
    Optional<AuthorizationEntity> findByOrderId(@Param("orderId") UUID orderUUID);
}
