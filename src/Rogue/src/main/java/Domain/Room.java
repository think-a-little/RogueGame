package Domain;

import Data.RoomData;

import java.util.ArrayList;
import java.util.List;

public class Room {
    public int x;
    public int y;
    public int width;
    public int height;
    public int centerX;
    public int centerY;
    List<int[]> connections = new ArrayList<>();



    public Room(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.centerX = x + width / 2;
        this.centerY = y + height / 2;
    }

    public static List<Room> convertRoomData(List<RoomData> roomsData) {
        List<Room> rooms = new ArrayList<>();
        for (RoomData data : roomsData) {
            rooms.add(new Room(data.getX(), data.getY(), data.getWidth(), data.getHeight()));
        }
        return rooms;
    }


    public boolean overlaps(Room other, int margin) {
        return x < other.x + other.width + margin &&
                x + width + margin > other.x &&
                y < other.y + other.height + margin &&
                y + height + margin > other.y;
    }

    void connectTo(Room other) {
        connections.add(new int[]{other.centerX, other.centerY});
    }
}