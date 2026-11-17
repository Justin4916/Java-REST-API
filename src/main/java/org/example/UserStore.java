package org.example;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Map;
import java.util.List;

public class UserStore {

    private static final Map<Integer, User> users =
            new ConcurrentHashMap<>();

    private static final AtomicInteger nextId =
            new AtomicInteger(1);

    public static User create(User user) {

        int id = nextId.getAndIncrement();

        user.setId(id);

        users.put(id, user);

        return user;
    }

    public static User get(int id) {
        return users.get(id);
    }

    public static List<User> getAll() {
        return List.copyOf(users.values());
    }

    public static User update(int id, User updatedUser) {

        if (!users.containsKey(id)) {
            return null;
        }

        updatedUser.setId(id);

        users.put(id, updatedUser);

        return updatedUser;
    }

    public static User delete(int id) {
        return users.remove(id);
    }
}