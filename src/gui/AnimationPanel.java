package gui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class AnimationPanel extends JPanel {
    private static final int MAX_PEOPLE = 120;
    private final List<PersonAnimation> people = new ArrayList<>();
    private int numberOfServers = 1;

    private final Timer timer = new Timer(16, e -> updateAnimation());

    public AnimationPanel() {
        setPreferredSize(new Dimension(520, 420));
        setBackground(Color.WHITE);
        timer.start();
    }

    public synchronized void configureServers(int numberOfServers) {
        this.numberOfServers = Math.max(1, numberOfServers);
        people.clear();
        repaint();
    }

    public synchronized void addPerson(int serverId, boolean accepted) {
        int safeServerId = Math.max(0, Math.min(serverId, numberOfServers - 1));

        if (people.size() >= MAX_PEOPLE) {
            people.remove(0);
        }

        people.add(new PersonAnimation(safeServerId, accepted));
        repaint();
    }

    private synchronized void updateAnimation() {
        Iterator<PersonAnimation> iterator = people.iterator();
        while (iterator.hasNext()) {
            PersonAnimation person = iterator.next();
            person.progress += 0.018;
            if (person.progress >= 1.0) {
                iterator.remove();
            }
        }
        repaint();
    }

    @Override
    protected synchronized void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawTitle(g2);
        drawEntrance(g2);
        drawServers(g2);
        drawPeople(g2);

        g2.dispose();
    }

    private void drawTitle(Graphics2D g2) {
        g2.setColor(Color.BLACK);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 16f));
        g2.drawString("Animazione richieste → server", 20, 25);

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 12f));
        g2.drawString("Verde = richiesta accettata, rosso = coda piena / richiesta rifiutata", 20, 45);
    }

    private void drawEntrance(Graphics2D g2) {
        int x = 45;
        int y = getHeight() / 2;

        g2.setColor(new Color(245, 245, 245));
        g2.fillRoundRect(x - 25, y - 45, 90, 90, 16, 16);

        g2.setColor(Color.DARK_GRAY);
        g2.drawRoundRect(x - 25, y - 45, 90, 90, 16, 16);
        g2.drawString("Arrivi", x - 3, y + 60);
    }

    private void drawServers(Graphics2D g2) {
        for (int i = 0; i < numberOfServers; i++) {
            Point p = getServerPoint(i);
            drawServer(g2, p.x, p.y, i);
        }
    }

    private void drawServer(Graphics2D g2, int x, int y, int index) {
        int w = 92;
        int h = 52;

        g2.setColor(new Color(230, 240, 255));
        g2.fillRoundRect(x - w / 2, y - h / 2, w, h, 14, 14);

        g2.setColor(new Color(60, 90, 140));
        g2.drawRoundRect(x - w / 2, y - h / 2, w, h, 14, 14);

        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 12f));
        g2.drawString("Server " + index, x - 27, y + 4);
    }

    private void drawPeople(Graphics2D g2) {
        int startX = 65;
        int startY = getHeight() / 2;

        for (PersonAnimation person : people) {
            Point target = getServerPoint(person.serverId);
            double t = easeInOut(person.progress);

            int x = (int) (startX + (target.x - startX) * t);
            int y = (int) (startY + (target.y - startY) * t);

            drawPerson(g2, x, y, person.accepted);
        }
    }

    private void drawPerson(Graphics2D g2, int x, int y, boolean accepted) {
        Color color = accepted ? new Color(40, 150, 80) : new Color(200, 60, 60);
        g2.setColor(color);

        g2.fillOval(x - 6, y - 18, 12, 12);      // testa
        g2.drawLine(x, y - 6, x, y + 12);        // corpo
        g2.drawLine(x, y, x - 9, y + 6);         // braccio sx
        g2.drawLine(x, y, x + 9, y + 6);         // braccio dx
        g2.drawLine(x, y + 12, x - 8, y + 24);   // gamba sx
        g2.drawLine(x, y + 12, x + 8, y + 24);   // gamba dx
    }

    private Point getServerPoint(int index) {
        int rightMargin = 80;
        int x = getWidth() - rightMargin;

        int top = 85;
        int bottom = 70;
        int availableHeight = Math.max(1, getHeight() - top - bottom);

        int y;
        if (numberOfServers == 1) {
            y = top + availableHeight / 2;
        } else {
            y = top + (availableHeight * index) / (numberOfServers - 1);
        }

        return new Point(x, y);
    }

    private double easeInOut(double t) {
        return t < 0.5
                ? 2 * t * t
                : 1 - Math.pow(-2 * t + 2, 2) / 2;
    }

    private static class PersonAnimation {
        private final int serverId;
        private final boolean accepted;
        private double progress = 0.0;

        private PersonAnimation(int serverId, boolean accepted) {
            this.serverId = serverId;
            this.accepted = accepted;
        }
    }
}
