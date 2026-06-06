package com.jobportal;

import io.javalin.Javalin;

public class Main {
    public static void main(String[] args) {
        // This spins up your Java server on port 8080
        Javalin app = Javalin.create().start(8080);
        
        // Your very first API Route
        app.get("/test", ctx -> {
            ctx.result("Backend server is running perfectly, Saurabh!");
        });
    }
}