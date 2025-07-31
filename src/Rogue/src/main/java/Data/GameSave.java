package Data;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public class GameSave {
    @JsonProperty("player_name")
    private String playerName;

    @JsonProperty("current_level")
    private int currentLevel;

    @JsonProperty("created_at")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonProperty("current_session")
    private SessionData currentSession;

    // Конструкторы
    public GameSave() {}

    public GameSave(String playerName, int currentLevel) {
        this.playerName = playerName;
        this.currentLevel = currentLevel;
        this.createdAt = LocalDateTime.now();
    }

    public String getPlayerName() { return playerName; }
    public int getCurrentLevel() { return currentLevel; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public SessionData getCurrentSession() { return currentSession; }

    public void setPlayerName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Имя игрока не может быть пустым");
        }
        this.playerName = name;
    }

    public void setCurrentLevel(int level) {
        if (level < 1) {
            throw new IllegalArgumentException("Уровень должен быть положительным");
        }
        this.currentLevel = level;
    }

    public void setCurrentSession(SessionData session) {
        this.currentSession = session;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}