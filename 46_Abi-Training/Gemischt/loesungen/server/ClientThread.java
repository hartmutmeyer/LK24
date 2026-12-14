import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.JOptionPane;

class ClientThread extends Thread {
	private BuchladenServer main;
	private Socket socket;
	private InputStreamReader in;
	private OutputStreamWriter out;
	private Statement stmt;

	private static final Object monitor = new Object();

	public ClientThread(BuchladenServer main, Socket socket) {
		this.main = main;
		this.socket = socket;
	}

	@Override
	public void run() {
		main.clearLog();
		main.add2log("Client für Socket " + socket + " gestartet");
		try (
				Connection conn = DriverManager.getConnection(
						"jdbc:mysql://localhost/buchladen?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true",
						"root", "root");
				Statement statement = conn.createStatement()
				) {
			this.stmt = statement;
			in = new InputStreamReader(socket.getInputStream(), "UTF-8");
			out = new OutputStreamWriter(socket.getOutputStream(), "UTF-8");
			System.out.println("Client-Thread gestartet");
			buecherlisteSenden();
			int zeichen;
			char c;
			while ((zeichen = in.read()) != -1) {
				c = (char) zeichen;
				main.add2log("empfangen: " + zeichen + " (" + c + ")");
				switch (c) {
					case 'S' -> stornieren();
					case 'B' -> bestellen();
					default -> System.out.println("Ungültiges Kommando empfangen: " + c);
				}
			}
			socket.close();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(main, "Keine Verbindung zur Datenbank!");
		} catch (IOException e) {
			System.out.println("Verbindungsfehler: " + e.getMessage());
			e.printStackTrace();
		}
	}

	void stornieren() throws IOException {
		int zeichen;
		String kundennr = "";
		int anzahl = 0;
		while ((zeichen = in.read()) != '$') {
			main.add2log("empfangen: " + zeichen + " (" + (char) zeichen + ")");
			kundennr += (char) zeichen;
		}
		main.add2log("empfangen: " + (int) '$' + " ($)");
		String isbn = "";
		while ((zeichen = in.read()) != '§') {
			main.add2log("empfangen: " + zeichen + " (" + (char) zeichen + ")");
			isbn += (char) zeichen;
		}
		main.add2log("empfangen: " + (int) '§' + " (§)");
		String text = "S" + kundennr + "$" + isbn + "§";
		main.add2log("EMPFANGEN: " + text);

		// Bestellung löschen und alten Wert für vorhanden wieder herstellen
		try {
			String cmdSQL = """
					SELECT anzahl
					FROM bestellung
					WHERE kundennr = '%s'
					  AND isbn = '%s'
					""".formatted(kundennr, isbn);
			System.out.println(cmdSQL);
			ResultSet res = stmt.executeQuery(cmdSQL);
			while (res.next()) {
				anzahl += res.getInt("anzahl");
			}
			if (anzahl == 0) {
				out.write('F');
				out.flush();
				System.out.println("Keine Bestellung vorhanden. Senden: F");
				main.add2log("GESENDET: F");
			} else {
				cmdSQL = """
						DELETE FROM bestellung
						WHERE kundennr = '%s'
						  AND isbn = '%s'
						""".formatted(kundennr, isbn);
				System.out.println(cmdSQL);
				int erfolg = stmt.executeUpdate(cmdSQL);
				if (erfolg == 0) {
					System.out.println("Datenbank-Fehler beim Löschen der Bestellung.");
				}
				synchronized (monitor) {
					cmdSQL = "SELECT bestand FROM buch WHERE isbn = '" + isbn + "'";
					System.out.println(cmdSQL);
					res = stmt.executeQuery(cmdSQL);
					int bestand = 0;
					if (res.next()) {
						bestand = res.getInt("bestand");
					}
					cmdSQL = "UPDATE buch SET bestand = " + (bestand + anzahl) + " WHERE isbn = '" + isbn + "'";
					System.out.println(cmdSQL);
					erfolg = stmt.executeUpdate(cmdSQL);
				}
				out.write('S');
				out.flush();
				System.out.println("Stornierung ausgeführt. Senden: S");
				main.add2log("GESENDET: S");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	void bestellen() throws IOException {
		int zeichen;
		String kundennr = "";
		String isbn = "";
		String anzahl = "";
		while ((zeichen = in.read()) != '$') {
			main.add2log("empfangen: " + zeichen + " (" + (char) zeichen + ")");
			kundennr += (char) zeichen;
		}
		main.add2log("empfangen: " + (int) '$' + " ($)");
		while ((zeichen = in.read()) != '§') {
			main.add2log("empfangen: " + zeichen + " (" + (char) zeichen + ")");
			isbn += (char) zeichen;
		}
		main.add2log("empfangen: " + (int) '§' + " (§)");
		int zahl = 0;
		while ((zeichen = in.read()) != '%') {
			main.add2log("empfangen: " + zeichen + " (" + (char) zeichen + ")");
			anzahl += (char) zeichen;
		}
		main.add2log("empfangen: " + (int) '%' + " (%)");
		String text = "B" + kundennr + "$" + isbn + "§" + anzahl + "%";
		main.add2log("EMPFANGEN: " + text);
		try {
			zahl = Integer.parseInt(anzahl);
		} catch (Exception e) {
			// nichts
		}

		// Überprüfen, ob noch ausreichend Bücher vorhanden sind
		int vorhanden = 0;
		synchronized (monitor) {
			try {
				String cmdSQL = "SELECT bestand FROM buch WHERE isbn = '" + isbn + "'";
				System.out.println(cmdSQL);
				ResultSet res = stmt.executeQuery(cmdSQL);
				if (res.next()) {
					vorhanden = res.getInt("bestand");
				}
				if (vorhanden >= zahl) {
					cmdSQL = "UPDATE buch SET bestand = " + (vorhanden - zahl) + " WHERE isbn = '" + isbn + "'";
					System.out.println(cmdSQL);
					int erfolgBestand = stmt.executeUpdate(cmdSQL);
					cmdSQL = "INSERT INTO bestellung VALUES (NULL, " + kundennr + ", '" + isbn + "', " + anzahl + ")";
					System.out.println(cmdSQL);
					int erfolgBestellung = stmt.executeUpdate(cmdSQL);
					if (erfolgBestand == 1 && erfolgBestellung == 1) {
						out.write('J');
						out.flush();
						System.out.println("Bestellung vorgenommen. Senden: J");
						main.add2log("GESENDET: J");
					} else {
						System.out.println("Datenbank-Fehler beim Bestellvorgang.");
					}
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		if (vorhanden < zahl) {
			String antwort = "N" + vorhanden + "$";
			out.write(antwort);
			out.flush();
			System.out.println("Es sind nicht ausreichend Bücher vorhanden. Senden: " + antwort);
			main.add2log("GESENDET: " + antwort);
		}
	}

	void buecherlisteSenden() throws IOException {
		System.out.println("Bücherliste senden:");
		try {
			String cmdSQL = "SELECT * FROM buch ORDER BY titel ASC";
			System.out.println(cmdSQL);
			ResultSet rs = stmt.executeQuery(cmdSQL);
			out.write('L');
			if (rs.next()) {
				String zeile = rs.getString("isbn") + "   " + rs.getString("titel") + " (" + rs.getString("autor") + ")";
				out.write(zeile);
				System.out.println("L" + zeile);
				main.add2log("GESENDET: L" + zeile);
			}
			while (rs.next()) {
				String zeile = "§" + rs.getString("isbn") + "   " + rs.getString("titel") + " (" + rs.getString("autor") + ")";
				out.write(zeile);
				System.out.println(zeile);
				main.add2log("GESENDET: " + zeile);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		out.write('$');
		out.flush();
		System.out.println("$");
		main.add2log("GESENDET: $");
	}
}

