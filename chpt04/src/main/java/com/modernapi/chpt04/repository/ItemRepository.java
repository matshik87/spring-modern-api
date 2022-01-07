package com.modernapi.chpt04.repository;

import com.modernapi.chpt04.entity.ItemEntity;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ItemRepository extends CrudRepository<ItemEntity, UUID> {
    //TODO: check may be this is better than original method(below)
    @Query(value = "select i.* from ecomm.cart c left join ecomm.cart_item ci on c.id = ci.cart_id left join ecomm.item i" +
            " on ci.item_id = i.id where c.user_id = :customerId", nativeQuery = true)
    Iterable<ItemEntity> findByCustomerId2(@Param("customerId") UUID customerId);

    @Query(value = "select i.* from ecomm.cart c, ecomm.item i, ecomm.user u, ecomm.cart_item ci where u.id = :customerId and c.user_id=u.id and c.id=ci.cart_id and i.id=ci.item_id", nativeQuery = true)
    Iterable<ItemEntity> findByCustomerId(@Param("customerId") UUID customerId);

    @Modifying(flushAutomatically = true)
    @Query(value = "delete from ecomm.cart_item ci where ci.cart_id = :cartId and ci.item_id in(:itemIds)", nativeQuery = true)
    void deleteFromCartByIds(@Param("itemIds") List<UUID> itemIds, @Param("cartId") UUID cartId);
}
