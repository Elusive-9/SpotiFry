package Main;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings("serial")
public class EditPanel extends JPanel implements ActionListener, MouseListener {
	private final static JPanel westPanel = new JPanel(new BorderLayout());
	private final static JPanel westPlaceHolder = new JPanel(new GridLayout(2, 2, 2, 2));
	private final static JPanel eastPanel = new JPanel(new BorderLayout());
	private final static JPanel eastPlaceHolder = new JPanel(new GridLayout(4, 2, 2, 2));
	
	private final static JLabel artistNameLabel = new JLabel("Име на автор");
	private final static JLabel songNameLabel = new JLabel("Име на песен");
	private final static JLabel songGenreLabel = new JLabel("Жанр");
	private final static JLabel songDateLabel = new JLabel("Година");
	
	final static JTextField artistNameTextfield = new JTextField();
	private final static JTextField songNameTextfield = new JTextField();
	private final static JTextField songGenreTextfield = new JTextField();
	private final static JTextField songDateTextfield = new JTextField();
	
	private static String artistName = "";
	private static String songName = "";
	
	private final static JButton editArtistButton = new JButton("Промени автор");
	private final static JButton deleteArtistButton = new JButton("Изтрий автор");
	private final static JButton editSongButton = new JButton("Промени песен");
	private final static JButton deleteSongButton = new JButton("Изтрий песен");
	
	private static JTable artistTable;
	private static JTable songTable;
	
	private static JScrollPane artistScroll;
	private static JScrollPane songScroll;
	
	static DefaultTableModel artistTableModel;
	static DefaultTableModel songTableModel;
	
	public EditPanel() {
		this.setLayout(new GridLayout(1, 2));
		this.setBackground(ApplicationFrame.GRAY_COLOR_20);
		
		artistTableModel = PlaylistPanel.setupTableModel(new String[]{"Списък с автори"});
		songTableModel = PlaylistPanel.setupTableModel(new String[]{"Песен", "Жанр", "Година"});
		
		artistTable = new JTable(artistTableModel);
		PlaylistPanel.styleJTable(artistTable);
		artistTable.addMouseListener(this);
		
		artistScroll = new JScrollPane(artistTable);
		PlaylistPanel.styleScroll(artistScroll, artistTable);
		artistScroll.setPreferredSize(new Dimension(375, 300));
		
		songTable = new JTable(songTableModel);
		PlaylistPanel.styleJTable(songTable);
		songTable.addMouseListener(this);
		
		songScroll = new JScrollPane(songTable);
		PlaylistPanel.styleScroll(songScroll, songTable);
		songScroll.setPreferredSize(new Dimension(375, 300));
		
		AddPanel.styleButtons(editArtistButton);
		AddPanel.styleButtons(editSongButton);
		AddPanel.styleButtons(deleteArtistButton);
		AddPanel.styleButtons(deleteSongButton);
		editArtistButton.setFont(new Font("SansSerif", Font.BOLD, 20));
		editSongButton.setFont(new Font("SansSerif", Font.BOLD, 20));
		deleteArtistButton.setFont(new Font("SansSerif", Font.BOLD, 20));
		deleteSongButton.setFont(new Font("SansSerif", Font.BOLD, 20));
		
		editArtistButton.addActionListener(this);
		editSongButton.addActionListener(this);
		deleteArtistButton.addActionListener(this);
		deleteSongButton.addActionListener(this);
		
		AddPanel.setLabelAttributes(artistNameLabel);
		AddPanel.setLabelAttributes(songNameLabel);
		AddPanel.setLabelAttributes(songGenreLabel);
		AddPanel.setLabelAttributes(songDateLabel);
		
		AddPanel.setTextfieldsAttributes(artistNameTextfield);
		AddPanel.setTextfieldsAttributes(songNameTextfield);
		AddPanel.setTextfieldsAttributes(songGenreTextfield);
		AddPanel.setTextfieldsAttributes(songDateTextfield);
		
		westPanel.setOpaque(false);
		westPlaceHolder.setOpaque(false);
		westPlaceHolder.add(artistNameLabel);
		westPlaceHolder.add(artistNameTextfield);
		westPlaceHolder.add(editArtistButton);
		westPlaceHolder.add(deleteArtistButton);
		westPlaceHolder.setPreferredSize(new Dimension(375, 80));
		westPanel.add(westPlaceHolder, BorderLayout.NORTH);
		westPanel.add(artistScroll, BorderLayout.CENTER);
		
		eastPanel.setOpaque(false);
		eastPlaceHolder.setOpaque(false);
		eastPlaceHolder.add(songNameLabel);
		eastPlaceHolder.add(songNameTextfield);
		eastPlaceHolder.add(songGenreLabel);
		eastPlaceHolder.add(songGenreTextfield);
		eastPlaceHolder.add(songDateLabel);
		eastPlaceHolder.add(songDateTextfield);
		eastPlaceHolder.add(editSongButton);
		eastPlaceHolder.add(deleteSongButton);
		eastPlaceHolder.setPreferredSize(new Dimension(375, 160));
		eastPanel.add(eastPlaceHolder, BorderLayout.NORTH);
		eastPanel.add(songScroll, BorderLayout.CENTER);
		
		this.add(westPanel);
		this.add(eastPanel);
		
		DatabaseManager.refreshEditArtistsTable();
		DatabaseManager.refreshEditSongsTable();
	}
	
	static void clearSongTextFields() {
		songNameTextfield.setText("");
		songGenreTextfield.setText("");
		songDateTextfield.setText("");
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == editArtistButton) {
			if (!artistName.isEmpty()) {
				String newArtistName = artistNameTextfield.getText();
				
				if (!newArtistName.isEmpty() && newArtistName.length() <= 100) {
					DatabaseManager.updateArtist(artistName, newArtistName);
					DatabaseManager.refreshEditArtistsTable();
				}
			}
			artistNameTextfield.setText("");
		} else if (e.getSource() == deleteArtistButton) {
			if (!artistName.isEmpty()) {
				DatabaseManager.removeArtist(artistName);
				DatabaseManager.refreshEditArtistsTable();
			}
			artistNameTextfield.setText("");
		} else if (e.getSource() == editSongButton) {
			if (!songName.isEmpty()) {
				String newSongName = songNameTextfield.getText();
				String newSongGenre = songGenreTextfield.getText();
				
				if (!newSongName.isEmpty() && newSongName.length() <= 100 &&
					!newSongGenre.isEmpty() && newSongGenre.length() <= 100 &&
					!songDateTextfield.getText().isEmpty() &&
					songDateTextfield.getText().chars().allMatch(Character::isDigit)) {
					
					int newSongReleaseDate = Integer.parseInt(songDateTextfield.getText());
					
					DatabaseManager.updateSong(songName, newSongName, newSongGenre, newSongReleaseDate);
					DatabaseManager.refreshEditSongsTable();
				}
			}
			clearSongTextFields();
		} else if (e.getSource() == deleteSongButton) {
			if (!songName.isEmpty()) {
				DatabaseManager.removeSong(songName);
				DatabaseManager.refreshEditSongsTable();
			}
			clearSongTextFields();
		}
	}

	@Override
	public void mouseClicked(MouseEvent e) {}
	@Override
	public void mousePressed(MouseEvent e) {
		if (e.getSource() == artistTable) {
			int artistRow = artistTable.getSelectedRow();
			artistName = artistTable.getValueAt(artistRow, 0).toString();
			artistNameTextfield.setText(artistTable.getValueAt(artistRow, 0).toString());
		} else if (e.getSource() == songTable) {
			int songRow = songTable.getSelectedRow();
			songName = songTable.getValueAt(songRow, 0).toString();
			songNameTextfield.setText(songTable.getValueAt(songRow, 0).toString());
			songGenreTextfield.setText(songTable.getValueAt(songRow, 1).toString());
			songDateTextfield.setText(songTable.getValueAt(songRow, 2).toString());
		}
	}
	@Override
	public void mouseReleased(MouseEvent e) {}
	@Override
	public void mouseEntered(MouseEvent e) {}
	@Override
	public void mouseExited(MouseEvent e) {}
}