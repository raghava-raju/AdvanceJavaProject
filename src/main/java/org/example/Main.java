package org.example;

import org.example.entities.CourseEntity;
import org.example.entities.StudentEntity;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
    import org.hibernate.cfg.Configuration;

import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Configuration config = new Configuration();
        config.configure("hibernate.cfg.xml");

        SessionFactory sessionFactory = config.buildSessionFactory();

        // STEP 1 ✅ INSERT FIRST STUDENT + NEW COURSES
        Session session = sessionFactory.openSession();
        Transaction tx1 = session.beginTransaction();

        CourseEntity course1 = new CourseEntity();
        course1.setCourseName("Java");
        CourseEntity course2 = new CourseEntity();
        course2.setCourseName("Hibernate");

        StudentEntity student1 = new StudentEntity();
        student1.setName("Raghava");
        student1.setEmail("raghava@test.com");
        student1.setCourses(Arrays.asList(course1, course2));

        session.persist(student1);
        tx1.commit();
        session.close();
        System.out.println("✅ Student1 and new courses inserted.");

        // STEP 2 ✅ ADD ANOTHER STUDENT USING EXISTING COURSES
        Session session2 = sessionFactory.openSession();
        Transaction tx2 = session2.beginTransaction();

        List<CourseEntity> existingCourses = session2.createQuery("from CourseEntity", CourseEntity.class).list();

        StudentEntity student2 = new StudentEntity();
        student2.setName("Mahesh");
        student2.setEmail("mahesh@test.com");
        student2.setCourses(existingCourses);

        session2.persist(student2);
        tx2.commit();
        session2.close();
        System.out.println("✅ Student2 assigned to existing courses.");

        // STEP 3 ✅ READ USING HQL
        Session session3 = sessionFactory.openSession();
        List<StudentEntity> students = session3.createQuery("from StudentEntity", StudentEntity.class).list();
        System.out.println("\n✅ Students from DB:");
        for (StudentEntity s : students) {
            System.out.println("ID: " + s.getId() + ", Name: " + s.getName() + ", Email: " + s.getEmail());
        }

        List<CourseEntity> courses = session3.createQuery("from CourseEntity", CourseEntity.class).list();
        System.out.println("\n✅ Courses from DB:");
        for (CourseEntity c : courses) {
            System.out.println("ID: " + c.getId() + ", Name: " + c.getCourseName());
        }
        session3.close();

        // STEP 4 ✅ UPDATE STUDENT
        Session session4 = sessionFactory.openSession();
        Transaction tx4 = session4.beginTransaction();

        StudentEntity studentToUpdate = session4.get(StudentEntity.class, student1.getId());
        studentToUpdate.setEmail("updated_raghava@test.com");
        session4.persist(studentToUpdate);

        tx4.commit();
        session4.close();
        System.out.println("✅ Student email updated.");

        // STEP 5 ✅ DELETE OPERATION
        Session session5 = sessionFactory.openSession();
        Transaction tx5 = session5.beginTransaction();

        StudentEntity studentToDelete = session5.get(StudentEntity.class, student2.getId());
        session5.remove(studentToDelete);

        tx5.commit();
        session5.close();
        System.out.println("✅ Student2 deleted from DB.");

        // STEP 6 ✅ LAZY LOADING EXAMPLE
        Session session6 = sessionFactory.openSession();
        StudentEntity lazyStudent = session6.find(StudentEntity.class, student1.getId());
        System.out.println("\n✅ Lazy fetch student: " + lazyStudent.getName());
        System.out.println("Accessing courses now...");
        lazyStudent.getCourses().forEach(c -> System.out.println(c.getCourseName()));

        session6.close();
        sessionFactory.close();
        System.out.println("\n✅ All operations completed successfully!");
    }
}
