package npc.service;

import npc.model.User;
import npc.store.CsvUserStore;

public class AppService {

    private final CsvUserStore userStore;
    private User currentUser;

    public AppService(CsvUserStore userStore) {
        this.userStore = userStore;
    }

    public boolean login(String username, String password) {
        User u = userStore.findUser(username);
        if (u == null) return false;
        if (!u.getPassword().equals(password)) return false;

        currentUser = u;
        return true;
    }

    public boolean register(String username, String password, String email) {
        boolean ok = userStore.addUser(username, password, email);
        if (ok) {
            currentUser = userStore.findUser(username); // авто-вход
        }
        return ok;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }
}
