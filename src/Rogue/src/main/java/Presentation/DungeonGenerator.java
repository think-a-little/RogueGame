package Presentation;

import Data.*;
import Domain.*;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextCharacter;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

import static Data.DataLayer.*;

public class DungeonGenerator {
    private final Screen screen;
    private String playerName;
    private final TextGraphics textGraphics;
    private Hero hero;
    private final int mapWidth = 100;
    private final int mapHeight = 40;
    private final Random random = new Random();
    private List<Room> rooms;
    private List<int[]> corridors;
    private List<Enemy> enemies;
    private int currentLevel = 1;
    private int exitX, exitY;
    private boolean exitGenerated;
    private boolean gameRunning;
    private boolean attackAnimationActive;
    private int attackAnimationTimer;
    private static final int FRAME_DELAY_MS = 50;
    static final int ENEMY_MOVE_DELAY = 4;
    private int gameTickCounter = 0;
    private static final int ATTACK_INTERVAL = 15;
    private boolean[][] explored;
    private boolean[][] visible;
    public int globalAttackTimer;
    private List<Item> worldItems;
    private long lastFrameTime;
    private PlayerStatistics statistics;

    public DungeonGenerator() throws IOException {
        Terminal terminal = new DefaultTerminalFactory()
                .setInitialTerminalSize(new TerminalSize(mapWidth, mapHeight + 5))
                .createTerminal();
        explored = new boolean[mapWidth][mapHeight];
        visible = new boolean[mapWidth][mapHeight];
        screen = new TerminalScreen(terminal);
        textGraphics = screen.newTextGraphics();
        screen.startScreen();
        screen.setCursorPosition(null);
        worldItems = new ArrayList<>();

        initializeGame();
    }

    public GameState getCurrentGameState() {
        return new GameState(
                currentLevel,
                hero,
                (ArrayList<Room>) rooms,
                (ArrayList<int[]>) corridors,
                (ArrayList<Enemy>) enemies,
                (ArrayList<Item>) worldItems
        );
    }




    private List<ItemData> convertItemsToData() {
        List<ItemData> result = new ArrayList<>();
        for (Item item : worldItems) {
            result.add(new ItemData(item.getX(), item.getY(), item.getClass().getSimpleName()));
        }
        return result;
    }
    private void showErrorMessage(String message) throws IOException {
        screen.clear();
        TextGraphics tg = screen.newTextGraphics();
        tg.putString(10, 10, message);
        tg.putString(10, 12, "Нажмите любую клавишу...");
        screen.refresh();
        screen.readInput();
    }


    private void restoreGameState(GameSave save) {
        if (save == null) return;

        this.playerName = save.getPlayerName();
        this.currentLevel = save.getCurrentLevel();

        if (save.getCurrentSession() != null) {
            loadFromSession(save.getCurrentSession());
        } else {
            initializeNewLevel();
        }
    }

    private void initializeNewLevel() {
        rooms = new ArrayList<>();
        corridors = new ArrayList<>();
        enemies = new ArrayList<>();
        worldItems = new ArrayList<>();
        generateDungeon();
        gameRunning = true;
    }

    private void loadFromSession(SessionData session) {
        this.currentLevel = session.getLevel();

        this.hero = Hero.convertHeroData(session.getHero());

        rooms = new ArrayList<>();
        for (RoomData roomData : session.getRooms()) {
            rooms.add(new Room(roomData.getX(), roomData.getY(),
                    roomData.getWidth(), roomData.getHeight()));
        }

        corridors = GameState.convertCorridorData(session.getCorridors());

        worldItems = new ArrayList<>();
        for (ItemData itemData : session.getItems()) {
            Optional<Item> maybeItem = Optional.ofNullable(LootTable.createItemFromData(itemData));
            maybeItem.ifPresent(item -> {
                item.setPosition(itemData.getX(), itemData.getY());
                worldItems.add(item);
            });
        }

        Optional<GameStatistics> optStats = Optional.ofNullable(session.getStatistics());
        optStats.ifPresent(stats -> {
            statistics = new PlayerStatistics();
            statistics.setTreasuresCollected(stats.getTreasuresCollected());
        });

        if (session.getExitX() != 0 && session.getExitY() != 0) {
            this.exitX = session.getExitX();
            this.exitY = session.getExitY();
            this.exitGenerated = true;
        }

        connectRooms();
        generateEnemies();
        generateExit();
    }

    private void connectRooms() {
        if (rooms.size() < 2) return;
        for (int i = 0; i < rooms.size() - 1; i++) {
            Room current = rooms.get(i);
            Room next = rooms.get(i + 1);
            connectTwoRooms(current, next);
        }

        addRandomConnections(3);
    }

    private void connectTwoRooms(Room room1, Room room2) {
        int x1 = room1.x + 1 + random.nextInt(room1.width - 2);
        int y1 = room1.y + 1 + random.nextInt(room1.height - 2);
        int x2 = room2.x + 1 + random.nextInt(room2.width - 2);
        int y2 = room2.y + 1 + random.nextInt(room2.height - 2);

        int startX = Math.min(x1, x2);
        int endX = Math.max(x1, x2);
        for (int x = startX; x <= endX; x++) {
            corridors.add(new int[]{x, y1});
        }

        int startY = Math.min(y1, y2);
        int endY = Math.max(y1, y2);
        for (int y = startY; y <= endY; y++) {
            corridors.add(new int[]{x2, y});
        }
    }

    private void addRandomConnections(int count) {
        for (int i = 0; i < count; i++) {
            int index1 = random.nextInt(rooms.size());
            int index2;
            do {
                index2 = random.nextInt(rooms.size());
            } while (index1 == index2);

            connectTwoRooms(rooms.get(index1), rooms.get(index2));
        }
    }

    public void play() throws IOException, InterruptedException {
        showMenu();
        while (gameRunning && currentLevel <= 21) {
            try {
                generateDungeon();
                resetExplorationAndVisibility();
                updateVisibility();

                boolean levelCompleted = false;

                while (!levelCompleted && gameRunning) {
                    updateGameState();

                    if (checkLevelCompletion()) {
                        levelCompleted = true;
                        saveGame();
                        System.out.println("Игра сохранена. Уровень: " + currentLevel);
                    }

                    Thread.sleep(FRAME_DELAY_MS);
                }

                if (levelCompleted) {
                    //currentLevel++;
                    showLevelTransition();

                    if (currentLevel <= 21) {
                        saveGame();
                    }
                }

            } catch (Exception e) {
                System.err.println("Ошибка в игровом цикле: " + e.getMessage());
                e.printStackTrace();

                try {
                    saveGame();
                    System.err.println("Сохранение создано перед аварийным завершением");
                } catch (IOException ioException) {
                    System.err.println("Не удалось сохранить перед завершением: " + ioException.getMessage());
                }

                gameRunning = false;
            }
        }

        showFinalMessage();

        try {
            saveGame();
            System.out.println("Финальное сохранение создано");
        } catch (IOException e) {
            System.err.println("Ошибка финального сохранения: " + e.getMessage());
        }

        screen.close();
    }

    private void saveGame() throws IOException {
        if (playerName == null || playerName.trim().isEmpty()) {
            throw new IllegalStateException("Имя игрока не задано!");
        }

        GameSave save = new GameSave(playerName, currentLevel);

        SessionData session = new SessionData();
        session.setPlayerName(playerName);
        session.setLevel(currentLevel);
        session.setHero(Hero.convertToHeroData(hero));
        session.setRooms(convertRoomsToData());
        session.setCorridors(new ArrayList<>(corridors));
        session.setItems(convertItemsToData());

        save.setCurrentSession(session);

        // Сохраняем
        DataLayer.saveGame(save);
    }

    private List<RoomData> convertRoomsToData() {
        List<RoomData> result = new ArrayList<>();
        for (Room room : rooms) {
            result.add(new RoomData(room.x, room.y, room.width, room.height));
        }
        return result;
    }


    public boolean loadGame() throws IOException {
        // Запрашиваем имя игрока
        String nameToLoad = askForPlayerName();

        try {
            GameSave save = DataLayer.loadGame(nameToLoad);
            this.playerName = save.getPlayerName();
            this.currentLevel = save.getCurrentLevel();

            initializeNewLevel();
            return true;
        } catch (IOException e) {
            showErrorMessage("Сохранение не найдено!");
            return false;
        }
    }

    private void resetExplorationAndVisibility() {
        for (int x = 0; x < mapWidth; x++) {
            for (int y = 0; y < mapHeight; y++) {
                visible[x][y] = false;
                explored[x][y] = false;
            }
        }
    }

    private void showMenu() throws IOException {
        boolean inMenu = true;

        while (inMenu && gameRunning) {
            screen.clear();
            TextGraphics tg = screen.newTextGraphics();

            tg.setForegroundColor(TextColor.ANSI.YELLOW);
            tg.putString(10, 2, "ГЛАВНОЕ МЕНЮ");
            tg.setForegroundColor(TextColor.ANSI.DEFAULT);

            tg.putString(10, 4, "1. Новая игра");
            tg.putString(10, 5, "2. Продолжить");
            tg.putString(10, 6, "3. Таблица лидеров");
            tg.putString(10, 7, "ESC. Выход");

            screen.refresh();

            KeyStroke key = screen.readInput();

            if (key == null) continue;

            if (key.getKeyType() == KeyType.Escape) {
                gameRunning = false;
                inMenu = false;
            }
            else if (key.getKeyType() == KeyType.Character) {
                switch (key.getCharacter()) {
                    case '1':
                        startNewGame();
                        inMenu = false;
                        break;
                    case '2':
                        if (loadGame()) {
                            inMenu = false;
                        }
                        break;
                    case '3':
                        Leaderboard.show(tg, screen);
                        break;
                }
            }
        }
    }

    private void showLevelTransition() throws IOException, InterruptedException {
        saveGame();
        screen.clear();
        textGraphics.putString(mapWidth/2 - 10, mapHeight/2,
                "Уровень " + currentLevel + " пройден!");
        screen.refresh();
        Thread.sleep(2000);

        currentLevel++;
    }


    private void showErrorMessage(TextGraphics tg, String message) throws IOException {
        tg.putString(10, 9, message);
        screen.refresh();
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void startNewGame() throws IOException {
        this.playerName = askForPlayerName();
        System.out.println("Имя игрока: " + this.playerName);
        this.currentLevel = 1;
        this.rooms = new ArrayList<>();
        this.corridors = new ArrayList<>();
        this.enemies = new ArrayList<>();
        this.worldItems = new ArrayList<>();

        Room firstRoom = new Room(10, 10, 20, 10);
        this.rooms.add(firstRoom);
        this.hero = new Hero(firstRoom.centerX, firstRoom.centerY, 100, 100, 10, 5);

        generateDungeon();

        saveGame();

        this.gameRunning = true;
        System.out.println("Новая игра начата. Уровень: " + this.currentLevel);
    }

    private String askForPlayerName() throws IOException {
        screen.clear();
        TextGraphics tg = screen.newTextGraphics();

        tg.putString(10, 5, "Введите ваше имя:");
        tg.putString(10, 6, "> ");
        screen.refresh();

        StringBuilder nameBuilder = new StringBuilder();
        boolean nameEntered = false;

        while (!nameEntered) {
            KeyStroke key = screen.readInput();
            if (key == null) continue;

            switch (key.getKeyType()) {
                case Enter:
                    if (!nameBuilder.isEmpty()) {
                        nameEntered = true;
                    }
                    break;
                case Backspace:
                    if (nameBuilder.length() > 0) {
                        nameBuilder.deleteCharAt(nameBuilder.length() - 1);
                    }
                    break;
                case Character:
                    nameBuilder.append(key.getCharacter());
                    break;
                default:
                    break;
            }

            tg.putString(12, 6, " ".repeat(20));
            tg.putString(12, 6, nameBuilder.toString());
            screen.refresh();
        }

        return nameBuilder.toString();
    }

    private void initializeGame() {
        try {
            if (rooms == null) rooms = new ArrayList<>();
            if (corridors == null) corridors = new ArrayList<>();
            if (enemies == null) enemies = new ArrayList<>();
            if (worldItems == null) worldItems = new ArrayList<>();

            generateDungeon();
            gameRunning = true;
            System.out.println("Игра инициализирована. Комнат: " + rooms.size());
        } catch (Exception e) {
            System.err.println("Ошибка инициализации: " + e.getMessage());
            e.printStackTrace();
            gameRunning = false;
        }
    }

    private void generateDungeon() {
        rooms = new ArrayList<>();
        corridors = new ArrayList<>();
        enemies = new ArrayList<>();
        exitGenerated = false;
        attackAnimationActive = false;

        generateRooms();
        connectAdditionalRooms();
        placeHero();
        generateExit();
        generateEnemies();
        generateWorldItems();
    }

    private void generateRooms() {
        for (int i = 0; i < 9; i++) {
            generateSingleRoom();
        }
    }

    private void generateSingleRoom() {
        int attempts = 0;
        while (attempts < 100) {
            int width = random.nextInt(12) + 8;
            int height = random.nextInt(8) + 6;
            int x = random.nextInt(mapWidth - width - 2) + 1;
            int y = random.nextInt(mapHeight - height - 2) + 1;

            Room newRoom = new Room(x, y, width, height);

            if (!roomOverlaps(newRoom)) {
                rooms.add(newRoom);
                if (rooms.size() > 1) {
                    connectRooms(rooms.get(rooms.size() - 2), newRoom);
                }
                return;
            }
            attempts++;
        }
    }

    private boolean roomOverlaps(Room newRoom) {
        for (Room room : rooms) {
            if (newRoom.overlaps(room, 5)) {
                return true;
            }
        }
        return false;
    }

    private void connectAdditionalRooms() {
        for (int i = 0; i < 3; i++) {
            int room1 = random.nextInt(rooms.size());
            int room2;
            do {
                room2 = random.nextInt(rooms.size());
            } while (room1 == room2);

            connectRooms(rooms.get(room1), rooms.get(room2));
        }
    }

    private void placeHero() {
        Room firstRoom = rooms.get(0);
        hero = new Hero(firstRoom.centerX, firstRoom.centerY, 100, 100, 10, 5);
    }

    private void generateExit() {
        if (rooms.size() > 1) {
            Room exitRoom;
            do {
                exitRoom = rooms.get(random.nextInt(rooms.size()));
            } while (exitRoom == rooms.get(0));

            exitX = exitRoom.x + 1 + random.nextInt(exitRoom.width - 2);
            exitY = exitRoom.y + 1 + random.nextInt(exitRoom.height - 2);
            exitGenerated = true;
        }
    }

    private void generateEnemies() {
        CreateEnemy createEnemy = new CreateEnemy(rooms, currentLevel);
        enemies = createEnemy.listEnemy();
    }

    private void connectRooms(Room room1, Room room2) {
        int startX = Math.min(room1.centerX, room2.centerX);
        int endX = Math.max(room1.centerX, room2.centerX);
        for (int x = startX; x <= endX; x++) {
            corridors.add(new int[]{x, room1.centerY});
        }

        int startY = Math.min(room1.centerY, room2.centerY);
        int endY = Math.max(room1.centerY, room2.centerY);
        for (int y = startY; y <= endY; y++) {
            corridors.add(new int[]{room2.centerX, y});
        }
    }

    private void generateWorldItems() {
        worldItems.clear();

        for (int i = 1; i < rooms.size(); i++) {
            Room room = rooms.get(i);
            if (random.nextDouble() < 0.7) {
                int attempts = 0;
                while (attempts < 20) {
                    int x = room.x + 1 + random.nextInt(room.width - 2);
                    int y = room.y + 1 + random.nextInt(room.height - 2);

                    if (isValidDropPosition(x, y) && !hasItemAt(x, y)) {
                        Item item = LootTable.generateRandomItem(currentLevel);
                        item.setPosition(x, y);
                        worldItems.add(item);
                        break;
                    }
                    attempts++;
                }
            }
        }
    }

    private boolean hasItemAt(int x, int y) {
        for (Item item : worldItems) {
            if (item.getX() == x && item.getY() == y) {
                return true;
            }
        }
        return false;
    }

    private void handleEnemyDrops(Enemy enemy) {
        if (enemy.hasDrop()) {
            Item drop = enemy.getDropItem();

            if (isValidDropPosition(enemy.getX(), enemy.getY())) {
                drop.setPosition(enemy.getX(), enemy.getY());
                worldItems.add(drop);
            } else {
                int[] validPos = findNearestValidPosition(enemy.getX(), enemy.getY());
                drop.setPosition(validPos[0], validPos[1]);
                worldItems.add(drop);
            }
        }
    }

    private boolean isValidDropPosition(int x, int y) {
        for (Room room : rooms) {
            if (x > room.x && x < room.x + room.width - 1 &&
                    y > room.y && y < room.y + room.height - 1) {
                return true;
            }
        }

        for (int[] corridor : corridors) {
            if (x == corridor[0] && y == corridor[1]) {
                return true;
            }
        }

        return false;
    }

    private int[] findNearestValidPosition(int x, int y) {
        for (int radius = 1; radius <= 2; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    int newX = x + dx;
                    int newY = y + dy;
                    if (isValidDropPosition(newX, newY)) {
                        return new int[]{newX, newY};
                    }
                }
            }
        }
        return new int[]{rooms.get(0).centerX, rooms.get(0).centerY};
    }

    private void updateGameState() throws IOException {
        updateFogOfWar();
        handleInput();
        updateEnemies();
        checkEnemyAttacks();
        checkItemPickup();
        updateAnimations();
        checkHeroStatus();
        drawGame();

        try {
            long frameTime = System.currentTimeMillis() - lastFrameTime;
            if (frameTime < FRAME_DELAY_MS) {
                Thread.sleep(FRAME_DELAY_MS - frameTime);
            }
            lastFrameTime = System.currentTimeMillis();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void checkEnemyAttacks() {
        globalAttackTimer++;
        if (globalAttackTimer >= ATTACK_INTERVAL) {
            globalAttackTimer = 0;
            for (Enemy enemy : enemies) {
                if (enemy.isInAttackRange(hero.getX(), hero.getY())) {
                    enemy.attack(hero);
                }
            }
        }
    }

    private void updateFogOfWar() {
        for (int x = 0; x < mapWidth; x++) {
            for (int y = 0; y < mapHeight; y++) {
                visible[x][y] = false;
            }
        }

        int heroX = hero.getX();
        int heroY = hero.getY();
        int radius = 8;

        for (int angle = 0; angle < 360; angle += 5) {
            double radians = Math.toRadians(angle);
            double sin = Math.sin(radians);
            double cos = Math.cos(radians);

            for (int r = 0; r <= radius; r++) {
                int x = (int) Math.round(heroX + r * cos);
                int y = (int) Math.round(heroY + r * sin);

                if (x < 0 || x >= mapWidth || y < 0 || y >= mapHeight) {
                    break;
                }

                visible[x][y] = true;
                explored[x][y] = true;

                if (isWall(x, y)) {
                    break;
                }
            }
        }
    }

    private boolean isWall(int x, int y) {
        for (Room room : rooms) {
            if ((x == room.x || x == room.x + room.width - 1) &&
                    y >= room.y && y < room.y + room.height) {
                return true;
            }
            if ((y == room.y || y == room.y + room.height - 1) &&
                    x >= room.x && x < room.x + room.width) {
                return true;
            }
        }
        return false;
    }

    private void drawCorridorsWithFog() throws IOException {
        for (int[] corridor : corridors) {
            int x = corridor[0];
            int y = corridor[1];

            if (visible[x][y]) {
                screen.setCharacter(x, y,
                        TextCharacter.fromCharacter('.', TextColor.ANSI.DEFAULT, TextColor.ANSI.BLACK)[0]);
            } else if (explored[x][y]) {
                screen.setCharacter(x, y,
                        TextCharacter.fromCharacter('.', TextColor.ANSI.BLACK, TextColor.ANSI.DEFAULT)[0]);
            }
        }
    }

    private void drawExitWithFog() throws IOException {
        if (!exitGenerated) return;

        if (visible[exitX][exitY]) {
            screen.setCharacter(exitX, exitY,
                    TextCharacter.fromCharacter('E', TextColor.ANSI.BLUE, TextColor.ANSI.BLACK)[0]);
        }
    }

    private void drawGame() throws IOException {
        screen.clear();
        updateVisibility();
        drawDungeon();
        drawActors();
        drawItems();
        drawHUD();
        screen.refresh();
    }

    private void drawDungeon() throws IOException {
        for (Room room : rooms) {
            drawRoomWithFog(room);
        }
        drawCorridorsWithFog();
        drawExitWithFog();
    }

    private void drawRoomWithFog(Room room) throws IOException {
        for (int x = room.x; x < room.x + room.width; x++) {
            for (int y = room.y; y < room.y + room.height; y++) {
                if (visible[x][y] || explored[x][y]) {
                    if (isWall(x, y)) {
                        screen.setCharacter(x, y, TextCharacter.fromCharacter('#')[0]);
                    } else if (visible[x][y]) {
                        screen.setCharacter(x, y, TextCharacter.fromCharacter('.')[0]);
                        explored[x][y] = true;
                    } else {
                        screen.setCharacter(x, y, TextCharacter.fromCharacter(' ')[0]);
                    }
                } else {
                    screen.setCharacter(x, y, TextCharacter.fromCharacter(' ')[0]);
                }
            }
        }
    }

    private void drawActors() throws IOException {
        drawHero();
        drawEnemies();
        drawItems();
        if (attackAnimationActive) {
            drawAttackAnimation();
        }
    }

    private void drawHero() throws IOException {
        screen.setCharacter(hero.getX(), hero.getY(),
                TextCharacter.fromCharacter(hero.getDisplayChar())[0]);
    }

    private void drawEnemies() throws IOException {
        for (Enemy enemy : enemies) {
            int x = enemy.getX();
            int y = enemy.getY();

            // Добавляем условие видимости врагов
            if (visible[x][y]) {
                TextCharacter enemyChar = new TextCharacter(
                        enemy.getDisplayChar(),
                        enemy.getColor(),
                        TextColor.ANSI.DEFAULT
                );
                screen.setCharacter(x, y, enemyChar);
            }
        }
    }

    private void drawAttackAnimation() throws IOException {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx != 0 || dy != 0) {
                    int ax = hero.getX() + dx;
                    int ay = hero.getY() + dy;
                    if (isInBounds(ax, ay)) {
                        screen.setCharacter(ax, ay,
                                TextCharacter.fromCharacter('*', TextColor.ANSI.RED, TextColor.ANSI.DEFAULT)[0]);
                    }
                }
            }
        }
    }

    private boolean isInBounds(int x, int y) {
        return x >= 0 && x < mapWidth && y >= 0 && y < mapHeight;
    }

    private void drawHUD() {
        textGraphics.putString(2, mapHeight + 1,
                String.format("HP: %d/%d | ATK: %d | AGI: %d | Уровень: %d",
                        hero.getHP(), hero.getMaxHp(),
                        hero.getDamage(), hero.getAgility(),
                        currentLevel));

        if (hero.getHP() <= 0) {
            textGraphics.putString(mapWidth/2 - 5, mapHeight/2,
                    "ВЫ УМЕРЛИ!");
        }
    }

    private void handleInput() throws IOException {
        KeyStroke key = screen.pollInput();
        if (key != null) {
            switch (key.getKeyType()) {
                case Escape -> gameRunning = false;
                case Character -> {
                    char c = key.getCharacter();
                    if (c == ' ') {
                        handleAttack();
                    } else if (c == 'h') {
                        showInventoryMenu(Weapon.class);
                    } else if (c == 'j') {
                        showInventoryMenu(Food.class);
                    } else if (c == 'k') {
                        showInventoryMenu(Potion.class);
                    } else if (c == 'e') {
                        showInventoryMenu(Scroll.class);
                    } else if ("wasd".indexOf(c) >= 0) {
                        handleMovement(key);
                    }
                }
                default -> {}
            }
        }
    }

    private void handleEnemyDeath(Enemy enemy) {
        if (enemy.hasDrop()) {
            Item drop = enemy.getDropItem().copy();

            if (isValidDropPosition(enemy.getX(), enemy.getY())) {
                drop.setPosition(enemy.getX(), enemy.getY());
                worldItems.add(drop);
                System.out.println("Domain.Enemy dropped " + drop.getName() + " at death position");
            } else {
                int[] pos = findNearestValidPosition(enemy.getX(), enemy.getY());
                drop.setPosition(pos[0], pos[1]);
                worldItems.add(drop);
                System.out.println("Domain.Enemy dropped " + drop.getName() + " at nearby position");
            }
        }
    }

    private void useScrollQuick() {
        for (Item item : hero.getInventory().getItems()) {
            if (item instanceof Scroll) {
                item.use(hero);
                hero.getInventory().removeItem(item);
                break;
            }
        }
    }

    private void showInventoryMenu(Class<? extends Item> itemType) throws IOException {
        List<Item> items = hero.getInventory().getItemsByType(itemType);

        for (int y = mapHeight + 2; y < mapHeight + 12; y++) {
            textGraphics.putString(0, y, " ".repeat(mapWidth));
        }

        textGraphics.putString(0, mapHeight + 2, "Выберите предмет (0-9):");
        for (int i = 0; i < items.size() && i < 10; i++) {
            textGraphics.putString(0, mapHeight + 3 + i,
                    (i+1) + ". " + items.get(i).toString());
        }
        if (itemType == Weapon.class) {
            textGraphics.putString(0, mapHeight + 4 + items.size(), "0. Убрать оружие");
        }

        screen.refresh();

        KeyStroke choiceKey = screen.readInput();
        if (choiceKey != null && choiceKey.getKeyType() == KeyType.Character) {
            char choiceChar = choiceKey.getCharacter();
            if (Character.isDigit(choiceChar)) {
                int choice = Character.getNumericValue(choiceChar);

                if (itemType == Weapon.class && choice == 0) {
                    hero.unequipWeapon();
                } else if (choice > 0 && choice <= items.size()) {
                    hero.useItem(items.get(choice-1));
                }
            }
        }

        for (int y = mapHeight + 2; y < mapHeight + 12; y++) {
            textGraphics.putString(0, y, " ".repeat(mapWidth));
        }
        screen.refresh();
    }

    private void handleAttack() {
        attackAnimationActive = true;
        attackAnimationTimer = 5;

        Iterator<Enemy> iterator = enemies.iterator();
        while (iterator.hasNext()) {
            Enemy enemy = iterator.next();
            if (hero.attack(enemy)) {
                if (!enemy.isAlive()) {
                    handleEnemyDeath(enemy);
                    iterator.remove();
                }
                break;
            }
        }
    }

    private void handleMovement(KeyStroke key) {
        int prevX = hero.getX();
        int prevY = hero.getY();

        switch (key.getCharacter()) {
            case 'w' -> hero.setY(hero.getY() - 1);
            case 'a' -> hero.setX(hero.getX() - 1);
            case 's' -> hero.setY(hero.getY() + 1);
            case 'd' -> hero.setX(hero.getX() + 1);
        }

        if (!isWalkable(hero.getX(), hero.getY())) {
            hero.setX(prevX);
            hero.setY(prevY);
        }
    }

    private void updateAnimations() {
        if (attackAnimationActive && --attackAnimationTimer <= 0) {
            attackAnimationActive = false;
        }
    }

    private void updateEnemies() {
        if (gameTickCounter % ENEMY_MOVE_DELAY == 0) {
            EnemyLogic enemyLogic = new EnemyLogic(enemies, rooms, corridors);
            enemyLogic.actionEnemy(enemies, rooms, corridors, hero);
        }
    }

    private void checkHeroStatus() {
        if (hero.getHP() <= 0) {
            gameRunning = false;
        }
    }

    private boolean checkLevelCompletion() {
        return exitGenerated && hero.getX() == exitX && hero.getY() == exitY;
    }



    private void showFinalMessage() throws IOException, InterruptedException {
        screen.clear();
        String message = currentLevel > 21 ?
                "ПОБЕДА! Игра пройдена!" : "Игра окончена";
        TextColor color = currentLevel > 21 ?
                TextColor.ANSI.GREEN : TextColor.ANSI.RED;

        textGraphics.putString(mapWidth/2 - message.length()/2, mapHeight/2,
                message);
        screen.refresh();
        Thread.sleep(3000);
    }

    private boolean isWalkable(int x, int y) {
        if (exitGenerated && x == exitX && y == exitY) {
            return true;
        }

        for (Room room : rooms) {
            if (x > room.x && x < room.x + room.width - 1 &&
                    y > room.y && y < room.y + room.height - 1) {
                return true;
            }
        }

        for (int[] corridor : corridors) {
            if (x == corridor[0] && y == corridor[1]) {
                return true;
            }
        }
        return false;
    }

    private void drawItems() throws IOException {
        for (Item item : worldItems) {
            if (visible[item.getX()][item.getY()]) {
                TextCharacter tc = new TextCharacter(
                        item.getDisplayChar(),
                        item.getColor(),
                        TextColor.ANSI.BLACK
                );
                screen.setCharacter(item.getX(), item.getY(), tc);
            }
        }
    }

    public void checkItemPickup() {
        Iterator<Item> iterator = worldItems.iterator();
        while (iterator.hasNext()) {
            Item item = iterator.next();
            if (hero.getX() == item.getX() && hero.getY() == item.getY()) {
                if (hero.getInventory().addItem(item)) {
                    iterator.remove();
                }
                break;
            }
        }
    }

    private void updateVisibility() {
        for (int x = 0; x < mapWidth; x++) {
            for (int y = 0; y < mapHeight; y++) {
                visible[x][y] = false;
            }
        }

        int heroX = hero.getX();
        int heroY = hero.getY();
        int radius = 8;

        for (int angle = 0; angle < 360; angle += 5) {
            double radians = Math.toRadians(angle);
            double sin = Math.sin(radians);
            double cos = Math.cos(radians);

            for (int r = 0; r <= radius; r++) {
                int x = (int) Math.round(heroX + r * cos);
                int y = (int) Math.round(heroY + r * sin);

                if (x < 0 || x >= mapWidth || y < 0 || y >= mapHeight) {
                    break;
                }

                visible[x][y] = true;
                explored[x][y] = true;

                if (isWall(x, y)) {
                    break;
                }
            }
        }
    }
}