package ru.javarush.pastukhov.hibernate.model.inventory;

import jakarta.persistence.*;
import lombok.*;
import ru.javarush.pastukhov.hibernate.model.film.Film;
import ru.javarush.pastukhov.hibernate.model.staff.Store;

@Entity
@Table(name = "inventory", schema = "sakila")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "inventoryId")
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inventory_id")
    private Integer inventoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "film_id", nullable = false, referencedColumnName = "film_id")
    private Film film;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false, referencedColumnName = "store_id")
    private Store store;

    @Column(name = "last_update", nullable = false)
    private java.sql.Timestamp lastUpdate;

    @Override
    public String toString() {
        return "Inventory{" +
                "inventoryId=" + inventoryId +
                ", filmId=" + (film != null ? film.getFilmId() : null) +
                '}';
    }
}
