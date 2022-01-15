package com.modernapi.chpt04.entity;

import com.modernapi.model.dto.CardDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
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
@Table(name = "card", schema = "ecomm")
public class CardEntity implements Serializable {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Type(type = "uuid-char")
    @Column(name = "id")
    private UUID id;
    @NotBlank
    @Column(name = "number")
    private String number;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserDetailsEntity user;
    @NotBlank
    @Column(name = "last_name")
    private String lastName;
    @Column(name = "expires")
    private String expires;
    @NotBlank
    @Column(name = "cvv")
    private String cvv;
    @Builder.Default
    @OneToMany(mappedBy = "card", orphanRemoval = true)
    private List<OrderEntity> orders = new ArrayList<>();

    public static CardEntity toEntity(CardDto cardDto) {
        return CardEntity.builder()
                .number(cardDto.getCardNumber())
                .expires(cardDto.getExpires())
                .cvv(cardDto.getCcv())
                .build();
    }
}
