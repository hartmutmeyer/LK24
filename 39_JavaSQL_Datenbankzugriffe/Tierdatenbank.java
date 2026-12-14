import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

public class Tierdatenbank extends JFrame {
	// globale Variablen
	private static final int WIDTH = 250;
	private static final int HEIGHT = 200;
	private DefaultListModel<String> tierliste = new DefaultListModel<>();

	public Tierdatenbank(final String title) {
		super(title);
		createGUI();
		datenbankAbfrage();
	}

	private void datenbankAbfrage() {
		try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/haustier?serverTimezone=UTC", "root", "root");
				Statement stmt = conn.createStatement()) {
			ResultSet rs = stmt.executeQuery("SELECT name, tierart FROM tier");
			while (rs.next()) {
				tierliste.addElement(rs.getString("name") + ", " + rs.getString("tierart"));
			}
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Fehlermeldung", JOptionPane.ERROR_MESSAGE);
			e.printStackTrace();
		}
	}

	private void createGUI() {
		setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		JPanel contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(new BorderLayout(0, 0));
		contentPane.setPreferredSize(new Dimension(WIDTH, HEIGHT));
		setContentPane(contentPane);
		JLabel lblTierListe = new JLabel();
		lblTierListe.setText("Liste aller Tiere:");
		contentPane.add("North", lblTierListe);
		JList<String> listTiere = new JList<>(tierliste);
		contentPane.add("Center", listTiere);
		pack();
		setLocationRelativeTo(null);
		setResizable(true);
		setVisible(true);
	}

	public static void main(final String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				new Tierdatenbank("Haustier-Datenbank");
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}
}