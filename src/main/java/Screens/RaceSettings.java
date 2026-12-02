package Screens;

/**
 * What the players chose: one vehicle each and the number of laps.
 */
public class RaceSettings {

    private final VehicleChoice player1;
    private final VehicleChoice player2;
    private final int laps;

    public RaceSettings(VehicleChoice player1, VehicleChoice player2, int laps) {
        this.player1 = player1;
        this.player2 = player2;
        this.laps = laps;
    }

    // player = 0 for player 1, 1 for player 2
    public VehicleChoice getVehicle(int player) {
        return player == 0 ? player1 : player2;
    }

    public int getLaps() {
        return laps;
    }
}
