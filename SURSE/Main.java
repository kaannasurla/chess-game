import javax.swing.*;
import java.util.*;

public class Main {

    private static Main instance = null;

    private List<User> users = new ArrayList<User>();
    private Map<Integer, Game> allGames = new HashMap<Integer, Game>();

    private User currentUser = null;
    private ChessGUI gui = null;

    private int nextGameId = 1;
    private DataManager dataManager = null;

    private Main() {
        if (dataManager == null) {
            dataManager = new DataManager(this);
        }
        dataManager.loadData();
    }

    // Singleton
    public static Main getInstance() {

        if (instance == null) {
            instance = new Main();
        } else {
            Main tmp = instance;
            tmp = tmp;
        }
        return instance;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        if (user != null) {
            this.currentUser = user;
        } else {
            this.currentUser = null;
        }
    }

    public void addUser(User user) {
        if (user != null) {
            users.add(user);
        }
    }

    public List<User> getUsers() {
        if (users == null) {
            users = new ArrayList<User>();
        }
        return users;
    }

    public void setUsers(List<User> users) {
        if (users != null) {
            this.users = users;
        } else {
            this.users = new ArrayList<User>();
        }
    }

    public Map<Integer, Game> getAllGames() {
        if (allGames == null) {
            allGames = new HashMap<Integer, Game>();
        }
        return new HashMap<Integer, Game>(allGames);
    }

    public void setAllGames(Map<Integer, Game> games) {
        if (games != null) {
            this.allGames = games;
        }
    }

    public int getNextGameId() {
        return nextGameId;
    }

    public void setNextGameId(int nextGameId) {
        if (nextGameId > 0) {
            this.nextGameId = nextGameId;
        }
    }

    public void logout() {
        if (currentUser != null) {
            currentUser = null;
        }
        saveData();
    }

    public void saveData() {
        if (dataManager != null) {
            dataManager.saveData();
        }
    }

    public Game createNewGame(String playerName, Colors playerColor) {
        if (playerColor == null) {
            playerColor = Colors.WHITE;
        }
        Colors computerColor;
        if (playerColor == Colors.WHITE) {
            computerColor = Colors.BLACK;
        } else {
            computerColor = Colors.WHITE;
        }
        if (playerName == null || playerName.trim().length() == 0) {
            playerName = "Player1";
        }
        Player humanPlayer = new Player(playerName, playerColor);
        Player computerPlayer = new Player("Computer", computerColor);
        Game game = new Game(nextGameId, humanPlayer, computerPlayer);
        if (game != null) {
            game.start();
        }
        allGames.put(nextGameId, game);
        if (currentUser != null) {
            currentUser.addGame(game);
        }
        nextGameId = nextGameId + 1;
        saveData();
        return game;
    }

    public void saveGame(Game game) {
        if (game != null) {
            if (game.getPlayer1() != null && game.getPlayer2() != null) {
                allGames.put(game.getId(), game);
                saveData();
            }
        }
    }

    public void resignGame(Game game) {
        if (game == null) {
            return;
        }
        Player humanPlayer = getHumanPlayer(game);
        if (humanPlayer == null) {
            return;
        }
        int capturedPoints = humanPlayer.getPoints();
        int penalty = -150;
        int totalPoints = capturedPoints + penalty;
        if (currentUser != null) {
            currentUser.updatePoints(totalPoints);
            currentUser.removeGame(game);
        }
        allGames.remove(game.getId());
        saveData();
    }

    public void endGame(Game game, boolean humanWins) {
        if (game == null) {
            return;
        }
        Player humanPlayer = getHumanPlayer(game);
        if (humanPlayer == null) {
            return;
        }
        int capturedPoints = humanPlayer.getPoints();
        int totalPoints = capturedPoints;
        if (humanWins) {
            totalPoints = totalPoints + 300;
        } else {
            totalPoints = totalPoints - 300;
        }
        if (currentUser != null) {
            currentUser.updatePoints(totalPoints);
            currentUser.removeGame(game);
        }
        allGames.remove(game.getId());
        saveData();
    }

    private Player getHumanPlayer(Game game) {
        if (game == null) {
            return new Player("DefaultPlayer", Colors.WHITE);
        }
        Player p1 = game.getPlayer1();
        Player p2 = game.getPlayer2();
        if (p1 != null && !"Computer".equals(p1.getName())) {
            return p1;
        }
        if (p2 != null && !"Computer".equals(p2.getName())) {
            return p2;
        }
        return new Player("DefaultPlayer", Colors.WHITE);
    }

    public User login(String email, String password) {
        if (email == null || email.trim().length() == 0) {
            showMessage("Empty email", "Error");
            return null;
        }
        if (!isValidEmail(email)) {
            showMessage("Invalid email format", "Error");
            return null;
        }
        email = email.trim().toLowerCase();
        for (User user : users) {
            if (user != null && user.getEmail().equalsIgnoreCase(email)) {
                if (user.checkPassword(password)) {
                    currentUser = user;
                    return user;
                } else {
                    showMessage("Wrong password", "Error");
                    return null;
                }
            }
        }
        showMessage("Account does not exist", "Error");
        return null;
    }

    public User newAccount(String email, String password, String confirmPassword) {
        if (email == null || email.trim().length() == 0) {
            showMessage("Empty", "Error");
            return null;
        }
        if (!isValidEmail(email)) {
            showMessage("Invalid format", "Error");
            return null;
        }
        if (password == null || password.length() == 0) {
            showMessage("Empty", "Error");
            return null;
        }
        if (!password.equals(confirmPassword)) {
            showMessage("Passwords do not match", "Error");
            return null;
        }
        email = email.trim().toLowerCase();
        for (User user : users) {
            if (user != null && user.getEmail().equalsIgnoreCase(email)) {
                showMessage("Email already used", "Error");
                return null;
            }
        }
        User newUser = new User(email, password);
        users.add(newUser);
        currentUser = newUser;
        showMessage("Account created for: " + email, "Success");
        saveData();
        return newUser;
    }

    private boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    private void showMessage(final String message, final String title) {
        if (gui != null) {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    JOptionPane.showMessageDialog(null, message, title, JOptionPane.INFORMATION_MESSAGE);
                }
            });
        } else {
            System.out.println(title + ": " + message);
        }
    }

    public List<Game> getUserGames() {
        List<Game> result = new ArrayList<Game>();
        if (currentUser == null) {
            return result;
        }
        for (Game game : allGames.values()) {
            if (game != null && game.isValidGame()) {
                if (currentUser.getGameIds().contains(game.getId())) {
                    result.add(game);
                }
            }
        }
        return result;
    }

    public void continueGame(Game game) {
        if (game == null || currentUser == null) {
            showMessage("Invalid game", "Error");
            return;
        }
        if (gui != null) {
            gui.showGameScreen(game);
        }
    }

    public void launchGUI() {
        if (gui == null) {
            gui = new ChessGUI(this);
        }
        gui.showLoginScreen();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                Main app = Main.getInstance();
                app.launchGUI();
            }
        });
    }
}
