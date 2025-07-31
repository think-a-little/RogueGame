package Data;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RoomData {
    @JsonProperty("x")
    private int x;

    @JsonProperty("y")
    private int y;

    @JsonProperty("width")
    private int width;

    @JsonProperty("height")
    private int height;

    @JsonProperty("has_exit")
    private boolean hasExit;

    public RoomData(int x, int y, int width, int height, boolean hasExit) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.hasExit = hasExit;
    }

    public RoomData(int x, int y, int width, int height) {
        this(x, y, width, height, false);
    }

    public RoomData() {}

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public boolean isHasExit() {
        return hasExit;
    }

    public void setHasExit(boolean hasExit) {
        this.hasExit = hasExit;
    }
}