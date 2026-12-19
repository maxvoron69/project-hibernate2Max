# project-hibernate2Max

Учебный проект по Hibernate: объектная модель базы данных видеопроката (MySQL).

## Возможности

- сущности из БД проката: `Film`, `FilmText`, `Language`, `Actor`, `FilmActor`, `Category`, `FilmCategory`, `Customer`, `Address`, `City`, `Country`, `Inventory`, `Rental`, `Payment`, `Staff`
- связи между сущностями (many-to-one / one-to-many и т.д.)
- `App` демонстрирует работу с сессиями Hibernate: чтение, обновление и создание данных
- юнит-тесты на JUnit 5 (с H2)

## Стек

- Java, Maven
- Hibernate (jakarta.persistence), MySQL, H2 (тесты), Lombok

## Запуск

Открыть проект в IntelliJ IDEA, настроить подключение к MySQL, запустить `ru.javarush.pastukhov.hibernate.App`.
