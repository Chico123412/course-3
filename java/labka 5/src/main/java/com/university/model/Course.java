package com.university.model;

public class Course {
    private int    id;
    private String title;
    private String description;
    private int    credits;
    private int    teacherId;

    public Course() {}
    public Course(String title, String description, int credits, int teacherId) {
        this.title       = title;
        this.description = description;
        this.credits     = credits;
        this.teacherId   = teacherId;
    }

    public int    getId()                     { return id; }
    public void   setId(int id)               { this.id = id; }
    public String getTitle()                  { return title; }
    public void   setTitle(String t)          { this.title = t; }
    public String getDescription()            { return description; }
    public void   setDescription(String d)    { this.description = d; }
    public int    getCredits()                { return credits; }
    public void   setCredits(int c)           { this.credits = c; }
    public int    getTeacherId()              { return teacherId; }
    public void   setTeacherId(int tid)       { this.teacherId = tid; }

    @Override
    public String toString() {
        return String.format("Course{id=%d, title='%s', credits=%d, teacherId=%d}",
                id, title, credits, teacherId);
    }
}
