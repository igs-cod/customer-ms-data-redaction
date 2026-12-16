package br.edu.catolica.customer_ms.domain;

import br.edu.catolica.customer_ms.enums.RegistrationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.Objects;

@Entity
@Table(name = "customer")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@SQLDelete(sql = "UPDATE customer SET is_active = false where id = ?")
@SQLRestriction("is_active = true")
public class Customer extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ToString.Exclude
    @Column(name = "name", nullable = false)
    private String name;

    @ToString.Exclude
    @Column(name = "cpf", unique = true, nullable = false)
    private String cpf;

    @ToString.Exclude
    @Column(name = "email", unique = true, nullable = false)
    private String email;

    @ToString.Exclude
    @Column(name = "phone_number", unique = true, nullable = false)
    private String phoneNumber;

    @ToString.Exclude
    @OneToOne(cascade = CascadeType.ALL)
    private Address address;

    @ToString.Exclude
    @Column(name = "registration_id", unique = true)
    private String registrationId;

    @ToString.Exclude
    @Column(name = "keycloak_id", unique = true)
    private String keycloakId;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "registration_status", nullable = false)
    private RegistrationStatus registrationStatus = RegistrationStatus.ACTIVE;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Customer customer = (Customer) o;
        return Objects.equals(id, customer.id) && Objects.equals(cpf, customer.cpf);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, cpf);
    }
}
