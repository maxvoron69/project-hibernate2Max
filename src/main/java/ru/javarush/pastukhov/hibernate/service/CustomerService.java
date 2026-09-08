package ru.javarush.pastukhov.hibernate.service;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import ru.javarush.pastukhov.hibernate.model.customer.Customer;
import ru.javarush.pastukhov.hibernate.model.geography.Address;
import ru.javarush.pastukhov.hibernate.model.actor.Actor;
import ru.javarush.pastukhov.hibernate.model.geography.City;
import ru.javarush.pastukhov.hibernate.model.geography.Country;
import ru.javarush.pastukhov.hibernate.model.film.Category;
import ru.javarush.pastukhov.hibernate.model.film.Film;
import ru.javarush.pastukhov.hibernate.model.film.FilmActor;
import ru.javarush.pastukhov.hibernate.model.film.FilmCategory;
import ru.javarush.pastukhov.hibernate.model.film.FilmText;
import ru.javarush.pastukhov.hibernate.model.film.Language;
import ru.javarush.pastukhov.hibernate.model.inventory.Inventory;
import ru.javarush.pastukhov.hibernate.model.payment.Payment;
import ru.javarush.pastukhov.hibernate.model.rental.Rental;
import ru.javarush.pastukhov.hibernate.model.staff.Staff;
import ru.javarush.pastukhov.hibernate.model.staff.Store;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class CustomerService {

    private final SessionFactory sessionFactory;

    public CustomerService() {
        Configuration configuration = new Configuration();
        configuration.configure("hibernate.cfg.xml");
        this.sessionFactory = configuration.buildSessionFactory();
    }

    /**
     * Cоздаёт покупателя со всей цепочкой зависимых сущностей.
     * Все операции в одной транзакции — если что-то упадёт, откатится всё.
     */
    public Customer createCustomerWithAddress(
            String firstName,
            String lastName,
            String email,
            String district,
            String address,
            String address2,
            String postalCode,
            String phone,
            String country,
            String city
    ) {
        Session session = sessionFactory.openSession();
        session.getTransaction().begin();
        try {
            // 1. Создаём или находим Country
            Country countryEntity = session.get(Country.class, country);
            if (countryEntity == null) {
                countryEntity = new Country();
                countryEntity.setCountry(country);
                countryEntity.setLastUpdate(new Timestamp(System.currentTimeMillis()));
                session.persist(countryEntity);
            }

            // 2. Создаём или находим City
            City cityEntity = new City();
            cityEntity.setCity(city);
            cityEntity.setCountry(countryEntity);
            cityEntity.setLastUpdate(new Timestamp(System.currentTimeMillis()));
            session.persist(cityEntity);

            // 3. Создаём Address
            Address addressEntity = new Address();
            addressEntity.setAddress(address);
            addressEntity.setAddress2(address2);
            addressEntity.setDistrict(district);
            addressEntity.setPostalCode(postalCode);
            addressEntity.setPhone(phone);
            addressEntity.setCity(cityEntity);
            addressEntity.setLastUpdate(new Timestamp(System.currentTimeMillis()));
            session.persist(addressEntity);

            // 4. Создаём Customer
            Store store = session.get(Store.class, 1);
            if (store == null) {
                throw new RuntimeException("Store с id=1 не найден");
            }

            Customer customer = new Customer();
            customer.setFirstName(firstName);
            customer.setLastName(lastName);
            customer.setEmail(email);
            customer.setAddress(addressEntity);
            customer.setStore(store);
            customer.setActive(true);
            customer.setCreateDate(new Timestamp(System.currentTimeMillis()));
            customer.setLastUpdate(new Timestamp(System.currentTimeMillis()));
            customer.setRentals(Collections.emptySet());
            customer.setPayments(Collections.emptySet());
            session.persist(customer);

            session.getTransaction().commit();

            return customer;

        } catch (Exception e) {
            if (session.getTransaction().isActive()) {
                session.getTransaction().rollback();
            }
            throw new RuntimeException("Не удалось создать покупателя", e);
        } finally {
            session.close();
        }
    }

    /**
     * Создаёт новый фильм со всеми связанными сущностями.
     * 1. Language (или находит существующий)
     * 2. Category (или находит существующую)
     * 3. Actor (или находит существующего)
     * 4. Film
     * 5. FilmText
     * 6. FilmActor (связь Film ↔ Actor)
     * 7. FilmCategory (связь Film ↔ Category)
     * 8. Inventory (добавляет в магазин)
     */
    public Film createNewFilm(
            String filmTitle,
            String filmDescription,
            Short rentalDuration,
            BigDecimal rentalRate,
            Short length,
            BigDecimal replacementCost,
            Film.FilmRating rating,
            String languageName,
            String categoryName,
            String actorFirstName,
            String actorLastName
    ) {
        Session session = sessionFactory.openSession();
        session.getTransaction().begin();
        try {
            // 1. Находим или создаём Language
            List<Language> languages = session.createQuery(
                    "SELECT l FROM Language l WHERE l.name = :name", Language.class)
                    .setParameter("name", languageName)
                    .setMaxResults(1)
                    .getResultList();
            Language language;
            if (!languages.isEmpty()) {
                language = languages.get(0);
            } else {
                language = new Language();
                language.setName(languageName);
                language.setLastUpdate(new Timestamp(System.currentTimeMillis()));
                session.persist(language);
            }

            // 2. Находим или создаём Category
            List<Category> categories = session.createQuery(
                    "SELECT c FROM Category c WHERE c.name = :name", Category.class)
                    .setParameter("name", categoryName)
                    .setMaxResults(1)
                    .getResultList();
            Category category;
            if (!categories.isEmpty()) {
                category = categories.get(0);
            } else {
                category = new Category();
                category.setName(categoryName);
                category.setLastUpdate(new Timestamp(System.currentTimeMillis()));
                session.persist(category);
            }

            // 3. Находим или создаём Actor
            List<Actor> actors = session.createQuery(
                    "SELECT a FROM Actor a WHERE a.firstName = :fn AND a.lastName = :ln", Actor.class)
                    .setParameter("fn", actorFirstName)
                    .setParameter("ln", actorLastName)
                    .setMaxResults(1)
                    .getResultList();
            Actor actor;
            if (!actors.isEmpty()) {
                actor = actors.get(0);
            } else {
                actor = new Actor();
                actor.setFirstName(actorFirstName);
                actor.setLastName(actorLastName);
                actor.setLastUpdate(new Timestamp(System.currentTimeMillis()));
                session.persist(actor);
            }

            // 4. Создаём Film
            Film film = new Film();
            film.setTitle(filmTitle);
            film.setDescription(filmDescription);
            film.setLanguage(language);
            film.setRentalDuration(rentalDuration);
            film.setRentalRate(rentalRate);
            film.setLength(length);
            film.setReplacementCost(replacementCost);
            film.setRating(rating);
            film.setLastUpdate(new Timestamp(System.currentTimeMillis()));
            session.persist(film);

            // 5. Создаём FilmText
            FilmText filmText = new FilmText();
            filmText.setFilm(film);
            filmText.setTitle(filmTitle);
            filmText.setDescription(filmDescription);
            session.persist(filmText);

            // 6. Создаём FilmActor
            FilmActor filmActor = new FilmActor();
            filmActor.setId(new FilmActor.FilmActorId(actor.getActorId(), film.getFilmId()));
            filmActor.setActor(actor);
            filmActor.setFilm(film);
            filmActor.setLastUpdate(new Timestamp(System.currentTimeMillis()));
            session.persist(filmActor);

            // 7. Создаём FilmCategory
            FilmCategory filmCategory = new FilmCategory();
            filmCategory.setId(new FilmCategory.FilmCategoryId(film.getFilmId(), category.getCategoryId()));
            filmCategory.setFilm(film);
            filmCategory.setCategory(category);
            filmCategory.setLastUpdate(new Timestamp(System.currentTimeMillis()));
            session.persist(filmCategory);

            // 8. Создаём Inventory (добавляем в магазин)
            Store store = session.get(Store.class, 1);
            if (store == null) {
                throw new RuntimeException("Магазин с id=1 не найден");
            }

            Inventory inventory = new Inventory();
            inventory.setFilm(film);
            inventory.setStore(store);
            inventory.setLastUpdate(new Timestamp(System.currentTimeMillis()));
            session.persist(inventory);

            session.getTransaction().commit();

            System.out.println("✅ Новый фильм создан: " + film.getTitle() +
                    " (ID: " + film.getFilmId() + ")");
            System.out.println("   Актёр: " + actorFirstName + " " + actorLastName);
            System.out.println("   Категория: " + categoryName);
            System.out.println("   Язык: " + languageName);
            System.out.println("   Inventory ID: " + inventory.getInventoryId());

            return film;

        } catch (Exception e) {
            if (session.getTransaction().isActive()) {
                session.getTransaction().rollback();
            }
            throw new RuntimeException("Не удалось создать фильм", e);
        } finally {
            session.close();
        }
    }

    /**
     * Создаёт аренду (Rental) и платёж (Payment) для доступного Inventory.
     * 1. Находит Store и Staff
     * 2. Находит доступный Inventory (нет активных аренд)
     * 3. Создаёт Customer если не передан
     * 4. Создаёт Rental + Payment в одной транзакции
     */
    public Rental rentFilmFilm(
            Integer customerId,
            String customerFirstName,
            String customerLastName,
            String customerEmail,
            BigDecimal rentalAmount
    ) {
        Session session = sessionFactory.openSession();
        session.getTransaction().begin();
        try {
            // 1. Находим Store (store_id = 1)
            Store store = session.get(Store.class, 1);
            if (store == null) {
                throw new RuntimeException("Магазин с id=1 не найден");
            }

            // 2. Находим Staff этого магазина
            List<Staff> staffList = session.createQuery(
                    "SELECT s FROM Staff s WHERE s.store.storeId = :storeId", Staff.class)
                    .setParameter("storeId", store.getStoreId())
                    .setMaxResults(1)
                    .getResultList();

            if (staffList.isEmpty()) {
                throw new RuntimeException("Персонал магазина не найден");
            }
            Staff staff = staffList.get(0);

            // 3. Находим доступный Inventory (нет активных аренд)
            List<Inventory> availableInventories = session.createQuery(
                    "SELECT i FROM Inventory i WHERE i.store.storeId = :storeId " +
                    "AND NOT EXISTS (SELECT r FROM Rental r WHERE r.inventory = i AND r.returnDate IS NULL)",
                    Inventory.class)
                    .setParameter("storeId", store.getStoreId())
                    .setMaxResults(1)
                    .getResultList();

            if (availableInventories.isEmpty()) {
                throw new RuntimeException("Нет доступных для аренды фильмов");
            }
            Inventory inventory = availableInventories.get(0);

            // 4. Находим или создаём Customer
            Customer customer = session.get(Customer.class, customerId);
            if (customer == null) {
                if (customerFirstName == null || customerLastName == null) {
                    throw new RuntimeException("Покупатель не найден, укажите имя");
                }
                customer = createCustomerInternal(
                        customerFirstName, customerLastName, customerEmail, staff, store,
                        session);
            }

            // 5. Создаём Rental
            Rental rental = new Rental();
            rental.setRentalDate(LocalDateTime.now());
            rental.setRentalRate(rentalAmount != null ? rentalAmount.doubleValue() : 3.99);
            rental.setInventory(inventory);
            rental.setInventoryId(inventory.getInventoryId());
            rental.setCustomer(customer);
            rental.setCustomerId(customer.getCustomerId());
            rental.setStaff(staff);
            rental.setStaffId(staff.getStaffId());
            rental.setReturnDate(null);
            rental.setLastUpdate(new Timestamp(System.currentTimeMillis()));
            session.persist(rental);

            // 6. Создаём Payment
            Payment payment = new Payment();
            payment.setCustomer(customer);
            payment.setStaff(staff);
            payment.setRental(rental);
            payment.setAmount(rentalAmount != null ? rentalAmount : new BigDecimal("3.99"));
            payment.setPaymentDate(new Timestamp(System.currentTimeMillis()));
            payment.setLastUpdate(new Timestamp(System.currentTimeMillis()));
            session.persist(payment);

            session.getTransaction().commit();

            System.out.println("✅ Аренда создана: Rental#" + rental.getRentalId() +
                    ", Payment#" + payment.getPaymentId() +
                    ", Film: " + inventory.getFilm().getTitle());

            return rental;

        } catch (Exception e) {
            if (session.getTransaction().isActive()) {
                session.getTransaction().rollback();
            }
            throw new RuntimeException("Не удалось создать аренду", e);
        } finally {
            session.close();
        }
    }

    // Внутренний метод создания Customer внутри Session
    private Customer createCustomerInternal(
            String firstName,
            String lastName,
            String email,
            Staff staff,
            Store store,
            Session session
    ) {
        Customer customer = new Customer();
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setEmail(email);
        customer.setStore(store);
        customer.setActive(true);
        customer.setCreateDate(new Timestamp(System.currentTimeMillis()));
        customer.setLastUpdate(new Timestamp(System.currentTimeMillis()));
        customer.setRentals(Collections.emptySet());
        customer.setPayments(Collections.emptySet());
        session.persist(customer);
        return customer;
    }

    /**
     * Возвращает арендованный фильм и создаёт платёж.
     * 1. Обновляет rental — ставит return_date
     * 2. Создаёт payment — закрывает транзакцию
     * Если что-то упадёт — откатится всё.
     */
    public void returnRentalFilm(Integer rentalId, BigDecimal amount) {
        Session session = sessionFactory.openSession();
        session.getTransaction().begin();
        try {
            // 1. Находим аренду
            Rental rental = session.get(Rental.class, rentalId);
            if (rental == null) {
                throw new RuntimeException("Аренда с id=" + rentalId + " не найдена");
            }

            if (rental.getReturnDate() != null) {
                throw new RuntimeException("Аренда " + rentalId + " уже возвращена");
            }

            // 2. Устанавливаем дату возврата
            rental.setReturnDate(new Timestamp(System.currentTimeMillis()));
            session.merge(rental);

            // 3. Создаём платёж
            Payment payment = new Payment();
            payment.setCustomer(rental.getCustomer());
            payment.setStaff(rental.getStaff());
            payment.setRental(rental);
            payment.setAmount(amount != null ? amount : new java.math.BigDecimal(rental.getRentalRate()));
            payment.setPaymentDate(new Timestamp(System.currentTimeMillis()));
            payment.setLastUpdate(new Timestamp(System.currentTimeMillis()));
            session.persist(payment);

            session.getTransaction().commit();

            System.out.println("Фильм возвращён. Аренда: " + rentalId +
                    ", Платёж: " + payment.getPaymentId() +
                    ", Сумма: " + payment.getAmount());

        } catch (Exception e) {
            if (session.getTransaction().isActive()) {
                session.getTransaction().rollback();
            }
            throw new RuntimeException("Не удалось вернуть аренду", e);
        } finally {
            session.close();
        }
    }

    public void close() {
        sessionFactory.close();
    }
}
