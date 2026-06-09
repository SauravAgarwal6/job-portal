package com.jobportal;

import io.javalin.Javalin;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import com.jobportal.models.Application;
import com.jobportal.models.Job;
import com.jobportal.models.User;

import java.util.List;

import org.hibernate.Session;
import org.mindrot.jbcrypt.BCrypt;

public class Main {
    public static void main(String[] args) {
        
        // --- NEW: THE 3 LINES OF HIBERNATE CODE ---
        Configuration config = new Configuration().configure("hibernate.cfg.xml");
        config.addAnnotatedClass(User.class);
        config.addAnnotatedClass(Job.class);
        config.addAnnotatedClass(Application.class);// This tells Hibernate to look at your User class
        SessionFactory sessionFactory = config.buildSessionFactory();
        System.out.println("✅ Hibernate connected successfully! Database tables are ready.");
        // ------------------------------------------
        
        // This spins up your Java server on port 7070
     // This spins up your Java server AND allows your React app to talk to it
        Javalin app = Javalin.create(javalinConfig -> {
            javalinConfig.bundledPlugins.enableCors(cors -> {
                cors.addRule(it -> it.anyHost());
            });
        }).start(7070);
        
        // Your very first API Route
        app.get("/test", ctx -> {
            ctx.result("Backend server is running perfectly, Saurav!");
        });
        
     // --- USER REGISTRATION API (SECURED) ---
        app.post("/register", ctx -> {
            User newUser = ctx.bodyAsClass(User.class);
            
            // HASH THE PASSWORD: Turn plain text into a secure cryptographic string
            String hashedPassword = BCrypt.hashpw(newUser.getPassword(), BCrypt.gensalt());
            newUser.setPassword(hashedPassword); // Overwrite the plain text password
            
            var session = sessionFactory.openSession();
            var transaction = session.beginTransaction();
            
            try {
                session.persist(newUser);
                transaction.commit();
                ctx.status(201).json("User registered successfully with secure password!");
            } catch (Exception e) {
                transaction.rollback();
                ctx.status(400).json("Registration failed: Email might already exist.");
            } finally {
                session.close();
            }
        });

        // --- USER LOGIN API (SECURED) ---
        app.post("/login", ctx -> {
            User loginCredentials = ctx.bodyAsClass(User.class);
            var session = sessionFactory.openSession();
            
            try {
                User dbUser = session.createQuery("FROM User WHERE email = :email", User.class)
                                     .setParameter("email", loginCredentials.getEmail())
                                     .uniqueResult();
                
                // VERIFY HASH: You cannot "decrypt" a bcrypt hash. 
                // Instead, BCrypt re-hashes the incoming login password using the original salt and compares them.
                if (dbUser != null && BCrypt.checkpw(loginCredentials.getPassword(), dbUser.getPassword())) {
                    ctx.status(200).json("Login successful! Welcome back, " + dbUser.getRole());
                } else {
                    ctx.status(401).json("Invalid email or password.");
                }
                
            } catch (Exception e) {
            	e.printStackTrace();
                ctx.status(500).json("Server error during login.");
            } finally {
                session.close();
            }
        });
        
     // --- POST A NEW JOB API (For Recruiters) ---
        app.post("/jobs", ctx -> {
            Job newJob = ctx.bodyAsClass(Job.class);
            var session = sessionFactory.openSession();
            var transaction = session.beginTransaction();
            
            try {
                session.persist(newJob);
                transaction.commit();
                ctx.status(201).json("Job posted successfully!");
            } catch (Exception e) {
                e.printStackTrace();
                transaction.rollback();
                ctx.status(500).json("Server error while posting job.");
            } finally {
                session.close();
            }
        });

        // --- FETCH ALL JOBS API (For Candidates) ---
        app.get("/jobs", ctx -> {
            var session = sessionFactory.openSession();
            
            try {
                // HQL Query to grab every single job from the database
                List<Job> allJobs = session.createQuery("FROM Job", Job.class).list();
                ctx.status(200).json(allJobs);
            } catch (Exception e) {
                e.printStackTrace();
                ctx.status(500).json("Server error while fetching jobs.");
            } finally {
                session.close();
            }
        });
     // --- APPLY FOR A JOB API ---
        app.post("/apply", ctx -> {
            Application newApplication = ctx.bodyAsClass(Application.class);
            var session = sessionFactory.openSession();
            var transaction = session.beginTransaction();
            
            try {
                session.persist(newApplication);
                transaction.commit();
                ctx.status(201).json("Application submitted successfully!");
            } catch (Exception e) {
                e.printStackTrace();
                transaction.rollback();
                ctx.status(500).json("Server error while submitting application.");
            } finally {
                session.close();
            }
        });
    }
}