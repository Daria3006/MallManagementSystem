package com.example.mallmanagementsystem;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;

@SpringBootApplication
public class MallManagementSystemApplication {

    public static final String PROFILE_MEMORY = "memory";
    public static final String PROFILE_FILE = "file";
    public static final String PROFILE_MYSQL = "mysql";

    private static final String PROP_SELECTED_PROFILE = "app.selected.profile";

    public static void main(String[] args) throws IOException {
        String profile = System.getProperty(PROP_SELECTED_PROFILE);
        boolean isRestart = Thread.currentThread().getName().contains("restartedMain");

        if (profile == null || profile.isBlank()) {
            profile = promptProfile();
            System.setProperty(PROP_SELECTED_PROFILE, profile);
            if (!isRestart) {
                System.out.println("Starting with profile: " + profile);
            }
        }

        String normalizedProfile = profile.trim();
        System.setProperty("spring.profiles.active", normalizedProfile);

        ConfigurableApplicationContext context = new SpringApplicationBuilder(MallManagementSystemApplication.class)
                .profiles(normalizedProfile)
                .run(args);

    }

    private static String promptProfile() throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        while (true) {
            System.out.print("Choose profile (1 = memory, 2 = file, 3 = mysql): ");
            System.out.flush();

            String line = reader.readLine();

            switch (line.replaceAll("[^123]", "")) {
                case "1" -> {
                    return PROFILE_MEMORY;
                }
                case "2" -> {
                    return PROFILE_FILE;
                }
                case "3" -> {
                    return PROFILE_MYSQL;
                }
                default -> System.out.println("Invalid input. Enter 1, 2, or 3.");
            }
        }
    }
}