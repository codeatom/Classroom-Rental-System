package app.rental.classroom.model;

import java.util.Set;

public class Classroom {
    private long id;
    private String name;
    private int capacity;
    private Set<Equipment> equipment;
    private boolean isAccessible;
    private boolean active;

    public Classroom() {}

    public Classroom(long id, String name, int capacity,
                     Set<Equipment> equipment,
                     boolean isAccessible, boolean active) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.equipment = equipment;
        this.isAccessible = isAccessible;
        this.active = active;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public Set<Equipment> getEquipment() { return equipment; }
    public void setEquipment(Set<Equipment> equipment) {
        this.equipment = equipment;
    }

    public boolean isAccessible() { return isAccessible; }
    public void setAccessible(boolean accessible) {
        this.isAccessible = accessible;
    }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return "\nClassroom ID: " + id +
                "\nName: " + name +
                "\nCapacity: " + capacity +
                "\nEquipment: " + equipment +
                "\nAccessible: " + isAccessible +
                "\nActive: " + active;
    }
}
