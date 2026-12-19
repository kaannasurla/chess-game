import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class DataManager {

    private Main mainApp = null;

    private static final String ACCOUNTS_FILE = "accounts.json";
    private static final String GAMES_FILE = "games.json";

    public DataManager(Main mainApp) {

        if (mainApp != null) {
            this.mainApp = mainApp;
        } else {
            this.mainApp = null;
        }
    }

    public void loadData() {
        try {
            if (Files.exists(Paths.get(ACCOUNTS_FILE))) {
                List<User> loadedUsers = JsonReaderUtil.readUsers(Paths.get(ACCOUNTS_FILE));
                if (loadedUsers != null && mainApp != null) {
                    List<User> users = mainApp.getUsers();
                    if (users != null) {
                        users.clear();
                        users.addAll(loadedUsers);
                    }
                }
            }

            if (Files.exists(Paths.get(GAMES_FILE))) {
                Map<Long, Game> gamesMap =
                        JsonReaderUtil.readGamesAsMap(Paths.get(GAMES_FILE));
                Map<Integer, Game> validGames = new HashMap<Integer, Game>();
                int nextGameId = 1;
                if (gamesMap != null) {
                    for (Map.Entry<Long, Game> entry : gamesMap.entrySet()) {
                        Long key = entry.getKey();
                        Game game = entry.getValue();
                        if (key != null) {
                            int gameId = key.intValue();
                            if (game != null &&
                                    game.getPlayer1() != null &&
                                    game.getPlayer2() != null) {
                                validGames.put(gameId, game);
                                if (gameId >= nextGameId) {
                                    nextGameId = gameId + 1;
                                }
                            } else {
                                System.out.println(
                                        "Skipping invalid game with null players: ID=" + gameId);
                            }
                        }
                    }
                }

                if (mainApp != null) {
                    mainApp.setAllGames(validGames);
                    mainApp.setNextGameId(nextGameId);
                }

                // Re-attach games to users
                if (mainApp != null && mainApp.getUsers() != null) {

                    for (User user : mainApp.getUsers()) {

                        if (user == null) {
                            continue;
                        }

                        List<Game> userGames = new ArrayList<Game>();

                        for (Integer gameId : user.getGameIds()) {

                            if (gameId != null && validGames.containsKey(gameId)) {
                                Game g = validGames.get(gameId);
                                if (g != null) {
                                    userGames.add(g);
                                }
                            }
                        }

                        user.setGames(userGames);
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Load error: " + e.getMessage());
        }
    }

    public void saveData() {

        try {
            saveValidGames();
            saveUser();
        } catch (Exception e) {
            System.out.println("Save error: " + e.getMessage());
        }
    }

    private void saveValidGames() {

        try {
            org.json.simple.JSONArray gamesArray = new org.json.simple.JSONArray();
            Map<Integer, Game> allGames = null;
            if (mainApp != null) {
                allGames = mainApp.getAllGames();
            }
            if (allGames != null && !allGames.isEmpty()) {
                for (Map.Entry<Integer, Game> entry : allGames.entrySet()) {
                    if (entry == null) {
                        continue;
                    }
                    Integer gameId = entry.getKey();
                    Game game = entry.getValue();
                    if (game == null || game.getPlayer1() == null || game.getPlayer2() == null) {
                        System.out.println("Skipping invalid game during save");
                        continue;
                    }
                    org.json.simple.JSONObject gameObj = new org.json.simple.JSONObject();
                    gameObj.put("id", game.getId());
                    org.json.simple.JSONArray playersArray = new org.json.simple.JSONArray();
                    org.json.simple.JSONObject p1 = new org.json.simple.JSONObject();
                    if (game.getPlayer1() != null) {
                        p1.put("email", game.getPlayer1().getName());
                        if (game.getPlayer1().getColor() != null) {
                            p1.put("color", game.getPlayer1().getColor().toString());
                        } else {
                            p1.put("color", "WHITE");
                        }
                    }
                    org.json.simple.JSONObject p2 = new org.json.simple.JSONObject();
                    if (game.getPlayer2() != null) {
                        p2.put("email", game.getPlayer2().getName());
                        if (game.getPlayer2().getColor() != null) {
                            p2.put("color", game.getPlayer2().getColor().toString());
                        } else {
                            p2.put("color", "BLACK");
                        }
                    }
                    playersArray.add(p1);
                    playersArray.add(p2);
                    gameObj.put("players", playersArray);
                    if (game.getCurrentPlayerColor() != null) {
                        gameObj.put("currentPlayerColor", game.getCurrentPlayerColor());
                    } else {
                        gameObj.put("currentPlayerColor", "WHITE");
                    }
                    // Board
                    org.json.simple.JSONArray boardArray = new org.json.simple.JSONArray();
                    if (game.getBoard() != null) {
                        List<ChessPair<Position, Piece>> pieces = game.getBoard().getAllPieces();
                        if (pieces != null) {
                            for (ChessPair<Position, Piece> pair : pieces) {
                                if (pair == null || pair.getKey() == null || pair.getValue() == null) {
                                    continue;
                                }
                                Piece piece = pair.getValue();
                                Position pos = pair.getKey();
                                org.json.simple.JSONObject pieceObj = new org.json.simple.JSONObject();
                                pieceObj.put("type", String.valueOf(piece.getType()));
                                if (piece.getColor() != null) {
                                    pieceObj.put("color", piece.getColor().toString());
                                } else {
                                    pieceObj.put("color", "UNKNOWN");
                                }
                                if (pos != null) {
                                    pieceObj.put("position", pos.toString());
                                } else {
                                    pieceObj.put("position", "A1");
                                }
                                boardArray.add(pieceObj);
                            }
                        }
                    }
                    gameObj.put("board", boardArray);
                    // Moves
                    org.json.simple.JSONArray movesArray = new org.json.simple.JSONArray();
                    List<Move> history = game.getHistory();
                    if (history != null && !history.isEmpty()) {
                        for (Move move : history) {
                            if (move == null) continue;
                            org.json.simple.JSONObject moveObj = new org.json.simple.JSONObject();
                            if (move.getPlayerColor() != null) {
                                moveObj.put("playerColor", move.getPlayerColor().toString());
                            } else {
                                moveObj.put("playerColor", "WHITE");
                            }
                            if (move.getFrom() != null) {
                                moveObj.put("from", move.getFrom().toString());
                            } else {
                                moveObj.put("from", "A2");
                            }
                            if (move.getTo() != null) {
                                moveObj.put("to", move.getTo().toString());
                            } else {
                                moveObj.put("to", "A3");
                            }
                            if (move.getCapturedPiece() != null) {
                                org.json.simple.JSONObject captured = new org.json.simple.JSONObject();
                                Piece cap = move.getCapturedPiece();
                                captured.put("type", String.valueOf(cap.getType()));
                                if (cap.getColor() != null) {
                                    captured.put("color", cap.getColor().toString());
                                } else {
                                    captured.put("color", "UNKNOWN");
                                }
                                moveObj.put("captured", captured);
                            }
                            movesArray.add(moveObj);
                        }
                    }
                    gameObj.put("moves", movesArray);
                    gamesArray.add(gameObj);
                }
            }

            // Scrie fișierul JSON
            java.io.FileWriter file = new java.io.FileWriter(GAMES_FILE);
            if (file != null) {
                file.write(gamesArray.toJSONString());
                file.flush();
                file.close();
            }
        } catch (Exception e) {
            System.out.println("Error saving games: " + e.getMessage());
        }
    }

    private void saveUser() {
        try {
            org.json.simple.JSONArray usersArray = new org.json.simple.JSONArray();
            Map<Integer, Game> allGames = null;
            if (mainApp != null) {
                allGames = mainApp.getAllGames();
            }
            if (mainApp != null && mainApp.getUsers() != null) {
                List<User> users = mainApp.getUsers();
                if (users != null && !users.isEmpty()) {
                    for (User user : users) {
                        if (user == null) {
                            continue;
                        }
                        org.json.simple.JSONObject userObj = new org.json.simple.JSONObject();
                        if (user.getEmail() != null) {
                            userObj.put("email", user.getEmail());
                        } else {
                            userObj.put("email", "unknown@example.com");
                        }
                        if (user.getPassword() != null) {
                            userObj.put("password", user.getPassword());
                        } else {
                            userObj.put("password", "default");
                        }
                        userObj.put("points", user.getPoints());
                        // Array pentru jocurile utilizatorului
                        org.json.simple.JSONArray gamesArray = new org.json.simple.JSONArray();
                        List<Integer> userGameIds = user.getGameIds();
                        if (userGameIds != null && !userGameIds.isEmpty()) {
                            for (Integer gameId : userGameIds) {
                                if (gameId != null && allGames != null && allGames.containsKey(gameId)) {
                                    gamesArray.add(gameId);
                                }
                            }
                        }
                        userObj.put("games", gamesArray);
                        usersArray.add(userObj);
                    }
                }
            }

            // Scrie fișierul JSON
            java.io.FileWriter file = new java.io.FileWriter(ACCOUNTS_FILE);
            if (file != null) {
                file.write(usersArray.toJSONString());
                file.flush();
                file.close();
            }
        } catch (Exception e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }
}