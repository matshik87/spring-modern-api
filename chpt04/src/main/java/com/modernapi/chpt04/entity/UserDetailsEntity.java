package com.modernapi.chpt04.entity;

import com.modernapi.model.dto.CustomerInfoDto;
import com.modernapi.model.dto.UserDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static java.util.Objects.isNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "user_detail", schema = "ecomm")
public class UserDetailsEntity implements Serializable {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Type(type = "uuid-char")
    @Column(name = "id")
    private UUID id;
    @NotBlank(message = "{user.name.not-blank}")
    @Column(name = "username")
    private String username;
    @NotBlank(message = "{user.password.not-blank}")
    @Column(name = "password")
    private String password;
    @NotBlank(message = "{user.first_name.not-blank}")
    @Column(name = "first_name")
    private String firstName;
    @NotBlank(message = "{user.last_name.not-blank}")
    @Column(name = "last_name")
    private String lastName;
    @Email
    @Column(name = "email")
    private String email;
    @NotBlank(message = "{user.phone.not-blank}")
    @Column(name = "phone")
    private String phone;
    @NotBlank(message = "{user.status.not-blank}")
    @Column(name = "user_status")
    private String status;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinTable(schema = "ecomm", name = "user_address", joinColumns = {@JoinColumn(name = "user_id")},
            inverseJoinColumns = {@JoinColumn(name = "address_id")})
    @Builder.Default
    private List<AddressEntity> addresses = new ArrayList<>();
    @OneToOne(mappedBy = "user", orphanRemoval = true, fetch = FetchType.LAZY)
    private CardEntity card;
    @OneToMany(mappedBy = "customer", orphanRemoval = true)
    private List<OrderEntity> orders;
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "user", fetch = FetchType.LAZY)
    private CartEntity cart;

    public UserDto toDto() {
        return UserDto.builder()
                .id(isNull(id) ? null : id.toString())
                .username(username)
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .phone(phone)
                .userStatus(status)
                .build();
    }

    public static UserDetailsEntity toEntity(UserDto userDto) {
        return UserDetailsEntity.builder()
                .id(isNull(userDto.getId()) ? null : UUID.fromString(userDto.getId()))
                .username(userDto.getUsername())
                .firstName(userDto.getFirstName())
                .password(userDto.getPassword())
                .lastName(userDto.getLastName())
                .email(userDto.getEmail())
                .phone(userDto.getPhone())
                .status(userDto.getUserStatus())
                .build();
    }

    public CustomerInfoDto toCustomerInfo() {
        return CustomerInfoDto.builder()
                .firstName(firstName)
                .lastName(lastName)
                .build();
    }
}
