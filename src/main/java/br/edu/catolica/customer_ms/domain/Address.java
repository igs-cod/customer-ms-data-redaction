package br.edu.catolica.customer_ms.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "address")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@EqualsAndHashCode(callSuper = false)
@SQLDelete(sql = "UPDATE address SET is_active = false where id = ?")
@SQLRestriction("is_active = true")
public class Address extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ToString.Exclude
    @Column(name = "street", nullable = false)
    private String street;

    @ToString.Exclude
    @Column(name = "number", nullable = false)
    private String number;

    @ToString.Exclude
    @Column(name = "district", nullable = false)
    private String district;

    @ToString.Exclude
    @Column(name = "city", nullable = false)
    private String city;
}
