package com.modernapi.chpt04.service;

import com.modernapi.chpt04.entity.AddressEntity;
import com.modernapi.chpt04.repository.AddressRepository;
import com.modernapi.model.dto.AddAddressDto;
import com.modernapi.model.dto.AddressDto;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({SpringExtension.class})
class AddressServiceImplTest {

    @Mock
    private AddressRepository addressRepository;
    @InjectMocks
    private AddressServiceImpl addressService;

    @Test
    void createAddress_properAddressPassed_isPersistedAndReturnedInOptional() {
        //given
        AddAddressDto dummyAddress = AddAddressDto.addAddressReqBuilder().street("street").residency("residency").city("city")
                .state("state").pinCode("pincode").number("1").country("country").build();
        when(addressRepository.save(any(AddressEntity.class))).thenAnswer(answer -> {
            AddressEntity argument = answer.getArgument(0, AddressEntity.class);
            argument.setId(UUID.randomUUID());
            return argument;
        });

        //when
        Optional<AddressEntity> result = addressService.createAddress(dummyAddress);

        //then
        Condition<AddressEntity> equalityCondition = getEqualityCondition(dummyAddress);
        assertThat(result).isPresent().get().satisfies(equalityCondition);
        verify(addressRepository).save(any(AddressEntity.class));
    }

    @Test
    void createAddress_nullReferencePassed_IllegalArgumentExceptionIsThrown() {
        //given
        AddAddressDto dummyAddress = null;

        //when
        //then
        assertThatThrownBy(() -> addressService.createAddress(dummyAddress)).hasMessage("Address was not specified.")
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void createAddress_invalidAddressIdIsPassed_IllegalArgumentExceptionIsThrown() {
        //given
        AddAddressDto dummyAddress = null;

        //when
        //then
        assertThatThrownBy(() -> addressService.createAddress(dummyAddress)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deleteAddressById_invalidAddressIdIsPassed_IllegalArgumentExceptionIsThrown() {
        //given
        String addressId = "im-am-so-wrong";

        //when
        //then
        assertThatThrownBy(() -> addressService.deleteAddressById(addressId)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deleteAddressById_validAddressIdIsPassed_AddressInstanceIsRemoved() {
        //given
        UUID addressId = UUID.randomUUID();
        when(addressRepository.existsById(eq(addressId))).thenReturn(true);

        //when
        addressService.deleteAddressById(addressId.toString());

        //then
        verify(addressRepository).deleteById(eq(addressId));
    }

    @Test
    void deleteAddressById_addressDoesNotExistForId_deleteIsNotInvoked() {
        //given
        UUID addressId = UUID.randomUUID();
        when(addressRepository.existsById(addressId)).thenReturn(false);

        //when
        addressService.deleteAddressById(addressId.toString());

        //then
        verify(addressRepository, never()).deleteById(eq(addressId));
    }

    @Test
    void getAddressesById_addressIdExists_optionalWithEntityIsReturned() {
        //given
        UUID addressId = UUID.randomUUID();
        when(addressRepository.findById(eq(addressId))).thenReturn(Optional.of(AddressEntity.builder().id(addressId).build()));
        //when
        Optional<AddressEntity> result = addressService.getAddressesById(addressId.toString());

        //then
        assertThat(result).isNotEmpty()
                .get()
                .isInstanceOf(AddressEntity.class)
                .has(new Condition<>(entity -> entity.getId().equals(addressId), "Did not return %s", addressId));
        verify(addressRepository).findById(eq(addressId));
    }

    @Test
    void getAddressesById_addressIdDoesNotExist_emptyOptionalIsReturned() {
        //given
        UUID addressId = UUID.randomUUID();
        when(addressRepository.findById(eq(addressId))).thenReturn(Optional.empty());

        //when
        Optional<AddressEntity> result = addressService.getAddressesById(addressId.toString());

        //then
        assertThat(result).isEmpty();
        verify(addressRepository).findById(eq(addressId));
    }


    @Test
    void getAllAddresses_ifExists_allAreReturned() {
        //given
        List<AddressEntity> expectedResults = List.of(AddressEntity.builder().id(UUID.randomUUID()).build(),
                AddressEntity.builder().id(UUID.randomUUID()).build(),
                AddressEntity.builder().id(UUID.randomUUID()).build());
        when(addressRepository.findAll()).thenReturn(expectedResults);

        //when
        Iterable<AddressEntity> results = addressService.getAllAddresses();

        //then
        assertThat(results).isNotEmpty().hasSameElementsAs(expectedResults);
        verify(addressRepository).findAll();
    }

    @Test
    void getAllAddresses_thereIsNoAddress_emptyIterableIsReturned() {
        //given
        when(addressRepository.findAll()).thenReturn(List.of());

        //when
        Iterable<AddressEntity> results = addressService.getAllAddresses();

        //then
        assertThat(results).isEmpty();
        verify(addressRepository).findAll();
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