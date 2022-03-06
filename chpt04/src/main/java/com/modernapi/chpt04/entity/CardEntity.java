package com.modernapi.chpt04.entity;

import com.modernapi.model.dto.CardDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "card", schema = "ecomm", uniqueConstraints = {@UniqueConstraint(columnNames = {"user_id"})})
public class CardEntity implements Serializable {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Type(type = "uuid-char")
    @Column(name = "id")
    private UUID id;
    @NotBlank(message = "{card.number.not-blank}")
    @Column(name = "number")
    private String number;
    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private UserDetailsEntity user;
    @Column(name = "expires")
    private String expires;
    @NotBlank(message = "{card.cvv.not-blank}")
    @Column(name = "cvv")
    private String cvv;
    @Builder.Default
    @OneToMany(mappedBy = "card", orphanRemoval = true)
    private List<OrderEntity> orders = new ArrayList<>();

    public static CardEntity toEntity(CardDto cardDto) {
        return CardEntity.builder()
                .id(StringUtils.isBlank(cardDto.getId()) ? null : UUID.fromString(cardDto.getId()))
                .number(cardDto.getCardNumber())
                .expires(cardDto.getExpires())
                .cvv(cardDto.getCcv())
                .build();
    }

    public static CardEntity toEntity(CardDto cardDto, UserDetailsEntity userDetailsEntity) {
        return CardEntity.builder()
                .id(StringUtils.isBlank(cardDto.getId()) ? null : UUID.fromString(cardDto.getId()))
                .number(cardDto.getCardNumber())
                .expires(cardDto.getExpires())
                .cvv(cardDto.getCcv())
                .user(userDetailsEntity)
                .build();
    }

    public CardDto toDto() {
        return CardDto.builder()
                .id(id.toString())
                .userId(id.toString())
                .cardNumber(number)
                .ccv(cvv)
                .expires(expires)
                .build();
    }
}
