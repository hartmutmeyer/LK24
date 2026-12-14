package db.blob;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.EventQueue;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Random;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

public class ImageDB extends JFrame {

	private JPanel contentPane;
	private Connection con;
	private Random random = new Random();
	private int imageID = 1;
	private int anzahlBilder = 0;
	private JButton btnImage;

	public ImageDB() {
		con = getConnection();
		anzahlBilder = getAnzahlBilder();
		createGUI();
	}

	private void createGUI() {
		setTitle("ImageDB");
		setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 300);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(new BorderLayout(0, 0));
		setContentPane(contentPane);

		JButton btnBrowse = new JButton("Browse");
		btnBrowse.setAlignmentX(Component.CENTER_ALIGNMENT);
		btnBrowse.addActionListener(e -> browseForNewImageFile());
		contentPane.add(btnBrowse, BorderLayout.NORTH);

		btnImage = new JButton() {
			@Override
			public void paint(Graphics g) {
				BufferedImage img = getImageById(imageID); // pass valid imageID
				if (img != null) {
					BufferedImage scaledImage = scaleImage(img, btnImage.getWidth(), btnImage.getHeight(), Color.DARK_GRAY);
					int x = (btnImage.getWidth() - scaledImage.getWidth()) / 2;
					int y = (btnImage.getHeight() - scaledImage.getHeight()) / 2;
					g.setColor(Color.DARK_GRAY);
					g.fillRect(0, 0, btnImage.getWidth(), btnImage.getHeight());
					g.drawImage(scaledImage, x, y, this);
				}
			}
		};
		btnImage.addActionListener(e -> getRandomImage());
		contentPane.add(btnImage, BorderLayout.CENTER);
	}

	private Connection getConnection() {
		try {
			// Creating connection to DB
			String url = "jdbc:mysql://localhost:3306/images?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";
			return DriverManager.getConnection(url, "root", "root");
		} catch (Exception ex) {
			System.out.println(ex.getMessage());
			return null;
		}
	}

	private int getAnzahlBilder() {
		int anzahl = 0;
		String query = "SELECT COUNT(*) FROM image";
		try (
				PreparedStatement stmt = con.prepareStatement(query);
				ResultSet rs = stmt.executeQuery()
				) {
			if (rs.next()) {
				anzahl = rs.getInt(1);
			}
		} catch (Exception ex) {
			System.out.println("Fehler beim Ermitteln der Anzahl der Bilder: " + ex.getMessage());
		}
		return anzahl;
	}

	private void getRandomImage() {
		if (anzahlBilder > 1) {
			int currentImageID = imageID;
			while (currentImageID == imageID) {
				imageID = random.nextInt(anzahlBilder) + 1;
			}
		}
		repaint();
	}

	private boolean imageWrite2DB(File file) {
		String query = "INSERT INTO image (img) VALUES (?)";
		try (
				FileInputStream io = new FileInputStream(file);
				PreparedStatement stmt = con.prepareStatement(query)
				) {
			stmt.setBinaryStream(1, io, (int) file.length());
			if (stmt.executeUpdate() == 1) {
				return true;
			}
		} catch (Exception ex) {
			System.out.println("Fehler beim Einfügen: " + ex.getMessage());
		}
		return false;
	}

	private BufferedImage getImageById(int id) {
		String query = "SELECT img FROM image WHERE img_id = ?";
		BufferedImage buffImg = null;
		try (PreparedStatement stmt = con.prepareStatement(query)) {
			stmt.setInt(1, id);
			try (ResultSet result = stmt.executeQuery()) {
				if (result.next()) {
					InputStream img = result.getBinaryStream(1); // reading image as InputStream
					buffImg = ImageIO.read(img);                 // decoding the InputStream as BufferedImage
				}
			}
		} catch (Exception ex) {
			System.out.println(ex.getMessage());
		}
		return buffImg;
	}

	private BufferedImage scaleImage(BufferedImage img, int width, int height, Color background) {
		int imgWidth = img.getWidth();
		int imgHeight = img.getHeight();
		if (imgWidth * height < imgHeight * width) {
			width = imgWidth * height / imgHeight;
		} else {
			height = imgHeight * width / imgWidth;
		}
		BufferedImage newImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = newImage.createGraphics();
		try {
			g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
					RenderingHints.VALUE_INTERPOLATION_BICUBIC);
			g.setBackground(background);
			g.clearRect(0, 0, width, height);
			g.drawImage(img, 0, 0, width, height, null);
		} finally {
			g.dispose();
		}
		return newImage;
	}

	private void browseForNewImageFile() {
		JFileChooser chooser = new JFileChooser();
		int returnVal = chooser.showOpenDialog(null);
		if (returnVal == JFileChooser.APPROVE_OPTION) {
			File file = chooser.getSelectedFile(); // path to image
			if (imageWrite2DB(file)) { // inserting image into database
				JOptionPane.showMessageDialog(this, "Image inserted.", "ImageDemo", JOptionPane.PLAIN_MESSAGE);
			} else {
				JOptionPane.showMessageDialog(this, "Failed to insert image.", "ImageDemo", JOptionPane.ERROR_MESSAGE);
			}
			anzahlBilder = getAnzahlBilder();
			repaint();
		}
	}

	public static void main(String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				ImageDB frame = new ImageDB();
				frame.setVisible(true);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}
}
