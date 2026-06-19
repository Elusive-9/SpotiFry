package Main;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings("serial")
public class AddPanel extends JPanel implements ActionListener {
	private final static JPanel mainPanel = new JPanel(new BorderLayout());
	private final static JPanel northPanel = new JPanel(new GridLayout(6, 2, 2, 2));

	private final static JLabel artistNameLabel = new JLabel("Автор на песен");
	private final static JLabel songNameLabel = new JLabel("Име на песен");
	private final static JLabel songGenreLabel = new JLabel("Жанр на песен");
	private final static JLabel songDateLabel = new JLabel("Година на издаване");
	private final static JLabel songPlaylistLabel = new JLabel("Плейлист за запазване");
	
	private final static JTextField artistNameTextfield = new JTextField();
	private final static JTextField songNameTextfield = new JTextField();
	private final static JTextField songGenreTextfield = new JTextField();
	private final static JTextField songDateTextfield = new JTextField();
	
	static JComboBox<String> songPlaylistCombo = new JComboBox<String>();
	
	private final static JButton addRecordsButton = new JButton("Добави запис");
	
	private static JTable table;
	private static JScrollPane scroll;
	static DefaultTableModel tableModel;
	
	public AddPanel() {
		this.setLayout(new BorderLayout());
		this.setBackground(ApplicationFrame.GRAY_COLOR_20);
		
		tableModel = PlaylistPanel.setupTableModel(new String[]{ "Позиция в плейлист", "Плейлист", "Песен"});
		
		table = new JTable(tableModel);
		PlaylistPanel.styleJTable(table);
		scroll = new JScrollPane(table);
		PlaylistPanel.styleScroll(scroll, table);
		scroll.setPreferredSize(new Dimension(750, 340));
		
		setLabelAttributes(artistNameLabel);
		setLabelAttributes(songNameLabel);
		setLabelAttributes(songGenreLabel);
		setLabelAttributes(songDateLabel);
		setLabelAttributes(songPlaylistLabel);
		
		setTextfieldsAttributes(artistNameTextfield);
		setTextfieldsAttributes(songNameTextfield);
		setTextfieldsAttributes(songGenreTextfield);
		setTextfieldsAttributes(songDateTextfield);
		
		styleComboboxes(songPlaylistCombo);
		
		styleButtons(addRecordsButton);
		addRecordsButton.addActionListener(this);
		
		northPanel.setBackground(ApplicationFrame.GRAY_COLOR_20);
		northPanel.setBorder(BorderFactory.createLineBorder(new Color(70, 100, 70), 1));
		northPanel.add(artistNameLabel);
		northPanel.add(artistNameTextfield);
		northPanel.add(songNameLabel);
		northPanel.add(songNameTextfield);
		northPanel.add(songGenreLabel);
		northPanel.add(songGenreTextfield);
		northPanel.add(songDateLabel);
		northPanel.add(songDateTextfield);
		northPanel.add(songPlaylistLabel);
		northPanel.add(songPlaylistCombo);
		northPanel.add(new JLabel());
		northPanel.add(addRecordsButton);
		
		mainPanel.setOpaque(false);
		mainPanel.add(northPanel, BorderLayout.NORTH);
		mainPanel.add(scroll, BorderLayout.CENTER);
		
		this.add(mainPanel, BorderLayout.CENTER);
		
		DatabaseManager.refreshAddTable();
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String artistName = artistNameTextfield.getText();
		String songTitle = songNameTextfield.getText();
		String songGenre = songGenreTextfield.getText();
		
		if (e.getSource() == addRecordsButton) {
			if (!artistName.isEmpty() && artistName.length() <= 100 &&
				!songTitle.isEmpty() && songTitle.length() <= 100 &&
				!songGenre.isEmpty() && songGenre.length() <= 100 &&
				!songDateTextfield.getText().isEmpty() && 
				songDateTextfield.getText().chars().allMatch(Character::isDigit)) {
				
				int releaseYear = Math.round(Integer.parseInt(songDateTextfield.getText()));
				
				if (songPlaylistCombo.getSelectedItem() != null) {
					String playlistName = songPlaylistCombo.getSelectedItem().toString();
					DatabaseManager.addRecords(artistName, songTitle, releaseYear, songGenre, playlistName);
				}
			}
		}
		
		DatabaseManager.refreshAddTable();
		resetTextFields();
	}
	
	static void setLabelAttributes(JLabel label) {
		label.setFont(ApplicationFrame.BUTTONS_FONT);
		label.setForeground(ApplicationFrame.GRAY_COLOR_200);
		label.setHorizontalAlignment(JLabel.CENTER);
		label.setVerticalAlignment(JLabel.CENTER);
		label.setBorder(BorderFactory.createLineBorder(ApplicationFrame.GRAY_COLOR_40, 2));
	}
	
	static void setTextfieldsAttributes(JTextField field) {
		field.setFont(ApplicationFrame.BUTTONS_FONT);
		field.setHorizontalAlignment(JTextField.CENTER);
		field.setBackground(ApplicationFrame.GRAY_COLOR_200);
		field.setForeground(ApplicationFrame.GRAY_COLOR_20);
	}
	
	static void styleButtons(JButton button) {
		button.setOpaque(true);
		button.setBackground(ApplicationFrame.GRAY_COLOR_40);
		button.setForeground(ApplicationFrame.GRAY_COLOR_200);
		button.setFont(new Font("SansSerif", Font.BOLD, 24));
		button.setFocusPainted(false);
		button.setFocusable(false);
		button.setBorder(BorderFactory.createLineBorder(new Color(30, 80, 30), 2));
	}
	
	static void styleComboboxes(JComboBox<String> combo) {
		combo.setRenderer(ApplicationFrame.renderer);
		combo.setFont(new Font("Tahoma", Font.BOLD, 20));
		combo.setBackground(ApplicationFrame.GRAY_COLOR_200);
		combo.setForeground(ApplicationFrame.GRAY_COLOR_20);
		combo.setFocusable(false);
	}
	
	static void resetTextFields() {
		artistNameTextfield.setText("");
		songNameTextfield.setText("");
		songGenreTextfield.setText("");
		songDateTextfield.setText("");
	}
}