package ru.javarush.pastukhov.hibernate;

import ru.javarush.pastukhov.hibernate.model.customer.Customer;
import ru.javarush.pastukhov.hibernate.model.film.Film;
import ru.javarush.pastukhov.hibernate.model.rental.Rental;
import ru.javarush.pastukhov.hibernate.service.CustomerService;

public class App {
    public static void main(String[] args) {
        CustomerService customerService = new CustomerService();

        // Пример 1: Создание покупателя
        System.out.println("=== Пример 1: Создание покупателя ===");
        try {
            Customer customer = customerService.createCustomerWithAddress(
                    "John",
                    "Doe",
                    "john.doe@example.com",
                    "Texas",
                    "123 Main Street",
                    "Apt 4B",
                    "75001",
                    "+1-555-123-4567",
                    "United States",
                    "Dallas"
            );
            System.out.println("✅ Покупатель создан: " + customer);
        } catch (Exception e) {
            System.err.println("Ошибка создания покупателя: " + e.getMessage());
        }

        // Пример 2: Возврат арендованного фильма
        System.out.println("\n=== Пример 2: Возврат арендованного фильма ===");
        try {
            System.out.println("Возврат фильма (rental_id = 1, payment = 19.99)...");
            customerService.returnRentalFilm(1, new java.math.BigDecimal("19.99"));
        } catch (Exception e) {
            System.err.println("Ошибка возврата: " + e.getMessage());
        }

        // Пример 3: Аренда фильма
        System.out.println("\n=== Пример 3: Аренда фильма ===");
        try {
            System.out.println("Аренда фильма (customer_id = 1, payment = 3.99)...");
            Rental rental = customerService.rentFilmFilm(
                    null,  // null = создать нового покупателя
                    "Alice",
                    "Smith",
                    "alice.smith@example.com",
                    new java.math.BigDecimal("3.99")
            );
            System.out.println("✅ Аренда создана: " + rental);
        } catch (Exception e) {
            System.err.println("Ошибка аренды: " + e.getMessage());
        }

        // Пример 4: Создание нового фильма
        System.out.println("\n=== Пример 4: Создание нового фильма ===");
        try {
            Film film = customerService.createNewFilm(
                    "The Matrix",
                    "A computer hacker learns about the true nature of reality.",
                    (short) 3,
                    new java.math.BigDecimal("3.99"),
                    (short) 136,
                    new java.math.BigDecimal("29.99"),
                    Film.FilmRating.R,
                    "English",
                    "Sci-Fi",
                    "Keanu",
                    "Reeves"
            );
            System.out.println("✅ Фильм создан");
        } catch (Exception e) {
            System.err.println("Ошибка создания фильма: " + e.getMessage());
        }

        customerService.close();
    }
}
