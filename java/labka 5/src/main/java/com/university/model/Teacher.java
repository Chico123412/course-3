package com.university.model;

public class Teacher {
    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String department;

    public Teacher() {}
    public Teacher(String firstName, String lastName, String email, String department) {
        this.firstName  = firstName;
        this.lastName   = lastName;
        this.email      = email;
        this.department = department;
    }

    public int    getId()                    { return id; }
    public void   setId(int id)              { this.id = id; }
    public String getFirstName()             { return firstName; }
    public void   setFirstName(String fn)    { this.firstName = fn; }
    public String getLastName()              { return lastName; }
    public void   setLastName(String ln)     { this.lastName = ln; }
    public String getEmail()                 { return email; }
    public void   setEmail(String e)         { this.email = e; }
    public String getDepartment()            { return department; }
    public void   setDepartment(String dept) { this.department = dept; }

    @Override
    public String toString() {
        return String.format("Teacher{id=%d, name='%s %s', dept='%s'}",
                id, firstName, lastName, department);
    }
}
