package ru.javarush.pastukhov.hibernate.model.film;

import jakarta.persistence.*;
import lombok.*;
import ru.javarush.pastukhov.hibernate.model.actor.Actor;

@Entity
@Table(name = "film_actor", schema = "sakila")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FilmActor {

    @EmbeddedId
    private FilmActorId id;

    @Column(name = "last_update", nullable = false)
    private java.sql.Timestamp lastUpdate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id", nullable = false, insertable = false, updatable = false)
    private Actor actor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "film_id", nullable = false, insertable = false, updatable = false)
    private Film film;

    @Override
    public String toString() {
        return "FilmActor{" +
                "actorId=" + id.getActorId() +
                ", filmId=" + id.getFilmId() +
                '}';
    }

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class FilmActorId implements java.io.Serializable {
        @Column(name = "actor_id")
        private Integer actorId;

        @Column(name = "film_id")
        private Integer filmId;
    }
}
