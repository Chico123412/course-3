package com.university;

import com.university.dao.*;
import com.university.model.*;
import com.university.util.ConnectionManager;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final UserDao       userDao       = new UserDao();
    private static final StudentDao    studentDao    = new StudentDao();
    private static final TeacherDao    teacherDao    = new TeacherDao();
    private static final CourseDao     courseDao     = new CourseDao();
    private static final EnrollmentDao enrollmentDao = new EnrollmentDao();

    public static void main(String[] args) {
        System.out.println("   Університет — JDBC система         ");

        try {

            User loggedIn = login();
            if (loggedIn == null) {
                System.out.println(" Невірний логін або пароль. Вихід.");
                return;
            }
            System.out.println(" Вхід виконано: " + loggedIn);


            System.out.println("\n\n=== CRUD: Викладачі ===");
            demoTeachers();


            System.out.println("\n\n=== CRUD: Студенти ===");
            demoStudents();


            System.out.println("\n\n=== CRUD: Курси ===");
            demoCourses();


            System.out.println("\n\n=== CRUD: Записи на курси (Enrollments) ===");
            demoEnrollments();


            System.out.println("\n\n=== Пошук ===");
            demoSearch();


            System.out.println("\n\n=== ResultSetMetaData: курси студента id=1 ===");
            enrollmentDao.printStudentCoursesWithMeta(1);


            System.out.println("\n=== Метадані таблиці users ===");
            userDao.findAll().forEach(System.out::println);

        } catch (SQLException e) {
            System.err.println("Помилка SQL: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ConnectionManager.close();
        }
    }


    private static User login() throws SQLException {
        Scanner sc = new Scanner(System.in);
        System.out.print("Логін: ");
        String username = sc.nextLine().trim();
        System.out.print("Пароль: ");
        String password = sc.nextLine().trim();
        return userDao.authenticate(username, password);
    }


    private static void demoTeachers() throws SQLException {
        System.out.println("-- Всі викладачі --");
        teacherDao.findAll().forEach(System.out::println);


        Teacher newTeacher = teacherDao.create(
                new Teacher("Тест", "Тестовий", "test@uni.edu", "Тестова кафедра"));
        System.out.println("Додано: " + newTeacher);


        newTeacher.setDepartment("Кафедра тестування");
        teacherDao.update(newTeacher);
        System.out.println("Оновлено: " + teacherDao.findById(newTeacher.getId()));


        teacherDao.delete(newTeacher.getId());
        System.out.println("Видалено викладача id=" + newTeacher.getId());
    }


    private static void demoStudents() throws SQLException {
        System.out.println("-- Всі студенти --");
        studentDao.findAll().forEach(System.out::println);


        Student s = studentDao.create(new Student("Новий", "Студент", "new@student.edu", 1));
        System.out.println("Додано: " + s);


        s.setYear(2);
        studentDao.update(s);
        System.out.println("Оновлено: " + studentDao.findById(s.getId()));


        System.out.println("Студенти 1-го курсу: " + studentDao.findByYear(1));


        studentDao.delete(s.getId());
        System.out.println("Видалено студента id=" + s.getId());
    }


    private static void demoCourses() throws SQLException {
        System.out.println("-- Всі курси --");
        courseDao.findAll().forEach(System.out::println);


        Course c = courseDao.create(new Course("Тестовий курс", "Опис", 2, 1));
        System.out.println("Додано: " + c);


        c.setCredits(4);
        courseDao.update(c);
        System.out.println("Оновлено: " + courseDao.findById(c.getId()));


        System.out.println("Курси викладача id=1: " + courseDao.findByTeacher(1));


        courseDao.delete(c.getId());
        System.out.println("Видалено курс id=" + c.getId());
    }


    private static void demoEnrollments() throws SQLException {
        System.out.println("-- Всі записи --");
        enrollmentDao.findAll().forEach(System.out::println);


        Enrollment e = new Enrollment(2, 3);
        enrollmentDao.create(e);
        System.out.println("Додано: " + e);


        enrollmentDao.updateGrade(e.getId(), new BigDecimal("95.0"));
        System.out.println("Оцінку оновлено: " + enrollmentDao.findById(e.getId()));


        enrollmentDao.delete(e.getId());
        System.out.println("Видалено запис id=" + e.getId());
    }


    private static void demoSearch() throws SQLException {
        System.out.println("Пошук студентів за 'Іва':");
        studentDao.search("Іва").forEach(System.out::println);

        System.out.println("Пошук викладачів за 'інформатики':");
        teacherDao.search("інформатики").forEach(System.out::println);

        System.out.println("Пошук курсів за 'java' (без урахування регістру):");
        courseDao.search("java").forEach(System.out::println);

        System.out.println("Пошук користувачів за 'adm':");
        userDao.searchByUsername("adm").forEach(u ->
                System.out.println("  " + u));
    }
}
