import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

public class LeseThread extends Thread {
	private Socket socket;
	private InputStreamReader in;
	private RechentrainerClient main;

	public LeseThread(RechentrainerClient main, Socket socket) {
		this.main = main;
		this.socket = socket;
	}

	@Override
	public void run() {
		try {
			in = new InputStreamReader(socket.getInputStream(), "UTF-8");
			int zeichen;
			char c;
			while ((zeichen = in.read()) != -1) {
				c = (char) zeichen;
				switch (c) {
					case '?' -> frage();
					case '%' -> meldung();
					default -> main.zeigeMeldung("Protokoll-Fehler - empfangen: " + c);
				}
			}
		} catch (Exception e) {
			System.out.println("Exception im LeseThread: " + e.getMessage());
			e.printStackTrace();
		} finally {
			try {
				socket.close();
			} catch (IOException e) {
				// ignorieren
			}
			main.setzeVerbindungsStatus(false);
		}
	}

	private void frage() throws IOException {
		int zeichen;
		String text = "";
		while ((zeichen = in.read()) != '$' && zeichen != -1) {
			text += (char) zeichen;
		}
		main.zeigeAufgabe(text);
	}

	private void meldung() throws IOException {
		int zeichen;
		String text = "";
		while ((zeichen = in.read()) != '$' && zeichen != -1) {
			text += (char) zeichen;
		}
		main.zeigeMeldung(text);
	}
}
