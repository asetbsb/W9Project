package org.example.model;
public class Student {
    private int id;
    private String name;
    private String groupName;   // EASY schema uses text group_name
    private boolean attended;

    public Student(int id, String name, String groupName, boolean attended) {
        this.id = id;
        this.name = name;
        this.groupName = groupName;
        this.attended = attended;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getGroupName() { return groupName; }
    public boolean isAttended() { return attended; }
}

