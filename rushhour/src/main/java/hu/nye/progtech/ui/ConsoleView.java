package hu.nye.progtech.ui;

import hu.nye.progtech.game.GameSetup;
import hu.nye.progtech.game.GameState;
import hu.nye.progtech.game.Move;
import hu.nye.progtech.game.MoveResult;
import hu.nye.progtech.game.Winner;
import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Player;
import hu.nye.progtech.model.PlayerScore;

import java.io.PrintStream;
import java.util.List;
import java.util.Objects;

public class ConsoleView {

    private static final String SEPARATOR =
            "========================================";

    private final PrintStream output;
    private final ConsoleBoardRenderer boardRenderer;
    private final ConsoleHighScoreRenderer highScoreRenderer;

    public ConsoleView() {
        this(System.out);
    }

    public ConsoleView(PrintStream output) {
        this.output = Objects.requireNonNull(
                output,
                "Output stream cannot be null"
        );
        this.boardRenderer = new ConsoleBoardRenderer(this.output);
        this.highScoreRenderer = new ConsoleHighScoreRenderer(this.output);
    }

    public void displayWelcome() {
        output.println();
        output.println(SEPARATOR);
        output.println("              RUSH HOUR");
        output.println(SEPARATOR);
        output.println("Welcome to the Rush Hour game!");
        output.println();
    }

    public void displayPlayerInfo(Player player, GameSetup setup) {
        Objects.requireNonNull(player, "Player cannot be null");
        Objects.requireNonNull(setup, "Game setup cannot be null");

        output.println();
        output.println("PLAYER INFORMATION");
        output.println("----------------------------------------");
        output.println("Player: " + player.name());
        output.println("Your car: " + player.heroCar());
        output.println("Computer car: " + setup.computerCar());
        output.println();
    }

    public void displayBoard(Board board) {
        boardRenderer.render(board);
    }

    public void displayHumanMoveResult(MoveResult result) {
        Objects.requireNonNull(result, "Move result cannot be null");

        if (result.successful()) {
            output.println("Your move was successful!");
        } else {
            output.println("Invalid move: " + result.message());
        }
    }

    public void displayComputerMove(Move move) {
        Objects.requireNonNull(move, "Move cannot be null");

        output.println();
        output.println("COMPUTER MOVE");
        output.println("----------------------------------------");
        output.println("Vehicle: " + move.vehicleId());
        output.println("Direction: " + move.direction());
        output.println("Distance: " + move.distance());
        output.println();
    }

    public void displayGameState(GameState state) {
        Objects.requireNonNull(state, "Game state cannot be null");

        output.println("Game state: " + state);
    }

    public void displayWinner(Winner winner) {
        Objects.requireNonNull(winner, "Winner cannot be null");

        output.println();
        output.println(SEPARATOR);
        output.println("                 GAME OVER");
        output.println(SEPARATOR);

        if (winner == Winner.HUMAN) {
            output.println("             HUMAN PLAYER WINS!");
        } else {
            output.println("               COMPUTER WINS!");
        }

        output.println(SEPARATOR);
        output.println();
    }

    public void displayGameStuck() {
        output.println();
        output.println("GAME OVER");
        output.println("No more valid moves are available.");
    }

    public void displayError(String message) {
        output.println("ERROR: " + message);
    }

    public void displayMessage(String message) {
        output.println(message);
    }

    public void displayHighScores(List<PlayerScore> scores) {
        highScoreRenderer.render(scores);
    }


    public void displayHelp() {
        output.println();
        output.println("AVAILABLE COMMANDS");
        output.println("----------------------------------------");
        output.println("MOVE        - Move a vehicle");
        output.println("COMPUTER    - Execute one computer move");
        output.println("SAVE        - Quick-save the current board");
        output.println("SAVE <name> - Save the current board with a name");
        output.println("LOAD <name> - Load a saved board");
        output.println("SCORES      - Show players high scores");
        output.println("HELP        - Display available commands");
        output.println("QUIT        - Exit the game");
        output.println();
        output.println("Move format: MOVE VEHICLE_ID DIRECTION DISTANCE");
        output.println("Example: MOVE C LEFT 2");
        output.println();
        output.println("Save/load names may contain letters, numbers,");
        output.println("hyphens and underscores.");
        output.println();
    }


    public void displayGoodbye() {
        output.println();
        output.println("Thank you for playing Rush Hour!");
        output.println("Goodbye!");
    }
}
