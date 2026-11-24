package model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "disciplines1")
public class Discipline {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "house", nullable = false)
    private int hoursCount;

    @ManyToMany(mappedBy = "disciplines")
    private List<Teacher> teachers = new ArrayList<>();

    public Discipline() {}
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getHoursCount() { return hoursCount; }
    public void setHoursCount(int hoursCount) { this.hoursCount = hoursCount; }
    public List<Teacher> getTeachers() { return teachers; }
    public void setTeachers(List<Teacher> teachers) { this.teachers = teachers; }
}