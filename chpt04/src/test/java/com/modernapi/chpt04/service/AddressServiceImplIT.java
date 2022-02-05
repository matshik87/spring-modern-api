package com.modernapi.chpt04.service;

import com.modernapi.chpt04.config.AbstractDBConfig;
import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.chpt04.repository.AddressRepository;
import com.modernapi.model.dto.AddressDto;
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
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ContextConfiguration(initializers = {AbstractDBConfig.DBInitialization.class})
@Transactional
class AddressServiceImplIT extends AbstractDBConfig {
    private static final int DEFAULT_ADDRESSES = 5;
    @Autowired
    private AddressRepository repository;
    @Autowired
    private AddressService service;

    @BeforeEach
    void clear() {
        repository.deleteAll();
    }

    @Test
    void createAddress_properAddressPassed_isPersistedAndReturnedInOptional() {
        //given
        AddressDto dummyAddress = AddressDto.builder().street("street").residency("residency").city("city")
                .state("state").pinCode("pincode").number("1").country("country").build();

        //when
        Optional<AddressEntity> result = service.createAddress(dummyAddress);

        //then
        Condition<AddressEntity> equalityCondition = getEqualityCondition(dummyAddress);
        assertThat(result).isPresent().get().satisfies(equalityCondition);
    }

    @Test
    void createAddress_nullReferencePassed_IllegalArgumentExceptionIsThrown() {
        //given
        AddressDto dummyAddress = null;

        //when
        //then
        assertThatThrownBy(() -> service.createAddress(dummyAddress)).hasMessage("Address was not specified.")
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void createAddress_invalidAddressIdIsPassed_IllegalArgumentExceptionIsThrown() {
        //given
        AddressDto dummyAddress = null;

        //when
        //then
        assertThatThrownBy(() -> service.createAddress(dummyAddress)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deleteAddressById_invalidAddressIdIsPassed_IllegalArgumentExceptionIsThrown() {
        //given
        String addressId = "im-am-so-wrong";

        //when
        //then
        assertThatThrownBy(() -> service.deleteAddressById(addressId)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deleteAddressById_validAddressIdIsPassed_AddressInstanceIsRemoved() {
        //given
        UUID addressId = createAddressId();

        //when
        service.deleteAddressById(addressId.toString());

        //then
        assertThat(repository.findById(addressId)).isEmpty();
    }

    @Test
    void getAddressesById_addressIdExists_optionalWithEntityIsReturned() {
        //given
        UUID addressId = createAddressId();

        //when
        Optional<AddressEntity> result = service.getAddressesById(addressId.toString());

        //then
        assertThat(result).isNotEmpty()
                .get()
                .isInstanceOf(AddressEntity.class)
                .has(new Condition<>(entity -> entity.getId().equals(addressId), "Did not return %s", addressId));
    }

    @Test
    void getAddressesById_addressIdDoesNotExist_emptyOptionalIsReturned() {
        //given
        UUID addressId = UUID.randomUUID();

        //when
        Optional<AddressEntity> result = service.getAddressesById(addressId.toString());

        //then
        assertThat(result).isEmpty();
    }


    @ParameterizedTest
    @ValueSource(ints = {5, 10, 15, 20})
    void getAllAddresses_ifExists_allAreReturned(int size) {
        //given
        Iterable<AddressEntity> expectedResult = createDummyAddresses(size);

        //when
        Iterable<AddressEntity> results = service.getAllAddresses();

        //then
        assertThat(results)
                .isNotEmpty()
                .hasSize(size)
                .hasSameElementsAs(expectedResult);
    }

    @Test
    void getAllAddresses_thereIsNoAddress_emptyIterableIsReturned() {
        //given
        //when
        Iterable<AddressEntity> results = service.getAllAddresses();

        //then
        assertThat(results).isEmpty();
    }

    Iterable<AddressEntity> createDummyAddresses(int size) {
        List<AddressEntity> addressEntities = new ArrayList<>(size);

        for (int i = 0; i < size; i++) {
            addressEntities.add(AddressEntity.builder()
                    .city("city_" + i)
                    .country("country_" + i)
                    .number("1" + i)
                    .street("street_" + i)
                    .pinCode("pincode_" + i)
                    .state("state_" + i)
                    .residency("residency_" + i)
                    .build());
        }

        return repository.saveAll(addressEntities);
    }

    UUID createAddressId() {
        return repository.save(AddressEntity.builder()
                .city("city")
                .country("country")
                .street("street")
                .number("1")
                .pinCode("pincode")
                .state("state")
                .residency("residency")
                .build()).getId();
    }

    private Condition<AddressEntity> getEqualityCondition(AddressDto dummyAddress) {
        return new Condition<>(value -> !Objects.isNull(value.getId()) && value.getCity().equals(dummyAddress.getCity())
                && value.getNumber().equals(dummyAddress.getNumber())
                && value.getResidency().equals(dummyAddress.getResidency())
                && value.getPinCode().equals(dummyAddress.getPinCode())
                && value.getState().equals(dummyAddress.getState())
                && value.getStreet().equals(dummyAddress.getStreet()), "Different objects");
    }
}