import Presentation.DungeonGenerator;

import java.io.IOException;

public class Game {
    public static void main(String[] args) {
        try {
            DungeonGenerator game = new DungeonGenerator();
            game.play();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
