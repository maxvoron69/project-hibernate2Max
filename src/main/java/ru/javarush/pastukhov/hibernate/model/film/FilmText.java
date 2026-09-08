package ru.javarush.pastukhov.hibernate.model.film;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "film_text", schema = "sakila")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "film")
public class FilmText {

    @Id
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "film_id", nullable = false, referencedColumnName = "film_id")
    private Film film;

    @Transient
    public Integer getFilmId() {
        return film != null ? film.getFilmId() : null;
    }

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Override
    public String toString() {
        return "FilmText{" +
                "filmId=" + (film != null ? film.getFilmId() : null) +
                ", title='" + title + '\'' +
                '}';
    }
}
