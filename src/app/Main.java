package app;

import model.*;
import service.*;

import java.time.LocalDateTime;
import java.util.*;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final String EVENTS_FILE = "events.data";

    private static final Map<String, User> usersByEmail = new HashMap<>();
    private static User currentUser = null;

    public static void main(String[] args) {
        EventRepository repo = new EventRepository(EVENTS_FILE);
        EventManager eventManager = new EventManager(repo);
        DeliveryService delivery = new DeliveryService();

        System.out.println("=== Delivery + Eventos (Console) ===");
        System.out.println("Carregados " + eventManager.getAllEvents().size() + " eventos de " + EVENTS_FILE);

        loop(eventManager, delivery);
    }

    private static void loop(EventManager em, DeliveryService ds){
        while(true){
            if(currentUser == null){
                System.out.println("\n=== Menu Principal ===");
                System.out.println("1) Registrar usuário");
                System.out.println("2) Login");
                System.out.println("3) Listar todos eventos");
                System.out.println("0) Sair");
                System.out.print("Opção: ");
                String opt = sc.nextLine().trim();
                switch(opt){
                    case "1": registerUser(ds); break;
                    case "2": login(em); break;
                    case "3": listAllEvents(em); break;
                    case "0": System.out.println("Tchau"); System.exit(0); break;
                    default: System.out.println("Inválido");
                }
            } else {
                userMenu(em, ds);
            }
        }
    }

    private static void registerUser(DeliveryService ds){
        System.out.println("\n== Registrar Usuário ==");
        System.out.print("Nome: "); String name = sc.nextLine().trim();
        System.out.print("Email: "); String email = sc.nextLine().trim().toLowerCase();
        System.out.print("Telefone: "); String phone = sc.nextLine().trim();
        System.out.print("Cidade: "); String city = sc.nextLine().trim();
        System.out.print("Endereço: "); String addr = sc.nextLine().trim();

        if(usersByEmail.containsKey(email)){ System.out.println("Email já cadastrado."); return; }
        User u = ds.registerUser(name, email, phone, city, addr);
        usersByEmail.put(email, u);
        System.out.println("Usuário cadastrado: " + u);
    }

    private static void login(EventManager em){
        System.out.print("Email: "); String email = sc.nextLine().trim().toLowerCase();
        User u = usersByEmail.get(email);
        if(u == null){ System.out.println("Usuário não encontrado. Cadastre-se."); return; }
        currentUser = u;
        System.out.println("Bem-vindo, " + currentUser.getName());

        // Notificações: eventos ocorrendo agora e próximos 24h na cidade do usuário
        List<Event> occNow = em.getAllEvents().stream()
                .filter(e -> e.getCity().equalsIgnoreCase(currentUser.getCity()))
                .filter(Event::isOccurringNow).toList();
        if(!occNow.isEmpty()){
            System.out.println("\n*** Notificação: eventos ocorrendo AGORA em " + currentUser.getCity() + ":");
            occNow.forEach(e -> System.out.println(" - " + e.getName() + " às " + e.getStartTime()));
        }

        List<Event> next24 = em.getAllEvents().stream()
                .filter(e -> e.getCity().equalsIgnoreCase(currentUser.getCity()))
                .filter(e -> {
                    var now = LocalDateTime.now();
                    var until = now.plusHours(24);
                    return (e.getStartTime().isAfter(now) || e.isOccurringNow()) && e.getStartTime().isBefore(until);
                }).sorted(Comparator.comparing(Event::getStartTime)).toList();
        if(!next24.isEmpty()){
            System.out.println("\nEventos nas próximas 24h:");
            next24.forEach(e -> System.out.println(" - " + e.getName() + " às " + e.getStartTime()));
        }
    }

    private static void userMenu(EventManager em, DeliveryService ds) {
        System.out.println("\n=== Menu Usuário (" + currentUser.getName() + ") ===");
        System.out.println("1) Criar evento");
        System.out.println("2) Listar eventos por cidade (ordenado por proximidade)");
        System.out.println("3) Listar todos eventos");
        System.out.println("4) Participar de evento");
        System.out.println("5) Cancelar participação");
        System.out.println("6) Meus eventos confirmados");
        System.out.println("7) Salvar eventos");
        System.out.println("8) Recursos Delivery");
        System.out.println("9) Logout");
        System.out.print("Opção: ");
        String opt = sc.nextLine().trim();
        switch(opt){
            case "1": createEvent(em); break;
            case "2": listEventsByCity(em, currentUser.getCity()); break;
            case "3": listAllEvents(em); break;
            case "4": participate(em); break;
            case "5": cancelParticipation(em); break;
            case "6": listMyEvents(em); break;
            case "7": em.save(); System.out.println("Eventos salvos."); break;
            case "8": deliveryMenu(ds); break;
            case "9": currentUser = null; System.out.println("Logout."); break;
            default: System.out.println("Inválido");
        }
    }

    private static void createEvent(EventManager em){
        try {
            System.out.println("\n== Criar Evento ==");
            System.out.print("Nome: "); String name = sc.nextLine().trim();
            System.out.print("Endereço: "); String addr = sc.nextLine().trim();
            System.out.print("Cidade: "); String city = sc.nextLine().trim();
            System.out.println("Categorias: FESTA, ESPORTES, SHOW, CONFERENCIA, FEIRA, OUTROS");
            System.out.print("Categoria: "); String catStr = sc.nextLine().trim().toUpperCase();
            Category cat = Category.valueOf(catStr);
            System.out.print("Data e hora (formato ISO: YYYY-MM-DDTHH:MM) ex: 2025-09-20T19:30 : ");
            String dt = sc.nextLine().trim();
            LocalDateTime start = LocalDateTime.parse(dt);
            System.out.print("Duração (minutos, padrão 120): ");
            String durS = sc.nextLine().trim();
            int dur = durS.isEmpty()?120:Integer.parseInt(durS);
            System.out.print("Descrição: "); String desc = sc.nextLine().trim();

            Event e = new Event(name, addr, city, cat, start, dur, desc);
            em.addEvent(e);
            System.out.println("Evento criado: " + e.getName());
        } catch (Exception ex) {
            System.out.println("Erro ao criar evento: " + ex.getMessage());
        }
    }

    private static void listEventsByCity(EventManager em, String city){
        System.out.println("\nEventos em " + city + ":");
        var li = em.getNearbyByTime(city);
        if(li.isEmpty()){ System.out.println("Nenhum evento."); return; }
        int i=1;
        for(Event e : li){
            System.out.println((i++) + ") " + e.getName() + " - " + e.getStartTime() +
                    (e.isOccurringNow()? " (OCORRENDO AGORA)" : (e.hasPassed()? " (JÁ OCORREU)" : "")));
        }
    }

    private static void listAllEvents(EventManager em){
        System.out.println("\n== Todos os eventos ==");
        var li = em.getAllEvents();
        if(li.isEmpty()){ System.out.println("Nenhum evento cadastrado."); return; }
        int i=1;
        for(Event e : li){
            System.out.println((i++) + ") " + e.getName() + " - " + e.getCity() + " - " + e.getStartTime() +
                    (e.isOccurringNow()? " (OCORRENDO)" : (e.hasPassed()? " (PASSOU)" : "")));
        }
    }

    private static void participate(EventManager em){
        System.out.print("Digite parte do nome do evento para buscar: ");
        String q = sc.nextLine().trim().toLowerCase();
        var matches = em.getAllEvents().stream().filter(e -> e.getName().toLowerCase().contains(q)).toList();
        if(matches.isEmpty()){ System.out.println("Nenhum evento."); return; }
        for(int i=0;i<matches.size();i++){
            System.out.println((i+1) + ") " + matches.get(i).getName() + " - " + matches.get(i).getStartTime());
        }
        System.out.print("Escolha número: ");
        int sel = Integer.parseInt(sc.nextLine()) - 1;
        if(sel<0 || sel>=matches.size()){ System.out.println("Inválido"); return; }
        Event chosen = matches.get(sel);
        boolean ok = em.registerParticipation(currentUser.getId(), chosen.getId());
        System.out.println(ok? "Presença confirmada em: " + chosen.getName() : "Já estava inscrito.");
    }

    private static void cancelParticipation(EventManager em){
        var mine = em.getUserParticipations(currentUser.getId());
        if(mine.isEmpty()){ System.out.println("Sem participações."); return; }
        for(int i=0;i<mine.size();i++){
            System.out.println((i+1) + ") " + mine.get(i).getName() + " - " + mine.get(i).getStartTime());
        }
        System.out.print("Escolha para cancelar: ");
        int sel = Integer.parseInt(sc.nextLine()) - 1;
        if(sel<0 || sel>=mine.size()){ System.out.println("Inválido"); return; }
        boolean ok = em.cancelParticipation(currentUser.getId(), mine.get(sel).getId());
        System.out.println(ok? "Cancelado." : "Erro ao cancelar.");
    }

    private static void listMyEvents(EventManager em){
        var mine = em.getUserParticipations(currentUser.getId());
        if(mine.isEmpty()){ System.out.println("Nenhum evento confirmado."); return; }
        System.out.println("Seus eventos confirmados:");
        mine.forEach(e -> System.out.println(" - " + e.getName() + " às " + e.getStartTime() + (e.isOccurringNow()? " (OCORRENDO)" : "")));
    }

    // Delivery menu (simples)
    private static void deliveryMenu(DeliveryService ds){
        System.out.println("\n== DELIVERY ==");
        System.out.println("1) Listar restaurantes");
        System.out.println("2) Fazer pedido");
        System.out.println("3) Meus pedidos");
        System.out.print("Opção: ");
        String opt = sc.nextLine().trim();
        switch(opt){
            case "1":
                var restos = ds.getRestaurants();
                for(int i=0;i<restos.size();i++) System.out.println((i+1)+") "+restos.get(i));
                break;
            case "2":
                var rlist = ds.getRestaurants();
                for(int i=0;i<rlist.size();i++) System.out.println((i+1)+") "+rlist.get(i));
                System.out.print("Escolha restaurante (número): ");
                int sel = Integer.parseInt(sc.nextLine()) - 1;
                if(sel < 0 || sel >= rlist.size()){ System.out.println("Inválido"); return; }
                var r = rlist.get(sel);
                var order = ds.createOrder(currentUser.getId(), r.getId());
                while(true){
                    System.out.println("Cardápio:");
                    for(int j=0;j<r.getMenu().size();j++) System.out.println((j+1)+") "+r.getMenu().get(j));
                    System.out.print("Escolha item (n para terminar): ");
                    String s = sc.nextLine().trim();
                    if(s.equalsIgnoreCase("n")) break;
                    int itemIdx = Integer.parseInt(s)-1;
                    if(itemIdx < 0 || itemIdx >= r.getMenu().size()){ System.out.println("Inválido"); continue;}
                    System.out.print("Quantidade: ");
                    int q = Integer.parseInt(sc.nextLine());
                    order.addItem(r.getMenu().get(itemIdx), q);
                }
                System.out.println("Pedido criado:\n" + order);
                System.out.print("Marcar entregue agora? (s/n): ");
                if(sc.nextLine().trim().equalsIgnoreCase("s")) ds.markAsDelivered(order.getId());
                break;
            case "3":
                var my = ds.getOrdersByUser(currentUser.getId());
                if(my.isEmpty()){ System.out.println("Nenhum pedido."); return; }
                my.forEach(System.out::println);
                break;
            default:
                System.out.println("Inválido");
        }
    }
}
