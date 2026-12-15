import java.net.ServerSocket;
import java.net.Socket;

public class MainThread extends Thread {

	private static final int PORT = 33333;

	@Override
	public void run() {
		try (ServerSocket main = new ServerSocket(PORT)) {
			System.out.println("Mainsocket angelegt");
			while (true) {
				Socket sock = main.accept();
				ClientThread thread = new ClientThread(sock);
				thread.start();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
