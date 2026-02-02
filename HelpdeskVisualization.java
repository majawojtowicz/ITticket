import processing.event.MouseEvent;
import processing.core.PApplet;

import java.util.*;

public class HelpdeskVisualization extends PApplet {

    private TicketService service;
    private int selectedIndex = 0;

    private boolean creatingTicket = false;
    private int formField = 0; // 0-title, 1-desc, 2-priority, 3-category

    private String newTitle = "";
    private String newDesc = "";
    private String newPriority = "P3";
    private String newCategory = "GENERAL";
    private int[] colScroll;     // scroll per column
    private int cardH = 70;
    private int cardGap = 10;
    private int headerH = 35;
    private final String[] columns = {"NEW", "IN_PROGRESS", "WAITING_FOR_CLIENT", "RESOLVED", "CLOSED"};

    // strategia t
    private int strategyIndex = 0;
    private List<AssignmentStrategy> strategies;


    public void settings() {
        size(1200, 700);
    }

    public void setup() {
        textFont(createFont("Arial", 14));
        smooth();

        colScroll = new int[columns.length];

        // agenci
        List<String> agents = List.of(
                "Ala", "Bartek", "Celina", "Dawid", "Ewa", "Filip", "Gosia", "Hubert"
        );

        // Skill mapa
        Map<String, String> skills = new HashMap<>();
        skills.put("NETWORK",  "Dawid");
        skills.put("HARDWARE", "Ewa");
        skills.put("ACCOUNT",  "Gosia");
        skills.put("SOFTWARE", "Filip");
        skills.put("SECURITY", "Hubert");
        skills.put("GENERAL",  "Ala");

        AssignmentStrategy skillBased = new SkillBasedAssignmentStrategy(skills);
        service = new TicketService(agents, skillBased);

        strategies = List.of(
                skillBased,
                new LeastLoadedAssignmentStrategy(service)
        );
        applyStrategy(0); // start: SkillBased

        // Demo tickets
        Ticket t1 = service.createTicket("VPN nie działa", "Brak połączenia z VPN od rana", "P2");
        t1.changeCategory("NETWORK");

        Ticket t2 = service.createTicket("Drukarka offline", "Nie drukuje na 3 piętrze", "P3");
        t2.changeCategory("HARDWARE");

        Ticket t3 = service.createTicket("Reset hasła", "Użytkownik nie pamięta hasła", "P3");
        t3.changeCategory("ACCOUNT");

        Ticket t4 = service.createTicket("Nie działa Teams", "Nie da się dołączyć do spotkania", "P2");
        t4.changeCategory("SOFTWARE");

        Ticket t5 = service.createTicket("Podejrzany mail", "Phishing - link do logowania", "P1");
        t5.changeCategory("SECURITY");

        Ticket t6 = service.createTicket("Wi‑Fi zrywa", "Rozłącza co kilka minut", "P2");
        t6.changeCategory("NETWORK");

        Ticket t7 = service.createTicket("Monitor mruga", "Mruga obraz na HDMI", "P3");
        t7.changeCategory("HARDWARE");

        Ticket t8 = service.createTicket("Brak uprawnień", "Nie mogę wejść do folderu na dysku", "P2");
        t8.changeCategory("ACCOUNT");

        Ticket t9 = service.createTicket("Aktualizacja aplikacji", "Błąd instalacji 0x800...", "P3");
        t9.changeCategory("SOFTWARE");

        Ticket t10 = service.createTicket("Antywirus blokuje", "Fałszywy alarm przy uruchomieniu", "P2");
        t10.changeCategory("SECURITY");

        // od 1 idzie ticketa
        selectedIndex = 0;
    }


    public void draw() {
        background(245);

        try {
            drawHeader();
            drawBoard();
            drawRightPanel();
            drawHelp();
        } catch (Exception ex) {
            fill(0);
            textSize(16);
            text("Runtime error: " + ex.getClass().getSimpleName(), 20, 40);
            textSize(12);
            text(String.valueOf(ex.getMessage()), 20, 60);
            ex.printStackTrace();
        }

        if (creatingTicket) {
            drawCreateTicketForm();
        }

    }

    private void drawCreateTicketForm() {
        fill(0, 180);
        rect(0, 0, width, height);

        fill(255);
        rect(width/2 - 250, height/2 - 180, 500, 360, 12);

        fill(20);
        textSize(16);
        text("Create new ticket", width/2 - 200, height/2 - 140);

        textSize(13);
        drawField("Title", newTitle, 0, height/2 - 90);
        drawField("Description", newDesc, 1, height/2 - 40);
        drawField("Priority (P1/P2/P3)", newPriority, 2, height/2 + 10);
        drawField("Category", newCategory, 3, height/2 + 60);

        textSize(11);
        fill(80);
        text("ENTER = create   ESC = cancel   TAB = next field",
                width/2 - 200, height/2 + 120);
    }

    private void drawField(String label, String value, int idx, int y) {
        fill(20);
        text(label, width/2 - 200, y);

        if (formField == idx) {
            stroke(60, 120, 255);
            strokeWeight(2);
        } else {
            stroke(180);
            strokeWeight(1);
        }

        fill(245);
        rect(width/2 - 200, y + 8, 400, 28, 6);

        fill(20);
        text(value + (formField == idx ? "|" : ""), width/2 - 190, y + 28);
        noStroke();
    }


    private void applyStrategy(int idx) {
        if (strategies == null || strategies.isEmpty()) return;
        strategyIndex = Math.floorMod(idx, strategies.size());
        service.setAssignmentStrategy(strategies.get(strategyIndex));
    }


    private void drawHeader() {
        fill(20);
        textSize(18);
        text("Helpdesk Ticketing — Kanban (Processing)", 20, 28);
        textSize(12);
        text("Selected ticket: " + (service.allTickets().isEmpty() ? "-" : service.allTickets().get(selectedIndex).getId()), 20, 48);
        text("Assignment strategy: " + service.getAssignmentStrategyName() + " (press T)", 20, 64);
    }

    private void drawBoard() {
        int boardX = 20;
        int boardY = 70;
        int boardW = 820;
        int boardH = height - 90;

        int colW = boardW / columns.length;

        // kolumny
        for (int i = 0; i < columns.length; i++) {
            int x = boardX + i * colW;
            fill(230);
            rect(x, boardY, colW - 10, boardH, 12);

            fill(30);
            textSize(14);
            text(columns[i], x + 10, boardY + 22);
        }

        // tickety w kolumnach
        Map<String, Integer> yOffset = new HashMap<>();
        for (String c : columns) yOffset.put(c, 0);

        List<Ticket> all = service.allTickets();
        for (int ti = 0; ti < all.size(); ti++) {
            Ticket t = all.get(ti);
            String st = t.getState();
            int colIdx = indexOf(columns, st);
            if (colIdx < 0) continue;

            int x = boardX + colIdx * colW + 10;
            int y = boardY + headerH + yOffset.get(st) - (colScroll != null ? colScroll[colIdx] : 0);
            int w = colW - 30;
            int h = 70;

            boolean selected = (ti == selectedIndex);

            if (selected) {
                stroke(0);
                strokeWeight(2);
            } else {
                stroke(180);
                strokeWeight(1);
            }

            fill(255);
            rect(x, y, w, h, 10);

            fill(20);
            textSize(12);
            text("#" + t.getId() + "  " + t.getPriority() + (t.isOverdue() ? "  !OVERDUE" : ""), x + 10, y + 18);
            textSize(13);
            text(trimTo(t.getTitle(), 22), x + 10, y + 38);
            textSize(11);
            text("Assigned: " + (t.getAssignee() == null ? "-" : t.getAssignee()), x + 10, y + 58);

            yOffset.put(st, yOffset.get(st) + (h + 10));
        }

        noStroke();
    }

    private void drawRightPanel() {
        int x = 870;
        int y = 70;
        int w = width - x - 20;
        int h = height - 90;

        fill(235);
        rect(x, y, w, h, 12);

        fill(30);
        textSize(14);
        text("Details", x + 12, y + 22);

        if (service.allTickets().isEmpty()) return;

        Ticket t = service.allTickets().get(selectedIndex);

        textSize(12);
        text("ID: " + t.getId(), x + 12, y + 46);
        text("State: " + t.getState(), x + 12, y + 64);
        text("Priority: " + t.getPriority(), x + 12, y + 82);
        text("SLA: " + t.slaSeconds() + "s | Age: " + t.getAgeSeconds() + "s" + (t.isOverdue() ? " (OVERDUE)" : ""), x + 12, y + 100);

        text("Assigned: " + (t.getAssignee() == null ? "-" : t.getAssignee()), x + 12, y + 118);

        text("Title:", x + 12, y + 143);
        text(trimTo(t.getTitle(), 34), x + 12, y + 161);

        text("Description:", x + 12, y + 186);
        text(trimTo(t.getDescription(), 60), x + 12, y + 204);

        // log zdarzeń (Iterator)
        textSize(13);
        text("Activity (latest 10):", x + 12, y + 236);

        textSize(11);
        int yy = y + 256;
        List<Activity> snap = t.getActivityLog().snapshot();
        for (int i = Math.max(0, snap.size() - 10); i < snap.size(); i++) {
            Activity a = snap.get(i);
            text(trimTo(a.type() + ": " + a.message(), 48), x + 12, yy);
            yy += 16;
        }

        // przykład filtrowanego iteratora: tylko STATE_CHANGED
        textSize(13);
        text("Only STATE_CHANGED:", x + 12, y + 438);
        textSize(11);
        yy = y + 458;

        int shown = 0;
        for (Activity a : t.getActivityLog().byType(ActivityType.STATE_CHANGED)) {
            text(trimTo(a.message(), 48), x + 12, yy);
            yy += 16;
            shown++;
            if (shown >= 6) break;
        }
    }

    private void drawHelp() {
        fill(80);
        textSize(11);
        text(
                "Keys:  UP/DOWN select  |  N new  |  A auto-assign  |  T toggle strategy  |  S startWork  |  I requestInfo  |  R resolve  |  C close  |  O reopen  |  U undo  |  E escalate",
                20, height - 18
        );
    }

    public void keyPressed() {
        if (creatingTicket) {
            handleCreateTicketInput();
            return;
        }

        if (keyCode == UP) {
            selectedIndex = Math.max(0, selectedIndex - 1);
            return;
        }
        if (keyCode == DOWN) {
            selectedIndex = Math.min(service.allTickets().size() - 1, selectedIndex + 1);
            return;
        }
        if (key == 'n' || key == 'N') {
            creatingTicket = true;
            formField = 0;
            newTitle = "";
            newDesc = "";
            newPriority = "P3";
            newCategory = "GENERAL";
            return;
        }
        if (key == 't' || key == 'T') {
            applyStrategy(strategyIndex + 1);
            return;
        }

        if (service.allTickets().isEmpty()) return;

        Ticket t = service.allTickets().get(selectedIndex);

        try {
            if (key == 'a' || key == 'A') service.autoAssign(t);
            else if (key == 's' || key == 'S') t.startWork();
            else if (key == 'i' || key == 'I') t.requestInfo();
            else if (key == 'r' || key == 'R') t.resolve();
            else if (key == 'c' || key == 'C') t.close();
            else if (key == 'o' || key == 'O') t.reopen();
            else if (key == 'u' || key == 'U') t.undo();
            else if (key == 'e' || key == 'E') {
                int n = service.escalateOverdueTickets();
                System.out.println("SLA escalation: " + n + " ticket(s) escalated");
            }
        } catch (Exception ex) {
            System.out.println("Action error: " + ex.getMessage());
        }
    }

    private static int indexOf(String[] arr, String v) {
        for (int i = 0; i < arr.length; i++) if (arr[i].equals(v)) return i;
        return -1;
    }

    private static String trimTo(String s, int maxLen) {
        if (s == null) return "";
        if (s.length() <= maxLen) return s;
        return s.substring(0, Math.max(0, maxLen - 3)) + "...";
    }

    public void mouseWheel(MouseEvent event) {
        if (colScroll == null) return;

        float e = event.getCount();     // + w dół, - w górę
        int delta = (int) (e * 30);     // szybkość scrolla

        int col = getColumnUnderMouse();
        if (col == -1) return;

        colScroll[col] += delta;
        clampScroll(col);
    }

    private int getColumnUnderMouse() {
        int boardX = 20;
        int boardY = 70;
        int boardW = 820;
        int boardH = height - 90;
        int colW = boardW / columns.length;

        if (mouseX < boardX || mouseX > boardX + boardW) return -1;
        if (mouseY < boardY || mouseY > boardY + boardH) return -1;

        int idx = (mouseX - boardX) / colW;
        if (idx < 0 || idx >= columns.length) return -1;
        return idx;
    }

    private void clampScroll(int colIdx) {
        String st = columns[colIdx];
        int n = service.byState(st).size();

        int boardH = height - 90;
        int visibleH = boardH - headerH;

        int contentH = n * (cardH + cardGap);
        int maxScroll = Math.max(0, contentH - visibleH);

        colScroll[colIdx] = Math.max(0, Math.min(colScroll[colIdx], maxScroll));
    }
    private void handleCreateTicketInput() {
        if (keyCode == ESC) {
            creatingTicket = false;
            return;
        }

        if (keyCode == TAB) {
            formField = (formField + 1) % 4;
            return;
        }

        if (keyCode == ENTER) {
            Ticket t = service.createTicket(newTitle, newDesc, newPriority);
            t.changeCategory(newCategory);
            creatingTicket = false;
            selectedIndex = service.allTickets().size() - 1;
            return;
        }

        if (keyCode == BACKSPACE) {
            removeChar();
            return;
        }

        if (key >= 32 && key <= 126) {
            addChar(key);
        }
    }

    private void addChar(char c) {
        switch (formField) {
            case 0 -> newTitle += c;
            case 1 -> newDesc += c;
            case 2 -> newPriority = (newPriority + c).toUpperCase();
            case 3 -> newCategory = (newCategory + c).toUpperCase();
        }
    }

    private void removeChar() {
        switch (formField) {
            case 0 -> newTitle = trimLast(newTitle);
            case 1 -> newDesc = trimLast(newDesc);
            case 2 -> newPriority = trimLast(newPriority);
            case 3 -> newCategory = trimLast(newCategory);
        }
    }

    private String trimLast(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.substring(0, s.length() - 1);
    }


}
