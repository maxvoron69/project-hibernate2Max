package ru.javarush.pastukhov.hibernate.model.payment;

import jakarta.persistence.*;
import lombok.*;
import ru.javarush.pastukhov.hibernate.model.customer.Customer;
import ru.javarush.pastukhov.hibernate.model.rental.Rental;
import ru.javarush.pastukhov.hibernate.model.staff.Staff;

import java.math.BigDecimal;

@Entity
@Table(name = "payment", schema = "sakila")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "paymentId")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Integer paymentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false, referencedColumnName = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id", nullable = false, referencedColumnName = "staff_id")
    private Staff staff;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rental_id", referencedColumnName = "rental_id")
    private Rental rental;

    @Column(name = "amount", nullable = false, precision = 5, scale = 2)
    private BigDecimal amount;

    @Column(name = "payment_date", nullable = false)
    private java.sql.Timestamp paymentDate;

    @Column(name = "last_update", nullable = false)
    private java.sql.Timestamp lastUpdate;

    @Override
    public String toString() {
        return "Payment{" +
                "paymentId=" + paymentId +
                ", amount=" + amount +
                '}';
    }
}
