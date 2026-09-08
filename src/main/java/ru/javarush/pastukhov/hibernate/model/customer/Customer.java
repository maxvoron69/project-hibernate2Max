package ru.javarush.pastukhov.hibernate.model.customer;

import jakarta.persistence.*;
import lombok.*;
import ru.javarush.pastukhov.hibernate.model.geography.Address;
import ru.javarush.pastukhov.hibernate.model.payment.Payment;
import ru.javarush.pastukhov.hibernate.model.rental.Rental;
import ru.javarush.pastukhov.hibernate.model.staff.Store;

import java.util.Set;

@Entity
@Table(name = "customer", schema = "sakila")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "customerId")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private Integer customerId;

    @Column(name = "first_name", nullable = false, length = 45)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 45)
    private String lastName;

    @Column(name = "email", length = 50)
    private String email;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "address_id", nullable = false, referencedColumnName = "address_id")
    private Address address;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false, referencedColumnName = "store_id")
    private Store store;

    @Column(name = "active", nullable = false)
    private Boolean active;

    @Column(name = "create_date", nullable = false)
    private java.sql.Timestamp createDate;

    @Column(name = "last_update", nullable = false)
    private java.sql.Timestamp lastUpdate;

    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    private Set<Rental> rentals;

    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    private Set<Payment> payments;

    @Override
    public String toString() {
        return "Customer{" +
                "customerId=" + customerId +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                '}';
    }
}
