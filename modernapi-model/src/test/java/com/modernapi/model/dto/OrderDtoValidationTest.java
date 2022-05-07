package com.modernapi.model.dto;

import com.modernapi.model.dto.groups.DependencyCheck;
import org.junit.jupiter.api.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class OrderDtoValidationTest {

    public static final String CUSTOMER_ID = UUID.randomUUID().toString();
    public static final String ADDRESS_ID = UUID.randomUUID().toString();
    public static final String CARD_ID = UUID.randomUUID().toString();
    public static final String ITEM_ID = UUID.randomUUID().toString();
    public static final String CUSTOMER_ID_REQUIRED_MSG = "Customer id must be provided";
    public static final String ITEMS_REQUIRED_MSG = "At least a single item must be defined";
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validation_onValidDto_validationPasses() {
        //given
        OrderDto orderDto = getValidOrder();

        //when
        Set<ConstraintViolation<OrderDto>> violations = validator.validate(orderDto);

        //then
        assertThat(violations)
                .isEmpty();
    }

    @Test
    void validation_onMissingCustomerId_violationIsRaised() {
        //given
        OrderDto orderDto = getValidOrder();
        orderDto.setCustomerId(null);

        //when
        Set<ConstraintViolation<OrderDto>> violations = validator.validate(orderDto);

        //then
        assertThat(violations)
                .isNotEmpty()
                .extracting(ConstraintViolation::getMessage)
                .asList()
                .contains(CUSTOMER_ID_REQUIRED_MSG);
    }

    @Test
    void validation_onBlankCustomerId_violationIsRaised() {
        //given
        OrderDto orderDto = getValidOrder();
        orderDto.setCustomerId("");

        //when
        Set<ConstraintViolation<OrderDto>> violations = validator.validate(orderDto);

        //then
        assertThat(violations)
                .isNotEmpty()
                .extracting(ConstraintViolation::getMessage)
                .asList()
                .contains(CUSTOMER_ID_REQUIRED_MSG);
    }

    @Test
    void validation_onNoItems_violationIsRaised() {
        //given
        OrderDto orderDto = getValidOrder();
        orderDto.setItems(List.of());

        //when
        Set<ConstraintViolation<OrderDto>> violations = validator.validate(orderDto);

        //then
        assertThat(violations)
                .isNotEmpty()
                .extracting(ConstraintViolation::getMessage)
                .asList()
                .contains(ITEMS_REQUIRED_MSG);
    }

    @Test
    void validation_onNoAddress_violationIsRaised() {
        //given
        OrderDto orderDto = getValidOrder();
        orderDto.setAddress(null);

        //when
        Set<ConstraintViolation<OrderDto>> violations = validator.validate(orderDto);

        //then
        assertThat(violations)
                .isNotEmpty()
                .extracting(ConstraintViolation::getMessage)
                .asList()
                .contains("Order Address must be provided");
    }

    @Test
    void validation_onNoCard_violationIsRaised() {
        //given
        OrderDto orderDto = getValidOrder();
        orderDto.setCard(null);

        //when
        Set<ConstraintViolation<OrderDto>> violations = validator.validate(orderDto);

        //then
        assertThat(violations)
                .isNotEmpty()
                .extracting(ConstraintViolation::getMessage)
                .asList()
                .contains("Card Details must be provided");
    }

    @Test
    void validation_onInvalidCustomerId_violationIsRaised() {
        //given
        OrderDto orderDto = getValidOrder();
        orderDto.setCustomerId("invalid-id");
        //when
        Set<ConstraintViolation<OrderDto>> violations = validator.validate(orderDto, DependencyCheck.class);

        //then
        assertThat(violations)
                .isNotEmpty()
                .extracting(ConstraintViolation::getMessage)
                .asList()
                .contains("Identifier is not valid UUID resource for 'user'");
    }

    @Test
    void validation_onInvalidCardId_violationIsRaised() {
        //given
        OrderDto orderDto = getValidOrder();
        orderDto.getCard().setId("invalid-id");
        //when
        Set<ConstraintViolation<OrderDto>> violations = validator.validate(orderDto, DependencyCheck.class);

        //then
        assertThat(violations)
                .isNotEmpty()
                .extracting(ConstraintViolation::getMessage)
                .asList()
                .contains("Identifier is not valid UUID resource for 'card'");
    }

    @Test
    void validation_onMissingCardId_violationIsRaised() {
        //given
        OrderDto orderDto = getValidOrder();
        orderDto.getCard().setId(null);
        //when
        Set<ConstraintViolation<OrderDto>> violations = validator.validate(orderDto, DependencyCheck.class);

        //then
        assertThat(violations)
                .isNotEmpty()
                .extracting(ConstraintViolation::getMessage)
                .asList()
                .contains("'card' identifier must be provided");


    }

    @Test
    void validation_onInvalidAddressId_violationIsRaised() {

        //given
        OrderDto orderDto = getValidOrder();
        orderDto.getAddress().setId("invalid-id");
        //when
        Set<ConstraintViolation<OrderDto>> violations = validator.validate(orderDto, DependencyCheck.class);

        //then
        assertThat(violations)
                .isNotEmpty()
                .extracting(ConstraintViolation::getMessage)
                .asList()
                .contains("Identifier is not valid UUID resource for 'address'");
    }

    @Test
    void validation_onMissingAddressId_violationIsRaised() {
        //given
        OrderDto orderDto = getValidOrder();
        orderDto.getAddress().setId(null);
        //when
        Set<ConstraintViolation<OrderDto>> violations = validator.validate(orderDto, DependencyCheck.class);

        //then
        assertThat(violations)
                .isNotEmpty()
                .extracting(ConstraintViolation::getMessage)
                .asList()
                .contains("'address' identifier must be provided");
    }

    OrderDto getValidOrder() {
        return OrderDto.builder()
                .customerId(CUSTOMER_ID)
                .items(List.of(ItemDto.builder().id(ITEM_ID).quantity(1).unitPrice(12d).build()))
                .address(AddressDto.builder().id(ADDRESS_ID).city("city").country("country").pinCode("123").number("1").state("state")
                        .residency("residence").userId(CUSTOMER_ID).build())
                .card(CardDto.builder().cardNumber(CARD_ID).ccv("111").expires("tomorrow").userId(CUSTOMER_ID).build())
                .build();
    }
}