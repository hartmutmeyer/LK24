import java.awt.EventQueue;
import java.awt.Font;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

public class TierdatenbankWiederholung extends JFrame {

	private JPanel contentPane;
	private JTextField tfBesitzerID;
	private JTextField tfVorname;
	private JTextField tfNachname;
	private DefaultListModel<String> tiere = new DefaultListModel<>();
	private JList<String> listTiere = new JList<>(tiere);

	public TierdatenbankWiederholung() {
		createGUI();
	}

	protected void besitzerLaden() {
		dbBesitzerLaden();
	}

	protected void besitzerLoeschen() {
		dbBesitzerLoeschen();
	}

	private void dbBesitzerLaden() {
		String besitzerID = tfBesitzerID.getText();
		String cmdSQL = """
				SELECT besitzer.vorname, besitzer.nachname, tier.name, tier.tierart
				FROM besitzer
				JOIN beziehung
				  ON besitzer.besitzer_id = beziehung.beziehung_besitzer_id
				JOIN tier
				  ON tier.tier_id = beziehung.beziehung_tier_id
				WHERE besitzer.besitzer_id = %s
				  AND tier.lebendig = 'ja'
				""".formatted(besitzerID);

		System.out.println(cmdSQL);

		try (
				Connection conn = DriverManager.getConnection(
						"jdbc:mysql://localhost/haustier?serverTimezone=UTC", "root", "root");
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(cmdSQL)
				) {
			tiere.clear();
			tfVorname.setText("");
			tfNachname.setText("");
			boolean gefunden = false;

			while (rs.next()) {
				gefunden = true;
				tiere.addElement(rs.getString("name") + " (" + rs.getString("tierart") + ")");
				tfVorname.setText(rs.getString("vorname"));
				tfNachname.setText(rs.getString("nachname"));
			}

			if (!gefunden) {
				System.out.println("Einen Besitzer mit dieser ID gibt es nicht!");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private void dbBesitzerLoeschen() {
		int ergebnis = 0;
		String besitzerID = tfBesitzerID.getText();
		String sql = "DELETE FROM besitzer WHERE besitzer_id = " + besitzerID;

		System.out.println(sql);

		try (
				Connection conn = DriverManager.getConnection(
						"jdbc:mysql://localhost/haustier?serverTimezone=UTC", "root", "root");
				Statement stmt = conn.createStatement()
				) {
			ergebnis = stmt.executeUpdate(sql);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		tiere.clear();
		tfVorname.setText("");
		tfNachname.setText("");
		if (ergebnis == 1) {
			System.out.println("Der Besitzer mit der ID " + besitzerID + " wurde gelöscht.");
		} else {
			System.out.println("Einen Besitzer mit dieser ID gibt es nicht!");
		}
	}

	private void createGUI() {
		setTitle("Haustier-Datenbank: Wiederholung");
		setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 300);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		JLabel lblBesitzerNr = new JLabel("BesitzerNr:");
		lblBesitzerNr.setFont(new Font("Dialog", Font.PLAIN, 12));
		lblBesitzerNr.setBounds(12, 12, 69, 15);
		contentPane.add(lblBesitzerNr);

		tfBesitzerID = new JTextField();
		lblBesitzerNr.setLabelFor(tfBesitzerID);
		tfBesitzerID.setBounds(84, 10, 47, 19);
		contentPane.add(tfBesitzerID);
		tfBesitzerID.setColumns(10);

		JLabel lblVorname = new JLabel("Vorname:");
		lblVorname.setFont(new Font("Dialog", Font.PLAIN, 12));
		lblVorname.setBounds(12, 52, 61, 15);
		contentPane.add(lblVorname);

		tfVorname = new JTextField();
		tfVorname.setEditable(false);
		lblVorname.setLabelFor(tfVorname);
		tfVorname.setBounds(84, 50, 114, 19);
		contentPane.add(tfVorname);
		tfVorname.setColumns(10);

		JLabel lblNachname = new JLabel("Nachname:");
		lblNachname.setFont(new Font("Dialog", Font.PLAIN, 12));
		lblNachname.setBounds(224, 52, 69, 15);
		contentPane.add(lblNachname);

		tfNachname = new JTextField();
		tfNachname.setEditable(false);
		lblNachname.setLabelFor(tfNachname);
		tfNachname.setBounds(300, 50, 134, 19);
		contentPane.add(tfNachname);
		tfNachname.setColumns(10);

		JLabel lblTiere = new JLabel("Tiere:");
		lblTiere.setFont(new Font("Dialog", Font.PLAIN, 12));
		lblTiere.setBounds(12, 100, 55, 15);
		contentPane.add(lblTiere);

		listTiere.setBounds(12, 121, 422, 142);
		contentPane.add(listTiere);

		JButton btnLaden = new JButton("Laden");
		btnLaden.addActionListener(arg0 -> besitzerLaden());
		btnLaden.setFont(new Font("Dialog", Font.PLAIN, 12));
		btnLaden.setBounds(224, 7, 95, 25);
		contentPane.add(btnLaden);

		JButton btnLoeschen = new JButton("Löschen");
		btnLoeschen.addActionListener(e -> besitzerLoeschen());
		btnLoeschen.setFont(new Font("Dialog", Font.PLAIN, 12));
		btnLoeschen.setBounds(339, 7, 95, 25);
		contentPane.add(btnLoeschen);
	}

	public static void main(String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				TierdatenbankWiederholung frame = new TierdatenbankWiederholung();
				frame.setVisible(true);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}
}
