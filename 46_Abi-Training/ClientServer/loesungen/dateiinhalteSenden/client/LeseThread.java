import java.io.InputStreamReader;

public class LeseThread extends Thread {

	private DateiinhalteSendenClient main;
	private InputStreamReader in;

	public LeseThread(DateiinhalteSendenClient main, InputStreamReader in) {
		this.main = main;
		this.in = in;
	}

	@Override
	public void run() {
		int zeichen = 0;
		try {
			while ((zeichen = in.read()) != -1) {
				main.fuegeAusgabeHinzu((char) zeichen);
			}
		} catch (Exception e) {
			// System.out.println("LeseThread Fehler: " + e.getMessage());
		}
		System.out.println("LeseThread beendet");
		main.setzeVerbindungsStatus(false);
	}
}
