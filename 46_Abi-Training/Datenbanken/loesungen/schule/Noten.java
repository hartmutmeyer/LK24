import java.awt.EventQueue;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

public class Noten extends JFrame {
	private static final int WIDTH = 350;
	private static final int HEIGHT = 250;
	private JTextField tfSchuelerId;
	private JTextField tfVorname;
	private JTextField tfNachname;
	private JButton btnLoeschen, btnAendern, btnNeu;
	private JComboBox<String> comboBoxNoten;
	private DefaultComboBoxModel<String> noten = new DefaultComboBoxModel<>();
	private Connection conn;
	private String schuelerID, vorname, nachname, kursID, note;

	public Noten(final String title) {
		super(title);
		datenbankOeffnen();
		createGUI();
	}

	private void createGUI() {
		setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		setSize(WIDTH, HEIGHT);
		JPanel contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		tfSchuelerId = new JTextField();
		tfSchuelerId.setBounds(108, 12, 114, 19);
		contentPane.add(tfSchuelerId);
		tfSchuelerId.setColumns(10);

		JButton btnSchuelerLaden = new JButton("laden");
		btnSchuelerLaden.addActionListener(e -> {
			schuelerID = tfSchuelerId.getText();
			if (datenbankSchuelerDatenLaden()) {
				btnLoeschen.setEnabled(true);
				btnAendern.setEnabled(true);
				btnNeu.setEnabled(true);
			}
		});
		btnSchuelerLaden.setBounds(233, 12, 98, 25);
		contentPane.add(btnSchuelerLaden);

		JLabel lblSchuelerId = new JLabel("Schüler ID:");
		lblSchuelerId.setBounds(12, 14, 78, 15);
		contentPane.add(lblSchuelerId);

		tfVorname = new JTextField();
		tfVorname.setEditable(false);
		tfVorname.setBounds(108, 57, 114, 19);
		contentPane.add(tfVorname);
		tfVorname.setColumns(10);

		JLabel lblVorname = new JLabel("Vorname:");
		lblVorname.setBounds(12, 59, 78, 17);
		contentPane.add(lblVorname);

		JLabel lblNachname = new JLabel("Nachname:");
		lblNachname.setBounds(12, 86, 84, 15);
		contentPane.add(lblNachname);

		tfNachname = new JTextField();
		tfNachname.setEditable(false);
		tfNachname.setBounds(108, 84, 114, 19);
		contentPane.add(tfNachname);
		tfNachname.setColumns(10);

		comboBoxNoten = new JComboBox<>(noten);
		comboBoxNoten.setBounds(108, 129, 226, 24);
		contentPane.add(comboBoxNoten);

		JLabel lblNoten = new JLabel("Noten:");
		lblNoten.setBounds(12, 134, 55, 15);
		contentPane.add(lblNoten);

		btnLoeschen = new JButton("löschen");
		btnLoeschen.addActionListener(e -> datenbankNoteLoeschen());
		btnLoeschen.setEnabled(false);
		btnLoeschen.setBounds(12, 178, 98, 25);
		contentPane.add(btnLoeschen);

		btnAendern = new JButton("ändern");
		btnAendern.addActionListener(e -> datenbankNoteAendern());
		btnAendern.setEnabled(false);
		btnAendern.setBounds(122, 178, 98, 25);
		contentPane.add(btnAendern);

		btnNeu = new JButton("neu");
		btnNeu.addActionListener(e -> datenbankNeueNote());
		btnNeu.setEnabled(false);
		btnNeu.setBounds(236, 178, 98, 25);
		contentPane.add(btnNeu);

		setLocationRelativeTo(null);
		setResizable(false);
		setVisible(true);
	}

	private void datenbankOeffnen() {
		try {
			conn = DriverManager.getConnection(
					"jdbc:mysql://localhost/schule?serverTimezone=UTC&useSSL=false", "root", "root");
		} catch (SQLException e) {
			System.out.println(e.getMessage());
			e.printStackTrace();
		}
	}

	private boolean datenbankSchuelerDatenLaden() {
		noten.removeAllElements();
		String cmdSQL = "SELECT vorname, nachname FROM schueler WHERE schueler_id = " + schuelerID;
		System.out.println(cmdSQL);

		try (
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(cmdSQL)
				) {
			if (rs.next()) {
				vorname = rs.getString("vorname");
				nachname = rs.getString("nachname");
				tfVorname.setText(vorname);
				tfNachname.setText(nachname);
			} else {
				JOptionPane.showMessageDialog(this, "Kein Schüler mit dieser ID vorhanden!");
				return false;
			}
		} catch (SQLException e) {
			System.out.println(e.getMessage());
			e.printStackTrace();
			return false;
		}

		cmdSQL = """
				SELECT kurs.fach, kurs.kurs_id, note.note
				FROM kurs
				JOIN note
				  ON kurs.kurs_id = note.note_kurs_id
				WHERE note.note_schueler_id = %s
				""".formatted(schuelerID);
		System.out.println(cmdSQL);

		try (
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(cmdSQL)
				) {
			while (rs.next()) {
				noten.addElement(rs.getString("fach") + "("
						+ rs.getString("kurs_id") + "): "
						+ rs.getString("note"));
			}
		} catch (SQLException e) {
			System.out.println(e.getMessage());
			e.printStackTrace();
		}
		return true;
	}

	private void datenbankNoteLoeschen() {
		String auswahl = (String) noten.getSelectedItem();
		if (auswahl == null) {
			return;
		}
		int i1 = auswahl.indexOf('(') + 1;
		int i2 = auswahl.indexOf(')');
		kursID = auswahl.substring(i1, i2);

		String cmdSQL = """
				DELETE FROM note
				WHERE note_schueler_id = %s
				  AND note_kurs_id = %s
				""".formatted(schuelerID, kursID);
		System.out.println(cmdSQL);

		int antwort = JOptionPane.showConfirmDialog(this, "Soll der Noteneintrag wirklich gelöscht werden?");
		if (antwort == JOptionPane.OK_OPTION) {
			try (Statement stmt = conn.createStatement()) {
				int ergebnis = stmt.executeUpdate(cmdSQL);
				if (ergebnis > 0) {
					datenbankSchuelerDatenLaden();
				}
			} catch (SQLException e) {
				System.out.println(e.getMessage());
				e.printStackTrace();
			}
		}
	}

	private void datenbankNoteAendern() {
		String auswahl = (String) noten.getSelectedItem();
		if (auswahl == null) {
			return;
		}
		int i1 = auswahl.indexOf('(') + 1;
		int i2 = auswahl.indexOf(')');
		kursID = auswahl.substring(i1, i2);

		note = JOptionPane.showInputDialog(this, "Bitte die korrigierte Note eingeben:");
		if (note == null || note.isEmpty()) {
			return;
		}

		String cmdSQL = """
				UPDATE note
				SET note = %s
				WHERE note_schueler_id = %s
				  AND note_kurs_id = %s
				""".formatted(note, schuelerID, kursID);
		System.out.println(cmdSQL);

		try (Statement stmt = conn.createStatement()) {
			int ergebnis = stmt.executeUpdate(cmdSQL);
			if (ergebnis > 0) {
				datenbankSchuelerDatenLaden();
			}
		} catch (SQLException e) {
			System.out.println(e.getMessage());
			e.printStackTrace();
		}
	}

	private void datenbankNeueNote() {
		kursID = JOptionPane.showInputDialog(this, "Neuer Noteneintrag: Bitte die Kurs ID eingeben:");
		note = JOptionPane.showInputDialog(this, "Neuer Noteneintrag: Bitte die Note eingeben:");
		if (kursID == null || note == null || kursID.isEmpty() || note.isEmpty()) {
			return;
		}

		String cmdSQL = "INSERT INTO note VALUES (" + kursID + ", " + schuelerID + ", " + note + ")";
		System.out.println(cmdSQL);

		try (Statement stmt = conn.createStatement()) {
			int ergebnis = stmt.executeUpdate(cmdSQL);
			if (ergebnis > 0) {
				datenbankSchuelerDatenLaden();
			}
		} catch (SQLException e) {
			System.out.println(e.getMessage());
			e.printStackTrace();
		}
	}

	public static void main(final String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				new Noten("Noten");
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}
}
