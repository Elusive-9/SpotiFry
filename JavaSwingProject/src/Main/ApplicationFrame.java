package Main;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;

@SuppressWarnings("serial")
public class ApplicationFrame extends JFrame {
	private static final String APP_TITLE = "SpotiFry [version 0.0.1]";

	private static final int APP_WIDTH = 1000;
	private static final int APP_HEIGHT = 700;

	private static final ImageIcon APP_ICON = new ImageIcon("resources/SpotiFryIcon.png");

	private static CardLayout contentCardLayout = new CardLayout();

	private static final JPanel MENU_PANEL = new JPanel();
	private static final JPanel HEADING_PANEL = new JPanel();
	private static final JPanel HEADING_RIGHT_PANEL = new JPanel();
	private static JPanel AppContentPanel = new JPanel();

	private static final JLabel APP_HEADING = new JLabel();
	private static final JLabel LOGO_LABEL = new JLabel();
	private static final JLabel currentPanelLabel = new JLabel();

	private static JButton playlistButton = new JButton();
	private static JButton addButton = new JButton();
	private static JButton editButton = new JButton();
	private static JButton searchButton = new JButton();
	private static JButton currentClicked = new JButton();
	private static JButton previousClicked = new JButton();

	private static final Font BUTTONS_SIGNS_FONT = new Font("SansSerif", Font.BOLD, 64);
	static final Font BUTTONS_FONT = new Font("Tahoma", Font.BOLD, 20);
	
	static final Color GRAY_COLOR_20 = new Color(20, 20, 20);
	static final Color GRAY_COLOR_40 = new Color(40, 40, 40);
	static final Color GRAY_COLOR_200 = new Color(200, 200, 200);
	
	final static DefaultListCellRenderer renderer = new DefaultListCellRenderer();
	
	public ApplicationFrame() {
		new DatabaseManager();

		this.setTitle(APP_TITLE);
		this.setIconImage(APP_ICON.getImage());
		this.setSize(APP_WIDTH, APP_HEIGHT);
		
		// this.setDefaultCloseOperation(EXIT_ON_CLOSE);
		this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		// Прекратяване на връзката с базата данни при натискане на бутона 
		// за затваряне на приложението.
		this.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				try {
					if (!DatabaseManager.connection.isClosed()) {
						DatabaseManager.connection.close();
					}
				} catch (SQLException e1) {
					e1.printStackTrace();
				}
				System.exit(0);
			}
		});
		
		this.setLocation(324, 60);
		this.setResizable(true);
		this.setLayout(new BorderLayout());
		this.setBackground(GRAY_COLOR_20);
		renderer.setHorizontalAlignment(JLabel.CENTER);
		renderer.setVerticalAlignment(JLabel.CENTER);
		UIManager.put("Button.select", new Color(70, 70, 70));
		UIManager.put("TableHeader.cellBorder", BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(70, 100, 70)));
		
		createLogo();
		playlistButton = createStyledButton("▷", "Плейлисти");
		searchButton = createStyledButton("🔍", "Търси");
		addButton = createStyledButton("➕", "Добави запис");
		editButton = createStyledButton("🖍", "Промени запис");

		HEADING_PANEL.setBackground(GRAY_COLOR_40);
		HEADING_PANEL.setLayout(new BorderLayout());
		HEADING_PANEL.setPreferredSize(new Dimension(872, 128));
		HEADING_PANEL.setBorder(BorderFactory.createLineBorder(new Color(30, 80, 30), 2));

		APP_HEADING.setText("S    P    O    T    I    F    R    Y");
		APP_HEADING.setHorizontalAlignment(JLabel.CENTER);
		APP_HEADING.setVerticalAlignment(JLabel.NORTH);
		APP_HEADING.setFont(new Font("SansSerif", Font.BOLD, 52));
		APP_HEADING.setForeground(new Color(150, 200, 150));
		APP_HEADING.setBackground(GRAY_COLOR_20);
		APP_HEADING.setOpaque(true);

		currentPanelLabel.setHorizontalAlignment(JLabel.LEFT);
		currentPanelLabel.setVerticalAlignment(JLabel.CENTER);
		currentPanelLabel.setFont(new Font("SansSerif", Font.PLAIN, 28));
		currentPanelLabel.setForeground(new Color(64, 180, 64));
		currentPanelLabel.setBackground(GRAY_COLOR_40);

		MENU_PANEL.setBackground(GRAY_COLOR_20);
		MENU_PANEL.setPreferredSize(new Dimension(128, 572));
		MENU_PANEL.setLayout(new GridLayout(0, 1));
		MENU_PANEL.setBorder(BorderFactory.createLineBorder(GRAY_COLOR_20, 1));
		MENU_PANEL.add(playlistButton);
		MENU_PANEL.add(searchButton);
		MENU_PANEL.add(addButton);
		MENU_PANEL.add(editButton);

		AppContentPanel.setBackground(GRAY_COLOR_20);
		AppContentPanel.setLayout(contentCardLayout);
		AppContentPanel.add(createWelcomePanel(), "WELCOME");
		AppContentPanel.add(new PlaylistPanel(), "PLAYLIST");
		AppContentPanel.add(new SearchPanel(), "SEARCH");
		AppContentPanel.add(new AddPanel(), "ADD");
		AppContentPanel.add(new EditPanel(), "EDIT");
		contentCardLayout.show(AppContentPanel, "WELCOME");

		HEADING_RIGHT_PANEL.setLayout(new BorderLayout());
		HEADING_RIGHT_PANEL.add(APP_HEADING, BorderLayout.NORTH);
		HEADING_RIGHT_PANEL.add(currentPanelLabel, BorderLayout.WEST);
		HEADING_RIGHT_PANEL.setOpaque(false);

		HEADING_PANEL.add(LOGO_LABEL, BorderLayout.WEST);
		HEADING_PANEL.add(HEADING_RIGHT_PANEL, BorderLayout.CENTER);

		this.add(HEADING_PANEL, BorderLayout.NORTH);
		this.add(MENU_PANEL, BorderLayout.WEST);
		this.add(AppContentPanel, BorderLayout.CENTER);
		this.pack();
		this.setVisible(true);
	}

	private static void createLogo() {
		LOGO_LABEL.setIcon(APP_ICON);
		LOGO_LABEL.setOpaque(true);
		LOGO_LABEL.setBackground(new Color(30, 80, 30));
		LOGO_LABEL.setHorizontalAlignment(JLabel.CENTER);
		LOGO_LABEL.setVerticalAlignment(JLabel.CENTER);
		LOGO_LABEL.setPreferredSize(new Dimension(126, 128));
	}

	private static JPanel createWelcomePanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setOpaque(false);

		JLabel labelOne = new JLabel("Добре дошли!");
		labelOne.setHorizontalAlignment(JLabel.CENTER);
		labelOne.setVerticalAlignment(JLabel.BOTTOM);
		labelOne.setFont(new Font("SansSerif", Font.BOLD, 64));
		labelOne.setForeground(new Color(64, 180, 64));

		JLabel labelTwo = new JLabel("Версия: 0.0.1");

		Image originalImage = APP_ICON.getImage();
		Image scaledImage = originalImage.getScaledInstance(400, 400, Image.SCALE_SMOOTH);
		ImageIcon scaledIcon = new ImageIcon(scaledImage);
		labelTwo.setIcon(scaledIcon);

		labelTwo.setHorizontalAlignment(JLabel.CENTER);
		labelTwo.setVerticalAlignment(JLabel.CENTER);
		labelTwo.setHorizontalTextPosition(JLabel.CENTER);
		labelTwo.setVerticalTextPosition(JLabel.BOTTOM);
		labelTwo.setPreferredSize(new Dimension(400, 400));
		labelTwo.setFont(new Font("SansSerif", Font.BOLD, 42));
		labelTwo.setForeground(new Color(100, 150, 100));

		panel.add(labelOne, BorderLayout.NORTH);
		panel.add(labelTwo, BorderLayout.CENTER);

		return panel;
	}

	private static void handleButtonColorStates(JButton button, JLabel signLabel) {
		button.getModel().addChangeListener(e -> {
			ButtonModel model = (ButtonModel) e.getSource();

			if (model.isPressed() && model.isArmed()) {
				currentClicked = button;
				if (previousClicked != currentClicked) {
					previousClicked.setBackground(GRAY_COLOR_40);
					previousClicked.setBorder(BorderFactory.createLineBorder(new Color(30, 80, 30), 2));
				}

				button.setBackground(GRAY_COLOR_20);
				button.setBorder(BorderFactory.createLineBorder(GRAY_COLOR_20, 2));
				signLabel.setForeground(new Color(64, 180, 64));

				if (button == playlistButton) {
					currentPanelLabel.setText("    ☰➤  Вашите плейлисти");
					contentCardLayout.show(AppContentPanel, "PLAYLIST");
					DatabaseManager.refreshPlaylistTable();
					PlaylistPanel.addPlaylistTextfield.setText("");
				} else if (button == searchButton) {
					currentPanelLabel.setText("    ☰➤  Потърсете песен");
					contentCardLayout.show(AppContentPanel, "SEARCH");
					DatabaseManager.refreshSearchTable();
					SearchPanel.songNameText.setText("");
					SearchPanel.songYearText.setText("");
				} else if (button == addButton) {
					currentPanelLabel.setText("    ☰➤  Добавете запис");
					contentCardLayout.show(AppContentPanel, "ADD");
					DatabaseManager.refreshAddTable();
					AddPanel.resetTextFields();
				} else if (button == editButton) {
					currentPanelLabel.setText("    ☰➤  Променете запис");
					contentCardLayout.show(AppContentPanel, "EDIT");
					EditPanel.artistNameTextfield.setText("");
					EditPanel.clearSongTextFields();
					DatabaseManager.refreshEditArtistsTable();
					DatabaseManager.refreshEditSongsTable();
				}
			} else if (model.isRollover()) {
				if (button != currentClicked) {
					button.setBackground(new Color(30, 30, 30));
				}
				signLabel.setForeground(new Color(100, 150, 100));
			} else {
				if (button == currentClicked) {
					button.setBackground(GRAY_COLOR_20);
					previousClicked = currentClicked;
				} else {
					button.setBackground(GRAY_COLOR_40);
				}
				signLabel.setForeground(GRAY_COLOR_200);
			}
		});
	}

	private static JButton createStyledButton(String labelSign, String buttonText) {
		JButton button = new JButton();

		button.setLayout(new BorderLayout());
		button.setBorderPainted(true);
		button.setContentAreaFilled(false);
		button.setOpaque(true);
		button.setBackground(GRAY_COLOR_40);
		button.setForeground(GRAY_COLOR_200);
		button.setFont(BUTTONS_FONT);
		button.setFocusPainted(false);
		button.setFocusable(false);
		button.setBorder(BorderFactory.createLineBorder(new Color(30, 80, 30), 2));

		JLabel signLabel = new JLabel();
		signLabel.setText(labelSign);
		signLabel.setFocusable(false);
		signLabel.setOpaque(false);
		signLabel.setFont(BUTTONS_SIGNS_FONT);
		signLabel.setForeground(GRAY_COLOR_200);
		signLabel.setBorder(null);
		signLabel.setHorizontalAlignment(JLabel.CENTER);
		signLabel.setVerticalAlignment(JLabel.CENTER);

		JLabel textLabel = new JLabel();
		textLabel.setText("<html><center>" + buttonText + "</center></html>");
		textLabel.setFocusable(false);
		textLabel.setOpaque(false);
		textLabel.setFont(BUTTONS_FONT);
		textLabel.setForeground(GRAY_COLOR_200);
		textLabel.setBorder(null);
		textLabel.setHorizontalAlignment(JLabel.CENTER);
		textLabel.setVerticalAlignment(JLabel.CENTER);

		button.add(signLabel, BorderLayout.NORTH);
		button.add(textLabel, BorderLayout.CENTER);

		handleButtonColorStates(button, signLabel);

		return button;
	}
}