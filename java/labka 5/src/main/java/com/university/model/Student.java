package com.university.model;

public class Student {
    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private int year;

    public Student() {}
    public Student(String firstName, String lastName, String email, int year) {
        this.firstName = firstName;
        this.lastName  = lastName;
        this.email     = email;
        this.year      = year;
    }

    public int    getId()                  { return id; }
    public void   setId(int id)            { this.id = id; }
    public String getFirstName()           { return firstName; }
    public void   setFirstName(String fn)  { this.firstName = fn; }
    public String getLastName()            { return lastName; }
    public void   setLastName(String ln)   { this.lastName = ln; }
    public String getEmail()               { return email; }
    public void   setEmail(String e)       { this.email = e; }
    public int    getYear()                { return year; }
    public void   setYear(int y)           { this.year = y; }

    @Override
    public String toString() {
        return String.format("Student{id=%d, name='%s %s', email='%s', year=%d}",
                id, firstName, lastName, email, year);
    }
}
