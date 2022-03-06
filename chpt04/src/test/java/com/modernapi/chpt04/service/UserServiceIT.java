package com.modernapi.chpt04.service;

import com.modernapi.chpt04.config.AbstractDBConfig;
import com.modernapi.chpt04.controller.handler.ResourceNotFoundException;
import com.modernapi.chpt04.controller.handler.ResourceType;
import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.chpt04.entity.CardEntity;
import com.modernapi.chpt04.entity.UserDetailsEntity;
import com.modernapi.chpt04.repository.AddressRepository;
import com.modernapi.chpt04.repository.CardRepository;
import com.modernapi.chpt04.repository.UserRepository;
import com.modernapi.chpt04.utils.CardObjects;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;

import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.modernapi.chpt04.utils.UserDetailsObjects.getJoeDoeEntity;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ContextConfiguration(initializers = {AbstractDBConfig.DBInitialization.class})
@Transactional
class UserServiceIT {
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AddressRepository addressRepository;
    @Autowired
    private CardRepository cardRepository;

    @BeforeEach
    void clean() {
        userRepository.deleteAll();
        addressRepository.deleteAll();
        cardRepository.deleteAll();
    }

    @Test
    void deleteById_whenEntityDoesNotExist_nothingHappens() {
        //given
        String id = UUID.randomUUID().toString();

        //when
        //then
        userService.deleteById(id);
    }

    @Test
    void deleteById_whenEntityExists_itIsRemoved() {
        //given
        UUID id = getPersistedJoeDoeEntity(true, true).getId();

        //when
        userService.deleteById(id.toString());

        //then
        assertThat(userRepository.existsById(id)).isFalse();
    }

    @Test
    void getAll_noItems_emptyResultIsReturned() {
        //given
        //when
        Iterable<UserDetailsEntity> result = userService.getAll();

        //then
        assertThat(result).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {5, 10, 15})
    void getAll_itemsArePResent_nonEmptyListIsReturned(int size) {
        //given
        List<UserDetailsEntity> expectedUsers = getDummyPersistedItems(size);
        //when
        Iterable<UserDetailsEntity> result = userService.getAll();

        //then
        assertThat(result)
                .isNotEmpty()
                .hasSize(size)
                .containsAll(expectedUsers);
    }

    @Test
    void getAddressesById_entityExists_usersAddressIsReturned() {
        //given
        UserDetailsEntity userEntity = getPersistedJoeDoeEntity(true, false);

        //when
        Optional<Iterable<AddressEntity>> userAddresses = userService.getAddressesById(userEntity.getId().toString());

        //then
        assertThat(userAddresses).
                isNotEmpty()
                .contains(userEntity.getAddresses());
    }

    @Test
    void getAddressesById_entityWithoutAddressesExists_emptyOptionalIsReturned() {
        //given
        UserDetailsEntity userEntity = getPersistedJoeDoeEntity(false, false);

        //when
        Optional<Iterable<AddressEntity>> userAddresses = userService.getAddressesById(userEntity.getId().toString());

        //then
        assertThat(userAddresses).isEmpty();
    }

    @Test
    void getAddressesById_entityDoesNotExist_resourceNotFoundExceptionIsReturned() {
        //given
        String userId = UUID.randomUUID().toString();
        ResourceType resourceType = ResourceType.USER;

        //when
        //then
        assertThatThrownBy(() -> userService.getAddressesById(userId))
                .isInstanceOf(ResourceNotFoundException.class)
                .satisfies(new Condition<>(ex -> {
                    var exception = (ResourceNotFoundException) ex;
                    return exception.getResourceType() == resourceType && exception.getUuid().equals(userId);
                }, "Exception should be of type %s with uuid: %s", resourceType, userId));
    }

    @Test
    void getCardById_entityExists_cardEntityIsReturned() {
        //given
        UserDetailsEntity userEntity = getPersistedJoeDoeEntity(true, true);

        //when
        Optional<CardEntity> cardOptional = userService.getCardById(userEntity.getId().toString());

        //then
        assertThat(cardOptional)
                .isNotEmpty()
                .hasValueSatisfying(cardEntity -> assertThat(cardEntity).isEqualTo(userEntity.getCard()));
    }

    @Test
    void getCardById_entityExistsButNoCard_emptyOptionalIsReturnedIsReturned() {
        //given
        UserDetailsEntity userEntity = getPersistedJoeDoeEntity(true, false);

        //when
        Optional<CardEntity> cardOptional = userService.getCardById(userEntity.getId().toString());

        //then
        assertThat(cardOptional)
                .isEmpty();
    }

    @Test
    void getCardById_userNotFound_exceptionIsThrown() {
        String userId = UUID.randomUUID().toString();
        ResourceType resourceType = ResourceType.USER;

        //when
        //then
        assertThatThrownBy(() -> userService.getCardById(userId))
                .isInstanceOf(ResourceNotFoundException.class)
                .satisfies(new Condition<>(ex -> {
                    var exception = (ResourceNotFoundException) ex;
                    return exception.getResourceType() == resourceType && exception.getUuid().equals(userId);
                }, "Exception should be of type %s with uuid: %s", resourceType, userId));
    }

    private List<UserDetailsEntity> getDummyPersistedItems(int size) {
        List<UserDetailsEntity> userEntities = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            userEntities.add(userRepository.save(getJoeDoeEntity(i)));
        }
        return userEntities;
    }

    private UserDetailsEntity getPersistedJoeDoeEntity(boolean withAddress, boolean withCard) {
        UserDetailsEntity joeDoeEntity = getJoeDoeEntity();
        List<AddressEntity> transientAddresses = joeDoeEntity.getAddresses();
        joeDoeEntity.setCard(null);
        List<AddressEntity> addressList = new ArrayList<>(transientAddresses.size());
        joeDoeEntity.setAddresses(null);

        if (withAddress || withCard) {
            joeDoeEntity = userRepository.save(joeDoeEntity);

            if (withAddress) {
                for (var address : transientAddresses) {
                    addressList.add(addressRepository.save(address));
                }
                joeDoeEntity.setAddresses(addressList);
            }

            if (withCard) {
                CardEntity cardEntity = cardRepository.save(CardObjects.getCardEntity(joeDoeEntity.getId().toString()));
                joeDoeEntity.setCard(cardEntity);
            }
        }
        return userRepository.save(joeDoeEntity);
    }
}
