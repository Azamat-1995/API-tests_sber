package org.example;

import com.github.javafaker.Faker;
import lombok.Data;

@Data
public class User {

    private long id;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String phone;
    private int userStatus;

    public static User random() {
        Faker faker = new Faker();
        String suffix = String.valueOf(faker.number().numberBetween(10000, 99999));

        User user = new User();
        user.setId(faker.number().numberBetween(1, 100000));
        user.setUsername("azamat" + suffix);
        user.setFirstName("azamat" + suffix);
        user.setLastName("azamat" + suffix);
        user.setEmail("azamat" + suffix + "@mail.ru");
        user.setPassword("azamat" + suffix);
        user.setPhone("+7999" + faker.number().digits(7));
        user.setUserStatus(0);
        return user;
    }
}
