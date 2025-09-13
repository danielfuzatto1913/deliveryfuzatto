package service;

import model.Event;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class EventRepository {
    private final Path file;

    public EventRepository(String path) {
        this.file = Paths.get(path);
        try {
            if(!Files.exists(file)){
                Files.createFile(file);
            }
        } catch (IOException e){
            System.err.println("Erro criando events.data: " + e.getMessage());
        }
    }

    public List<Event> loadAll() {
        List<Event> events = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(file)) {
            String line;
            while ((line = br.readLine()) != null) {
                if(line.trim().isEmpty()) continue;
                try {
                    events.add(Event.fromDataLine(line));
                } catch (Exception ex) {
                    System.err.println("Linha de evento inválida: " + ex.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Erro lendo events.data: " + e.getMessage());
        }
        return events;
    }

    public void saveAll(List<Event> events) {
        try (BufferedWriter bw = Files.newBufferedWriter(file)) {
            for (Event e : events) {
                bw.write(e.toDataLine());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Erro salvando events.data: " + e.getMessage());
        }
    }
}
