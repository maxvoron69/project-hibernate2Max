package ru.javarush.pastukhov.hibernate.model.film;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "film_category", schema = "sakila")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FilmCategory {

    @EmbeddedId
    private FilmCategoryId id;

    @Column(name = "last_update", nullable = false)
    private java.sql.Timestamp lastUpdate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "film_id", nullable = false, insertable = false, updatable = false)
    private Film film;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false, insertable = false, updatable = false)
    private Category category;

    @Override
    public String toString() {
        return "FilmCategory{" +
                "filmId=" + id.getFilmId() +
                ", categoryId=" + id.getCategoryId() +
                '}';
    }

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class FilmCategoryId implements java.io.Serializable {
        @Column(name = "film_id")
        private Integer filmId;

        @Column(name = "category_id")
        private Integer categoryId;
    }
}
