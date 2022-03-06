package com.modernapi.chpt04.service;

import com.modernapi.chpt04.controller.handler.ResourceNotFoundException;
import com.modernapi.chpt04.controller.handler.ResourceType;
import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.chpt04.entity.CardEntity;
import com.modernapi.chpt04.entity.UserDetailsEntity;
import com.modernapi.chpt04.repository.UserRepository;
import com.modernapi.chpt04.utils.CardObjects;
import com.modernapi.chpt04.utils.UserDetailsObjects;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class})
class UserServiceTest {
    @Mock
    private UserRepository repository;
    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void deleteById_idInvalid_exceptionIsRaised() {
        //given
        String id = "invalid";

        //when
        //then
        assertThatThrownBy(() -> userService.deleteById(id)).isInstanceOf(IllegalArgumentException.class);
        verify(repository, never()).existsById(any(UUID.class));
        verify(repository, never()).deleteById(any(UUID.class));
    }

    @Test
    void deleteById_whenEntityDoesNotExist_nothingHappens() {
        //given
        UUID id = UUID.randomUUID();
        when(repository.existsById(id)).thenReturn(false);

        //when
        userService.deleteById(id.toString());

        //then
        verify(repository).existsById(id);
        verify(repository, never()).deleteById(any(UUID.class));
    }

    @Test
    void deleteById_whenEntityExists_itIsRemoved() {
        //given
        UUID id = UUID.randomUUID();
        when(repository.existsById(id)).thenReturn(true);

        //when
        userService.deleteById(id.toString());

        //then
        verify(repository).existsById(id);
        verify(repository).deleteById(id);
    }

    @Test
    void getAll_noItems_emptyResultIsReturned() {
        //given
        when(repository.findAll()).thenReturn(List.of());

        //when
        Iterable<UserDetailsEntity> result = userService.getAll();

        //then
        assertThat(result).isEmpty();
        verify(repository).findAll();
    }

    @ParameterizedTest
    @ValueSource(ints = {5, 10, 15})
    void getAll_itemsArePResent_nonEmptyListIsReturned(int size) {
        //given
        List<UserDetailsEntity> expectedUsers = getDummyItems(size);
        when(repository.findAll()).thenReturn(expectedUsers);
        //when
        Iterable<UserDetailsEntity> result = userService.getAll();

        //then
        assertThat(result)
                .isNotEmpty()
                .hasSize(size)
                .containsAll(expectedUsers);
        verify(repository).findAll();
    }

    @Test
    void getAddressesById_entityExists_usersAddressIsReturned() {
        //given
        UserDetailsEntity userEntity = getJoeDoeEntity(true, false);
        when(repository.findById(userEntity.getId())).thenReturn(Optional.of(userEntity));

        //when
        Optional<Iterable<AddressEntity>> userAddresses = userService.getAddressesById(userEntity.getId().toString());

        //then
        assertThat(userAddresses).
                isNotEmpty()
                .contains(userEntity.getAddresses());
        verify(repository).findById(userEntity.getId());
    }

    @Test
    void getAddressesById_entityWithoutAddressesExists_emptyOptionalIsReturned() {
        //given
        UserDetailsEntity userEntity = getJoeDoeEntity(false, false);
        when(repository.findById(userEntity.getId())).thenReturn(Optional.of(userEntity));

        //when
        Optional<Iterable<AddressEntity>> userAddresses = userService.getAddressesById(userEntity.getId().toString());

        //then
        assertThat(userAddresses).isEmpty();
        verify(repository).findById(userEntity.getId());
    }

    @Test
    void getAddressesById_entityDoesNotExist_resourceNotFoundExceptionIsReturned() {
        //given
        UUID userId = UUID.randomUUID();
        when(repository.findById(userId)).thenReturn(Optional.empty());
        ResourceType resourceType = ResourceType.USER;

        //when
        //then
        assertThatThrownBy(() -> userService.getAddressesById(userId.toString()))
                .isInstanceOf(ResourceNotFoundException.class)
                .satisfies(new Condition<>(ex -> {
                    var exception = (ResourceNotFoundException) ex;
                    return exception.getResourceType() == resourceType && exception.getUuid().equals(userId.toString());
                }, "Exception should be of type %s with uuid: %s", resourceType, userId));
        verify(repository).findById(userId);
    }

    @Test
    void getCardById_entityExists_cardEntityIsReturned() {
        //given
        UserDetailsEntity userEntity = getJoeDoeEntity(true, true);
        when(repository.findById(userEntity.getId())).thenReturn(Optional.of(userEntity));

        //when
        Optional<CardEntity> cardOptional = userService.getCardById(userEntity.getId().toString());

        //then
        assertThat(cardOptional)
                .isNotEmpty()
                .hasValueSatisfying(cardEntity -> assertThat(cardEntity).isEqualTo(userEntity.getCard()));
        verify(repository).findById(userEntity.getId());
    }

    @Test
    void getCardById_entityExistsButNoCard_emptyOptionalIsReturnedIsReturned() {
        //given
        UserDetailsEntity userEntity = getJoeDoeEntity(true, false);
        when(repository.findById(userEntity.getId())).thenReturn(Optional.of(userEntity));

        //when
        Optional<CardEntity> cardOptional = userService.getCardById(userEntity.getId().toString());

        //then
        assertThat(cardOptional)
                .isEmpty();
        verify(repository).findById(userEntity.getId());
    }

    @Test
    void getCardById_userNotFound_exceptionIsThrown() {
        UUID userId = UUID.randomUUID();
        when(repository.findById(userId)).thenReturn(Optional.empty());
        ResourceType resourceType = ResourceType.USER;

        //when
        //then
        assertThatThrownBy(() -> userService.getCardById(userId.toString()))
                .isInstanceOf(ResourceNotFoundException.class)
                .satisfies(new Condition<>(ex -> {
                    var exception = (ResourceNotFoundException) ex;
                    return exception.getResourceType() == resourceType && exception.getUuid().equals(userId.toString());
                }, "Exception should be of type %s with uuid: %s", resourceType, userId));
        verify(repository).findById(userId);
    }

    private List<UserDetailsEntity> getDummyItems(int size) {
        List<UserDetailsEntity> userEntities = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            userEntities.add(UserDetailsObjects.getJoeDoeEntity(i));
        }
        return userEntities;
    }

    private UserDetailsEntity getJoeDoeEntity(boolean withAddress, boolean withCard) {
        UserDetailsEntity joeDoeEntity = UserDetailsObjects.getJoeDoeEntity();
        joeDoeEntity.setId(UUID.randomUUID());
        List<AddressEntity> transientAddresses = joeDoeEntity.getAddresses();
        joeDoeEntity.setCard(null);
        List<AddressEntity> addressList = new ArrayList<>(transientAddresses.size());
        joeDoeEntity.setAddresses(null);

        if (withAddress || withCard) {

            if (withAddress) {
                joeDoeEntity.setAddresses(addressList);
            }

            if (withCard) {
                joeDoeEntity.setCard(CardObjects.getCardEntity(joeDoeEntity.getId().toString()));
            }
        }
        return joeDoeEntity;
    }
}