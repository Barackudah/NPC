/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package npc.store;

import npc.model.User;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class CsvUserStore {

    private final Path csvPath;

    // формат даты (можешь поменять)
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public CsvUserStore(String absolutePath) {
        this.csvPath = Paths.get(absolutePath);
        ensureFileExists();
    }

    private void ensureFileExists() {
        try {
            if (!Files.exists(csvPath)) {
                Files.createDirectories(csvPath.getParent());
                Files.write(csvPath,
                        List.of("ID,Username,Password,Email,Role,Date Of Creation"),
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE);
            }
        } catch (IOException e) {
            throw new RuntimeException("Cannot create Users.csv: " + e.getMessage(), e);
        }
    }

    public synchronized User findUser(String username) {
        List<User> users = readAll();
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    public synchronized boolean addUser(String username, String password, String email) {
        // проверка на существование
        if (findUser(username) != null) return false;

        List<User> users = readAll();
        int nextId = users.stream().mapToInt(User::getId).max().orElse(0) + 1;

        String role = "User";
        String created = LocalDateTime.now().format(DT);

        // ⚠️ В прототипе пароль в открытом виде (ок для задания)
        String line = nextId + "," + escape(username) + "," + escape(password) + "," + escape(email) + "," + role + "," + escape(created);

        try {
            Files.writeString(csvPath, System.lineSeparator() + line,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.APPEND);
            return true;
        } catch (IOException e) {
            throw new RuntimeException("Cannot write Users.csv: " + e.getMessage(), e);
        }
    }

    private List<User> readAll() {
        try {
            List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
            List<User> out = new ArrayList<>();

            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) continue;
                if (i == 0 && line.startsWith("ID,")) continue; // header

                String[] parts = splitCsvLine(line);
                if (parts.length < 6) continue;

                int id = safeInt(parts[0]);
                String username = unescape(parts[1]);
                String password = unescape(parts[2]);
                String email = unescape(parts[3]);
                String role = unescape(parts[4]);
                String createdAt = unescape(parts[5]);

                out.add(new User(id, username, password, email, role, createdAt));
            }
            return out;
        } catch (IOException e) {
            throw new RuntimeException("Cannot read Users.csv: " + e.getMessage(), e);
        }
    }

    // Минимальная поддержка "запятых" в значениях: берём в кавычки при необходимости
    private static String escape(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private static String unescape(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            s = s.substring(1, s.length() - 1).replace("\"\"", "\"");
        }
        return s;
    }

    // Простейший CSV split: поддержка кавычек
    private static String[] splitCsvLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    cur.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }

    private static int safeInt(String s) {
        try { return Integer.parseInt(s.trim()); }
        catch (Exception e) { return 0; }
    }
}

