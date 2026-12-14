import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.net.Socket;

// Thread für eine Client-Verbindung
public class ClientThread extends Thread {
	private Socket socket;
	private InputStreamReader in;
	private OutputStreamWriter out;

	public ClientThread(Socket sock) {
		this.socket = sock;
		try {
			in = new InputStreamReader(socket.getInputStream(), "UTF-8");
			out = new OutputStreamWriter(socket.getOutputStream(), "UTF-8");
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	@Override
	public void run() {
		try {
			int zeichen;
			while ((zeichen = in.read()) != -1) {
				// Hier werden die Daten vom Client gelesen und verarbeitet
				// (InputStream)
				// und Daten zum Client geschickt (OutputStream)
				// Was hier tatsächlich zu tun ist wird durch das Protokoll
				// definiert

				// Das ist eure eigentliche Arbeit!
			}
			// Die Verbindung (InputStream des Servers bzw. OutputStream des
			// Clients) wurde vom Client getrennt --> in.read() == -1
			// und damit die while-Schleife oben verlassen.
		} catch (Exception e) {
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
}
