import java.awt.Color;
import java.awt.Graphics;
import java.util.Random;

public class Auto {
    // Klassenvariablen
    private static Random zufall = new Random();
    private static int autoZaehler = 0;
    private static int siegerNummer = 0; // 0 bedeutet: noch kein Sieger

    // Instanzvariablen
    private int x = 10;
    private int y;
    private Color farbe;
    private int speed;
    private int abgasZustand = 0;
    private int nummer;
    private int runden = 0;

    // Konstruktor
    public Auto(int y, Color farbe) {
        this.y = y;
        this.farbe = farbe;
        this.speed = zufall.nextInt(10) + 5; // Zufallswert zwischen 5 und 14
        autoZaehler++;
        this.nummer = autoZaehler;
    }

    public void fahren() {
        if (runden >= 3) {
            return; // Nach 3 Runden fährt das Auto nicht mehr
        }

        x += speed;
        abgasZustand = (abgasZustand + 1) % 4; // Zyklisch 0 -> 1 -> 2 -> 3 -> 0

        if (x > 800) {
            runden++;
            if (runden == 3 && siegerNummer == 0) {
                siegerNummer = this.nummer; // Erstes Auto im Ziel merken
            }
            x = -120; // Links vor dem Fenster neu ansetzen
        }
    }

    public void zeichnen(Graphics g) {
        if (runden >= 3) {
            return; // Im Ziel angekommene Autos nicht mehr zeichnen
        }

        Color alteFarbe = g.getColor();

        // 1. Karosserie (zwei ausgefüllte Rechtecke)
        g.setColor(farbe);
        g.fillRect(x + 20, y + 10, 70, 20);
        g.fillRect(x + 10, y + 30, 100, 20);

        // 2. Fenster (zwei gelbe Quadrate)
        g.setColor(Color.YELLOW);
        g.fillRect(x + 30, y + 15, 15, 15);
        g.fillRect(x + 65, y + 15, 15, 15);

        // 3. Auspuff und Räder (schwarz)
        g.setColor(Color.BLACK);
        g.fillRect(x + 0, y + 40, 10, 5); // Auspuff
        g.fillOval(x + 20, y + 42, 20, 20); // Linkes Rad
        g.fillOval(x + 75, y + 42, 20, 20); // Rechtes Rad

        // 4. Abgase (grau)
        g.setColor(Color.GRAY);
        if (abgasZustand >= 1) {
            g.fillOval(x - 15, y + 37, 10, 10);
        }
        if (abgasZustand >= 2) {
            g.fillOval(x - 30, y + 37, 10, 10);
        }
        if (abgasZustand >= 3) {
            g.fillOval(x - 45, y + 37, 10, 10);
        }

        // 5. Startnummer ausgeben
        g.setColor(Color.BLACK);
        g.drawString("" + nummer, x + 50, y + 35);

        g.setColor(alteFarbe);
    }

    public static int getSiegerNummer() {
        return siegerNummer;
    }
}
