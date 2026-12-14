import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.net.URL;
import java.net.URLDecoder;

public class ClientThread extends Thread {
	private Socket socket;
	private InputStreamReader inNet;
	private OutputStreamWriter outNet;
	private static final int NORMALER_MODUS = 1;
	private static final int GEHEIM_MODUS = 2;
	private int zustand = NORMALER_MODUS;
	private static final Object monitor = new Object();

	public ClientThread(Socket sock) {
		this.socket = sock;
		try {
			InputStream is = socket.getInputStream();
			inNet = new InputStreamReader(is, "UTF-8");
			outNet = new OutputStreamWriter(socket.getOutputStream(), "UTF-8");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	@Override
	public void run() {
		try {
			int zeichen;
			char c;
			while ((zeichen = inNet.read()) != -1) {
				c = (char) zeichen;
				switch (c) {
					case '$' -> passwortLesen();
					case '%' -> geheimModusBeenden();
					case '#' -> passwortAendern();
					default -> {
						if (c >= 'a' && c <= 'z') {
							dateiSenden(c);
						} else {
							outNet.write("Falsche Eingabe\n");
							outNet.flush();
							System.out.println("PROTOKOLLFEHLER");
						}
					}
				}
			}
			// Die Verbindung (InputStream des Servers bzw. OutputStream des
			// Clients) wurde vom Client getrennt --> in.read() == -1
			// und damit die while-Schleife oben verlassen.
		} catch (IOException e) {
			System.out.println("Client-Verbindung getrennt: " + e.getMessage());
		} finally {
			// Jetzt muss nur noch aufgeräumt werden (der Socket - und indirekt
			// damit auch die Streams - werden geschlossen).
			try {
				socket.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	private void passwortAendern() throws IOException {
		System.out.println("passwortAendern(): ENTRY");
		int zeichen;
		String neuesPasswort = "";
		while ((zeichen = inNet.read()) != '#' && zeichen != -1) {
			neuesPasswort += (char) zeichen;
		}
		if (zustand == GEHEIM_MODUS) {
			synchronized (monitor) {
				URL url = getClass().getResource("passwort.txt");
				String pfad = URLDecoder.decode(url.getFile(), "UTF-8");
				System.out.println("passwortAendern(): " + pfad);
				try (OutputStreamWriter outFile = new OutputStreamWriter(new FileOutputStream(pfad), "UTF-8")) {
					outFile.write(neuesPasswort);
					outFile.flush();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
			outNet.write("Passwort geändert\n");
			outNet.flush();
		} else {
			outNet.write("Geheimmodus ist nicht aktiviert\n");
			outNet.flush();
		}
	}

	private void geheimModusBeenden() throws IOException {
		zustand = NORMALER_MODUS;
		outNet.write("Geheimmodus ausgeschaltet\n");
		outNet.flush();
	}

	private void passwortLesen() throws IOException {
		int zeichen;
		String passwortVomClientEmpfangen = "";
		while ((zeichen = inNet.read()) != '$' && zeichen != -1) {
			passwortVomClientEmpfangen += (char) zeichen;
		}
		if (zustand == NORMALER_MODUS) {
			synchronized (monitor) {
				if (passwortVomClientEmpfangen.equals(dateiLesen("passwort.txt"))) {
					zustand = GEHEIM_MODUS;
					outNet.write("Geheimmodus aktiviert\n");
				} else {
					outNet.write("Falsches Passwort\n");
				}
			}
			outNet.flush();
		} else {
			System.out.println("passwortLesen(): Bereits im Geheimmodus!");
		}
	}

	private void dateiSenden(char c) {
		try {
			String dateiInhalt = dateiLesen(c + ".txt");
			if (dateiInhalt == null) {
				return;
			}
			switch (zustand) {
				case GEHEIM_MODUS -> {
					String geheimnis = "";
					int posLetztesTrennzeichen = -1;
					for (int i = 0; i < dateiInhalt.length(); i++) {
						if (Character.isWhitespace(dateiInhalt.charAt(i))) {
							posLetztesTrennzeichen = i;
						}
						if (i == posLetztesTrennzeichen + 2) {
							geheimnis += dateiInhalt.charAt(i);
						}
					}
					outNet.write(geheimnis + "\n");
				}
				case NORMALER_MODUS -> outNet.write(dateiInhalt + "\n");
				default -> outNet.write("FALSCHE EINGABE\n");
			}
			outNet.flush();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private String dateiLesen(String dateiName) throws IOException {
		String dateiInhalt = "";
		URL url = getClass().getResource(dateiName);
		if (url == null) {
			outNet.write("Die Datei existiert nicht.\n");
			outNet.flush();
			return null;
		}
		String pfad = URLDecoder.decode(url.getFile(), "UTF-8");
		System.out.println("dateiLesen(): " + pfad);
		try (InputStreamReader inFile = new InputStreamReader(new FileInputStream(pfad), "UTF-8")) {
			int zeichen;
			while ((zeichen = inFile.read()) != -1) {
				dateiInhalt += (char) zeichen;
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return dateiInhalt;
	}
}
