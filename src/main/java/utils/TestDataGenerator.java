package utils;

import com.github.javafaker.Faker;
import model.CourierModel;
import model.OrderModel;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class TestDataGenerator {
    private static final Faker faker = new Faker();

    public static String generateLogin() {
        return faker.name().username() + faker.number().digits(5);
    }

    public static String generatePassword() {
        return faker.internet().password(6, 10);
    }

    public static String generateFirstName() {
        return faker.name().firstName();
    }

    public static String generateLastName() {
        return faker.name().lastName();
    }

    public static String generateAddress() {
        return faker.address().fullAddress();
    }

    public static String generatePhone() {
        return faker.phoneNumber().phoneNumber();
    }

    public static String generateComment() {
        return faker.lorem().sentence();
    }

    public static String getFutureDate(int daysToAdd) {
        return LocalDate.now().plusDays(daysToAdd)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    public static CourierModel getRandomCourier() {
        return new CourierModel(
                generateLogin(),
                generatePassword(),
                generateFirstName()
        );
    }

    public static OrderModel getRandomOrder(String[] color) {
        return new OrderModel(
                generateFirstName(),
                generateLastName(),
                generateAddress(),
                faker.number().digits(2),
                generatePhone(),
                faker.number().numberBetween(1, 10),
                getFutureDate(7),
                generateComment(),
                color
        );
    }
}