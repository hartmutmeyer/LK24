import java.awt.Color;
import java.awt.Graphics;

import hilfe.HZeichnen;

public class Stern {
	// Klassenattribute
	private static int sternZaehler = 0;
	private static boolean wolkeDa = false;

	// Instanzattribute
	private Color farbe;
	private int x;
	private int y;
	private int speed;
	private boolean blinkend = false;
	private boolean sichtbarImBlinkTakt = true;

	// Konstruktor 1
	public Stern(int x, int y) {
		this.x = x;
		this.y = y;
		this.speed = 3;
		sternZaehler++;
		if (sternZaehler % 2 == 0) {
			this.farbe = Color.ORANGE;
		} else {
			this.farbe = Color.YELLOW;
		}
	}

	// Konstruktor 2 (überladen für blinkende Sterne)
	public Stern(int x, int y, boolean blinkend) {
		this(x, y); // Ruft Konstruktor 1 auf (vermeidet doppelten Code)
		this.blinkend = blinkend;
	}

	public static void setWolkeDa(boolean zustand) {
		wolkeDa = zustand;
	}

	public void bewegen(int fensterBreite) {
		x += speed;
		if (x > fensterBreite) {
			x = -40; // Breite des Sterns ist 4 Kästchen = 40 Pixel
		}
	}

	public void zeichnen(Graphics g) {
		// Blink-Status bei jedem Aufruf umschalten, unabhängig von Wolken
		if (blinkend) {
			sichtbarImBlinkTakt = !sichtbarImBlinkTakt;
		}

		// Wenn eine Wolke da ist oder der Stern gerade "aus" blinkt -> nichts zeichnen
		if (wolkeDa || (blinkend && !sichtbarImBlinkTakt)) {
			return;
		}

		Color alteFarbe = g.getColor();
		g.setColor(farbe);

		// Dreieck 1 (Spitze nach oben)
		HZeichnen.fillDreieck(g, x + 20, y, x + 40, y + 30, x, y + 30);

		// Dreieck 2 (Spitze nach unten)
		HZeichnen.fillDreieck(g, x, y + 10, x + 40, y + 10, x + 20, y + 40);

		g.setColor(alteFarbe);
	}
}

