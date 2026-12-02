package Game;

/**
 * Told by the GameController when the race is over.
 */
public interface GameListener {

    // winner = 0 for player 1, 1 for player 2
    void raceFinished(int winner, double seconds, String otherPlayer);

    void raceLeft();
}
