package model;

import java.time.LocalDateTime;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class Event {
    private UUID id;
    private String name;
    private String address;
    private String city;
    private Category category;
    private LocalDateTime startTime;
    private int durationMinutes;
    private String description;
    private final List<UUID> participants = new ArrayList<>();

    public Event(String name, String address, String city, Category category,
                 LocalDateTime startTime, int durationMinutes, String description) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.address = address;
        this.city = city;
        this.category = category;
        this.startTime = startTime;
        this.durationMinutes = durationMinutes <= 0 ? 120 : durationMinutes;
        this.description = description;
    }

    // getters
    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public Category getCategory() { return category; }
    public LocalDateTime getStartTime() { return startTime; }
    public int getDurationMinutes() { return durationMinutes; }
    public String getDescription() { return description; }
    public List<UUID> getParticipants() { return participants; }

    public boolean addParticipant(UUID userId){
        if(!participants.contains(userId)){
            participants.add(userId);
            return true;
        }
        return false;
    }

    public boolean removeParticipant(UUID userId){
        return participants.remove(userId);
    }

    public boolean isOccurringNow(){
        var now = LocalDateTime.now();
        return !now.isBefore(startTime) && now.isBefore(startTime.plusMinutes(durationMinutes));
    }

    public boolean hasPassed(){
        return LocalDateTime.now().isAfter(startTime.plusMinutes(durationMinutes));
    }

    // Serializa para linha de texto (campos de texto em Base64 para evitar delimitadores)
    public String toDataLine(){
        Base64.Encoder enc = Base64.getEncoder();
        StringBuilder sb = new StringBuilder();
        sb.append(id.toString()).append("|");
        sb.append(enc.encodeToString(name.getBytes(StandardCharsets.UTF_8))).append("|");
        sb.append(enc.encodeToString(address.getBytes(StandardCharsets.UTF_8))).append("|");
        sb.append(enc.encodeToString(city.getBytes(StandardCharsets.UTF_8))).append("|");
        sb.append(category.name()).append("|");
        sb.append(startTime.toString()).append("|");
        sb.append(durationMinutes).append("|");
        sb.append(enc.encodeToString(description.getBytes(StandardCharsets.UTF_8))).append("|");
        for (int i=0;i<participants.size();i++){
            sb.append(participants.get(i).toString());
            if(i<participants.size()-1) sb.append(",");
        }
        return sb.toString();
    }

    public static Event fromDataLine(String line) throws Exception {
        String[] parts = line.split("\\|", -1);
        if(parts.length < 9) throw new IllegalArgumentException("Linha inválida: "+line);
        Base64.Decoder dec = Base64.getDecoder();
        UUID id = UUID.fromString(parts[0]);
        String name = new String(dec.decode(parts[1]), StandardCharsets.UTF_8);
        String address = new String(dec.decode(parts[2]), StandardCharsets.UTF_8);
        String city = new String(dec.decode(parts[3]), StandardCharsets.UTF_8);
        Category cat = Category.valueOf(parts[4]);
        LocalDateTime start = LocalDateTime.parse(parts[5]);
        int dur = Integer.parseInt(parts[6]);
        String desc = new String(dec.decode(parts[7]), StandardCharsets.UTF_8);
        Event e = new Event(name, address, city, cat, start, dur, desc);

        // preservar id original (usa reflexão porque o campo é privado e já inicializado)
        try {
            var f = Event.class.getDeclaredField("id");
            f.setAccessible(true);
            f.set(e, id);
        } catch (Exception ex) {
            // se não conseguir, segue com novo id — raro, ok para protótipo
        }

        if(!parts[8].isEmpty()){
            String[] ps = parts[8].split(",");
            for(String s: ps) e.participants.add(UUID.fromString(s));
        }
        return e;
    }

    @Override
    public String toString(){
        return String.format("%s [%s] - %s, %s - %s (%d min) \nDesc: %s \nParticipants: %d",
                name, category.name(), address, city, startTime.toString(), durationMinutes, description, participants.size());
    }
}
