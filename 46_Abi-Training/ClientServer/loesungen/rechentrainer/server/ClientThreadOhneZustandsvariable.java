import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.net.URL;
import java.net.URLDecoder;
import java.util.Random;

public class ClientThreadOhneZustandsvariable extends Thread {
	private Socket sock;
	private String name = "";
	private String halterDerBisherigenBestzeit = "";
	private double bisherigeBestzeit = 0.0;
	private Random rand = new Random();
	private int antwort = 0;
	private static final Object monitor = new Object();

	public ClientThreadOhneZustandsvariable(Socket sock) {
		this.sock = sock;
	}

	@Override
	public void run() {
		try (InputStreamReader inNet = new InputStreamReader(sock.getInputStream(), "UTF-8");
				OutputStreamWriter outNet = new OutputStreamWriter(sock.getOutputStream(), "UTF-8")) {
			System.out.println("Client-Thread gestartet");
			int zeichen;
			while ((zeichen = inNet.read()) != '$' && zeichen != -1) {
				name += (char) zeichen;
			}
			if (zeichen == -1) {
				return;
			}
			URL url = getClass().getResource("rekord.txt");
			if (url == null) {
				System.out.println("Fehler beim Lesen: Datei rekord.txt existiert nicht.");
				return;
			}
			String pfad = URLDecoder.decode(url.getFile(), "UTF-8");
			boolean highscoreFileExists = false;

			synchronized (monitor) {
				try (InputStream is = new FileInputStream(pfad);
						InputStreamReader inFile = new InputStreamReader(is, "UTF-8")) {
					String text = "";
					while ((zeichen = inFile.read()) != '$' && zeichen != -1) {
						text += (char) zeichen;
					}
					if (!text.isEmpty()) {
						bisherigeBestzeit = Double.parseDouble(text);
					}
					halterDerBisherigenBestzeit = "";
					while ((zeichen = inFile.read()) != -1) {
						halterDerBisherigenBestzeit += (char) zeichen;
					}
					if (!text.isEmpty() && !halterDerBisherigenBestzeit.isEmpty()) {
						highscoreFileExists = true;
					}
					System.out.println("Rekordhalter: " + halterDerBisherigenBestzeit + " Zeit: " + bisherigeBestzeit);
				} catch (Exception e) {
					System.out.println("Fehler beim Lesen der Datei: " + e.getMessage());
					e.printStackTrace();
				}
			}

			long anfangszeit = System.currentTimeMillis();
			for (int i = 0; i < 5; i++) {
				aufgabeSenden(outNet);
				if (!antwortLesen(inNet, outNet)) {
					return;
				}
			}
			long endzeit = System.currentTimeMillis();
			double zeit = (endzeit - anfangszeit) / 1000.0;
			String text;

			synchronized (monitor) {
				if (!highscoreFileExists || zeit < bisherigeBestzeit) {
					bisherigeBestzeit = zeit;
					halterDerBisherigenBestzeit = name;
					text = "%Gratuliere " + name + "! Du hast nur " + zeit + " Sekunden gebraucht.\n";
					text += "Das ist die neue Bestzeit!$";

					try (OutputStream os = new FileOutputStream(pfad);
							OutputStreamWriter outFile = new OutputStreamWriter(os, "UTF-8")) {
						outFile.write("" + zeit + "$" + name);
						outFile.flush();
					} catch (IOException e) {
						System.out.println("Fehler beim Schreiben in die Datei: " + e.getMessage());
						e.printStackTrace();
					}
				} else {
					text = "%Du hast die Aufgaben in " + zeit + " Sekunden gelöst.\n";
					text += "Die aktuelle Bestzeit von " + halterDerBisherigenBestzeit + " beträgt " + bisherigeBestzeit
							+ " Sekunden.$";
				}
			}
			System.out.println(text);
			outNet.write(text);
			outNet.flush();
			sock.close();
		} catch (Exception e) {
			System.out.println("Exception vom Client erhalten: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private void aufgabeSenden(OutputStreamWriter outNet) throws IOException {
		int zahl1 = rand.nextInt(8) + 2;
		int zahl2 = rand.nextInt(90) + 10;
		antwort = zahl1 * zahl2;
		String text = "?" + zahl1 + " * " + zahl2 + "$";
		outNet.write(text);
		outNet.flush();
	}

	private boolean antwortLesen(InputStreamReader inNet, OutputStreamWriter outNet) throws IOException {
		int gelesen = -1;
		int zeichen;
		while (gelesen != antwort) {
			String text = "";
			while ((zeichen = inNet.read()) != '$' && zeichen != -1) {
				text += (char) zeichen;
			}
			if (zeichen == -1) {
				return false;
			}
			try {
				gelesen = Integer.parseInt(text);
			} catch (NumberFormatException e) {
				System.out.println(e.getMessage());
				e.printStackTrace();
			}
			if (gelesen != antwort) {
				System.out.println("gelesen: " + gelesen);
				System.out.println("antwort: " + antwort);
				String zurueck = "%Falsche Antwort. Probier es noch einmal.$";
				outNet.write(zurueck);
				outNet.flush();
			}
		}
		return true;
	}
}
