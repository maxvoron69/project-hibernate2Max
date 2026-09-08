package ru.javarush.pastukhov.hibernate.model.staff;

import jakarta.persistence.*;
import lombok.*;
import ru.javarush.pastukhov.hibernate.model.geography.Address;
import ru.javarush.pastukhov.hibernate.model.payment.Payment;
import ru.javarush.pastukhov.hibernate.model.rental.Rental;

import java.math.BigDecimal;
import java.util.Set;

@Entity
@Table(name = "staff", schema = "sakila")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "staffId")
public class Staff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "staff_id")
    private Integer staffId;

    @Column(name = "first_name", nullable = false, length = 45)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 45)
    private String lastName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "address_id", nullable = false, referencedColumnName = "address_id")
    private Address address;

    @Column(name = "picture", length = -1)
    private byte[] picture;

    @Column(name = "email", length = 50)
    private String email;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false, referencedColumnName = "store_id")
    private Store store;

    @Column(name = "active", nullable = false)
    private Boolean active;

    @Column(name = "username", nullable = false, length = 16)
    private String username;

    @Column(name = "password", length = 40)
    private String password;

    @Column(name = "last_update", nullable = false)
    private java.sql.Timestamp lastUpdate;

    @OneToMany(mappedBy = "staff", fetch = FetchType.LAZY)
    private Set<Payment> payments;

    @OneToMany(mappedBy = "staff", fetch = FetchType.LAZY)
    private Set<Rental> rentals;

    @Override
    public String toString() {
        return "Staff{" +
                "staffId=" + staffId +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                '}';
    }
}
