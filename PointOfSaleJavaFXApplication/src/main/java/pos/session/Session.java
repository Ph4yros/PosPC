package pos.session;

import pos.model.User;

public class Session {
    private static Session instance;
    private User currentUser;

    private Session() {}

    public static Session getInstance() {
        if (instance == null) {
            instance = new Session();
        }
        return instance;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public int getUserId() {
        if (currentUser != null) {
            return currentUser.getId();
        }
        return -1;
    }

    public void clear() {
        currentUser = null;
    }
}
