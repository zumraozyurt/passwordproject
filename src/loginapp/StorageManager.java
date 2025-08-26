package loginapp;

public class StorageManager {
    private static final UserStorage userStorage = new UserStorage();

    public static UserStorage getUserStorage() {
        return userStorage;
    }
    //can add more data to store
}
