package ru.javarush.pastukhov.hibernate.model.staff;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Table(name = "store", schema = "sakila")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "storeId")
public class Store {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "store_id")
    private Integer storeId;

    @Column(name = "manager_staff_id", nullable = false)
    private Integer managerStaffId;

    @Column(name = "last_update", nullable = false)
    private java.sql.Timestamp lastUpdate;

    @OneToMany(mappedBy = "store", fetch = FetchType.LAZY)
    private Set<Staff> staffList;

    @OneToMany(mappedBy = "store", fetch = FetchType.LAZY)
    private Set<ru.javarush.pastukhov.hibernate.model.customer.Customer> customers;

    @OneToMany(mappedBy = "store", fetch = FetchType.LAZY)
    private Set<ru.javarush.pastukhov.hibernate.model.inventory.Inventory> inventories;

    @Override
    public String toString() {
        return "Store{" +
                "storeId=" + storeId +
                '}';
    }
}
