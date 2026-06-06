package com.jobportal;

import io.javalin.Javalin;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import com.jobportal.models.User;
import org.hibernate.Session;

public class Main {
    public static void main(String[] args) {
        
        // --- NEW: THE 3 LINES OF HIBERNATE CODE ---
        Configuration config = new Configuration().configure("hibernate.cfg.xml");
        config.addAnnotatedClass(User.class); // This tells Hibernate to look at your User class
        SessionFactory sessionFactory = config.buildSessionFactory();
        System.out.println("✅ Hibernate connected successfully! Database tables are ready.");
        // ------------------------------------------

        // This spins up your Java server on port 7070
        Javalin app = Javalin.create().start(7070);
        
        // Your very first API Route
        app.get("/test", ctx -> {
            ctx.result("Backend server is running perfectly, Saurav!");
        });
        
     // --- USER REGISTRATION API ---
        app.post("/register", ctx -> {
            // 1. Read the JSON sent by the frontend (React or Postman)
            User newUser = ctx.bodyAsClass(User.class);
            
            // 2. Open a connection to MySQL via Hibernate
            var session = sessionFactory.openSession();
            var transaction = session.beginTransaction();
            
            try {
                // 3. Save the user to the database
                session.persist(newUser);
                transaction.commit();
                
                // 4. Send success message back to the frontend
                ctx.status(201).json("User registered successfully!");
            } catch (Exception e) {
                // If email already exists, it will throw an error
                transaction.rollback();
                ctx.status(400).json("Registration failed: Email might already exist.");
            } finally {
                session.close();
            }
        });
    }
}