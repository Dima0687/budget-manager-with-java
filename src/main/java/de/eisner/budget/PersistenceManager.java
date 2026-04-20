package de.eisner.budget;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

public class PersistenceManager {

    public void save(Path path, List<String> rows) {
        try {
            Files.write(path, rows);
        } catch (IOException e) {
            System.out.println("Couldn't save data to file : " + path.getFileName() + ". Error: " + e.getMessage());
        }
    }

    public List<String> load(Path path) {
        List<String> allLines = Collections.emptyList();
        try {
            allLines = Files.readAllLines(path);
        } catch (IOException e) {
            System.out.println("Couldn't load saved data! Error: " + e.getMessage());
        }

        return allLines;
    }
}
