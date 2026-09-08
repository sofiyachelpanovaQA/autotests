package api.generators;

import api.models.UserRole;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Supplier;

public class RandomModelGenerator {

    private static final Map<String, Supplier<?>> GENERATORS = Map.of(
            "username", RandomData::getUsername,
            "password", RandomData::getPassword,
            "role", () -> UserRole.USER.toString(),
            "balance", RandomData::getBalance,
            "amount", RandomData::getAmount,
            "name", RandomData::getName
    );

    public static <T> T generate(Class<T> clazz) {

        try {

            T instance = clazz.getDeclaredConstructor().newInstance();

            for (Field field : clazz.getDeclaredFields()) {

                field.setAccessible(true);

                Supplier<?> generator = GENERATORS.get(field.getName());

                if (generator != null) {
                    field.set(instance, generator.get());
                }
            }

            return instance;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}