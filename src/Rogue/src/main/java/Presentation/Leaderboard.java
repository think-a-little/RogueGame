package Presentation;

import Data.DataLayer;
import Data.GameSave;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class Leaderboard {
    public static void show(TextGraphics tg, Screen screen) throws IOException {
        List<GameSave> saves = DataLayer.loadAllSaves()
                .stream()
                .sorted((a, b) -> Integer.compare(b.getCurrentLevel(), a.getCurrentLevel()))
                .limit(10)
                .collect(Collectors.toList());

        // Отрисовка
        tg.putString(10, 2, "ТОП 10 ИГРОКОВ");
        int y = 4;
        for (GameSave save : saves) {
            tg.putString(10, y++,
                    String.format("%s - Уровень %d",
                            save.getPlayerName(),
                            save.getCurrentLevel()));
        }
        screen.refresh();
        screen.readInput();
    }
}