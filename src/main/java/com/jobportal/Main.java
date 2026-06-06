package com.jobportal;

import io.javalin.Javalin;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import com.jobportal.models.User;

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
            ctx.result("Backend server is running perfectly, Saurabh!");
        });
    }
}