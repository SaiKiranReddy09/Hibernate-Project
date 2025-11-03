package com.example.HibernateFullDemoProject;

import com.model.Student;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class App {

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println(" Welcome to Hibernate CRUD System");

        while (true) {
            try {
                System.out.println("===== MENU =====");
                System.out.println("1. Create Student");
                System.out.println("2. Read Student by ID");
                System.out.println("3. Read All Students");
                System.out.println("4. Update Student");
                System.out.println("5. Delete Student");
                System.out.println("6. Exit");
                System.out.print("Enter your choice: ");

                int choice = sc.nextInt();
                sc.nextLine(); // consume newline

                switch (choice) {
                    case 1 : createStudent();
                    break;
                    case 2 :readStudentById();
                    break;
                    case 3 : readAllStudents();
                    break;
                    
                    case 4 : updateStudent();
                    break;
                    case 5 : deleteStudent();
                    break;
                    case 6 : {
                        HibernateUtil.shutdown();
                        System.out.println(" Exiting safely...");
                        System.exit(0);
                    }
                    break;
                    default : System.out.println(" Invalid choice. Please enter a number between 1 and 6.");
                }
            } catch (InputMismatchException e) {
                System.out.println(" Invalid input! Please enter numbers only.");
                sc.nextLine(); // clear invalid input
            } catch (Exception e) {
                System.out.println(" Unexpected error: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    // ---------------------- CREATE ----------------------
    private static void createStudent() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            System.out.print("Enter student name: ");
            String name = sc.nextLine().trim();
            System.out.print("Enter student email: ");
            String email = sc.nextLine().trim();

            if (name.isEmpty() || email.isEmpty()) {
                System.out.println(" Name or Email cannot be empty!");
                return;
            }

            Student student = new Student(name, email);
            session.persist(student);
            tx.commit();

            System.out.println(" Student created successfully!");
        } catch (Exception e) {
            System.out.println(" Failed to create student: " + e.getMessage());
        }
    }

    // ---------------------- READ BY ID ----------------------
    private static void readStudentById() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            System.out.print("Enter student ID: ");
            int id = safeIntInput();

            Student student = session.get(Student.class, id);
            if (student != null) {
                System.out.println(" Student found: " + student);
            } else {
                System.out.println(" Student not found with ID: " + id);
            }
        }
    }

    // ---------------------- READ ALL ----------------------
    private static void readAllStudents() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Student> students = session.createQuery("from Student", Student.class).list();

            if (students.isEmpty()) {
                System.out.println(" No students found in the database!");
            } else {
                System.out.println("\n--- All Students ---");
                students.forEach(System.out::println);
            }
        } catch (Exception e) {
            System.out.println(" Error fetching students: " + e.getMessage());
        }
    }

    // ---------------------- UPDATE ----------------------
    private static void updateStudent() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            System.out.print("Enter student ID to update: ");
            int id = safeIntInput();

            Student student = session.get(Student.class, id);
            if (student == null) {
                System.out.println(" No student found with ID: " + id);
                return;
            }

            System.out.print("Enter new name (leave blank to keep same): ");
            String name = sc.nextLine().trim();
            System.out.print("Enter new email (leave blank to keep same): ");
            String email = sc.nextLine().trim();

            if (!name.isEmpty()) student.setName(name);
            if (!email.isEmpty()) student.setEmail(email);

            session.update(student);
            tx.commit();
            System.out.println(" Student updated successfully!");
           
        } catch (Exception e) {
            System.out.println(" Failed to update student: " + e.getMessage());
        }
    }

    // ---------------------- DELETE ----------------------
    private static void deleteStudent() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            System.out.print("Enter student ID to delete: ");
            int id = safeIntInput();

            Student student = session.get(Student.class, id);
            if (student != null) {
                session.remove(student);
                tx.commit();
                System.out.println(" Student deleted successfully!");
            } else {
                System.out.println(" Student not found with ID: " + id);
            }
        } catch (Exception e) {
            System.out.println(" Error deleting student: " + e.getMessage());
        }
    }

    // ---------------------- SAFE INPUT ----------------------
    private static int safeIntInput() {
        while (true) {
            try {
                int value = sc.nextInt();
                sc.nextLine();
                return value;
            } catch (InputMismatchException e) {
                System.out.print(" Please enter a valid number: ");
                sc.nextLine();
            }
        }
    }
}
