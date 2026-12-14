import java.awt.EventQueue;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;

public class ClientLeseThread extends Thread {

	BuchladenClient main;
	InputStreamReader in;

	public ClientLeseThread(BuchladenClient main, InputStreamReader in) {
		this.main = main;
		this.in = in;
	}

	@Override
	public void run() {
		try {
			int zeichen;
			System.out.println("LeseThread gestartet");
			while ((zeichen = in.read()) != -1) {
				char c = (char) zeichen;
				System.out.println("Empfangen: " + c);
				switch (c) {
					case 'L' -> listbox();
					case 'J' -> EventQueue.invokeLater(() ->
					JOptionPane.showMessageDialog(main, "Ihre bestellten Bücher werden in Kürze versandt."));
					case 'N' -> {
						int anzahl = anzahlLesen();
						EventQueue.invokeLater(() ->
						JOptionPane.showMessageDialog(main, "Ihre Bestellung kann leider nicht durchgeführt werden.\n"
								+ "Es sind nur noch " + anzahl + " Bücher vorhanden."));
					}
					case 'S' -> EventQueue.invokeLater(() ->
					JOptionPane.showMessageDialog(main, "Stornierung erfolgreich durchgeführt."));
					case 'F' -> EventQueue.invokeLater(() ->
					JOptionPane.showMessageDialog(main, "Es ist keine Bestellung des markierten Buches vorhanden."));
				}
			}
		} catch (Exception e) {
			System.out.println("Fehler im LeseThread: " + e.getMessage());
		}
		System.out.println("LeseThread beendet");
		EventQueue.invokeLater(() -> {
			main.btnVerbinden.setEnabled(true);
			main.btnBestellen.setEnabled(false);
			main.btnStornieren.setEnabled(false);
		});
	}

	int anzahlLesen() {
		int anzahl = 0;
		try {
			int zeichen;
			String text = "";
			while ((zeichen = in.read()) != '$' && zeichen != -1) {
				text += (char) zeichen;
			}
			anzahl = Integer.parseInt(text);
		} catch (Exception e) {
			System.out.println("Fehler beim Lesen der Anzahl: " + e.getMessage());
		}
		return anzahl;
	}

	void listbox() throws Exception {
		int zeichen;
		String buch = "";
		List<String> geleseneBuecher = new ArrayList<>();
		while ((zeichen = in.read()) != '$' && zeichen != -1) {
			char c = (char) zeichen;
			if (c == '§') {
				geleseneBuecher.add(buch);
				buch = "";
			} else {
				buch += c;
			}
		}
		if (!buch.isEmpty()) {
			geleseneBuecher.add(buch);
		}
		EventQueue.invokeLater(() -> {
			main.buecher.clear();
			for (String book : geleseneBuecher) {
				main.buecher.addElement(book);
			}
		});
	}
}
