import java.util.ArrayList;
import java.util.List;

public class User {

    private String email;
    private String password;
    private List<Game> games;
    private int points;
    private List<Integer> gameIds;

    // Constructor implicit
    public User() {
        this("", "", 0, null);
    }

    // Constructor simplu
    public User(String email, String password) {
        this(email, password, 0, null);
    }

    // Constructor complet
    public User(String email, String password, int points, List<Integer> gameIds) {
        this.email = email != null ? email : "";
        this.password = password != null ? password : "";
        this.points = points;
        this.games = new ArrayList<>();
        this.gameIds = gameIds != null ? new ArrayList<>(gameIds) : new ArrayList<>();
    }

    public User(String email) {
        this(email, "", 0, null);
    }

    public User(String password, boolean isPasswordOnly) {
        this("", password != null ? password : "", 0, null);
    }

    public User(int points) {
        this("", "", points, null);
    }

    public void addGame(Game game) {
        if (game == null) return;

        if (game.getId() < 0) return;

        boolean exists = false;
        for (Game g : games) {
            if (g != null && g.getId() == game.getId()) {
                exists = true;
                break;
            }
        }

        if (!exists) {
            games.add(game);
            if (gameIds == null) {
                gameIds = new ArrayList<>();
            }
            if (!gameIds.contains(game.getId())) {
                gameIds.add(game.getId());
            }
        }
    }

    public void removeGame(Game game) {
        if (game == null || gameIds == null) return;

        int indexToRemove = -1;
        for (int i = 0; i < games.size(); i++) {
            Game g = games.get(i);
            if (g != null && g.getId() == game.getId()) {
                indexToRemove = i;
                break;
            }
        }

        if (indexToRemove != -1) {
            games.remove(indexToRemove);
            Integer idObj = Integer.valueOf(game.getId());
            if (gameIds.contains(idObj)) {
                gameIds.remove(idObj);
            }
        }
    }

    public List<Game> getActiveGames() {
        return new ArrayList<>(games != null ? games : new ArrayList<>());
    }

    public void setGames(List<Game> games) {
        if (games == null) {
            this.games = new ArrayList<>();
        } else {
            this.games = new ArrayList<>(games);
        }

        // Reset gameIds
        this.gameIds.clear();
        for (Game g : this.games) {
            if (g != null) {
                this.gameIds.add(g.getId());
            }
        }
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public void updatePoints(int delta) {
        this.points += delta;
    }

    public String getEmail() {
        return email != null ? email : "";
    }

    public void setEmail(String email) {
        this.email = email != null ? email : "";
    }

    public String getPassword() {
        return password != null ? password : "";
    }

    public void setPassword(String password) {
        this.password = password != null ? password : "";
    }

    public boolean checkPassword(String password) {
        if (this.password == null) return password == null;
        return this.password.equals(password);
    }

    public List<Integer> getGameIds() {
        return new ArrayList<>(gameIds != null ? gameIds : new ArrayList<>());
    }

    public void setGameIds(List<Integer> gameIds) {
        this.gameIds = gameIds != null ? new ArrayList<>(gameIds) : new ArrayList<>();
    }

    @Override
    public String toString() {
        return String.format("User[email='%s', points=%d, games=%d]",
                getEmail(), points, games != null ? games.size() : 0);
    }
}
