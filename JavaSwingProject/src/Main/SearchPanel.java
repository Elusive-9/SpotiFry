package Main;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings("serial")
public class SearchPanel extends JPanel implements ActionListener{
	private final static JPanel northPanel = new JPanel(new GridLayout(2, 5, 2, 2));
	private final static JPanel centerPanel = new JPanel(new BorderLayout());
	
	private final static JLabel songNameLabel = new JLabel("Име на песен");
	private final static JLabel songYearLabel = new JLabel("Година на издаване");
	
	static JTextField songNameText = new JTextField();
	static JTextField songYearText = new JTextField();
	
	private final static JButton searchButton = new JButton("Търси");
	
	private static JTable table;
	private static JScrollPane scroll;
	static DefaultTableModel tableModel;
	
	public SearchPanel() {
		this.setLayout(new BorderLayout());
		this.setBackground(ApplicationFrame.GRAY_COLOR_20);
		
		tableModel = PlaylistPanel.setupTableModel(new String[]{ "Автор", "Песен", "Жанр", "Плейлист", "Година" });
		table = new JTable(tableModel);
		PlaylistPanel.styleJTable(table);
		scroll = new JScrollPane(table);
		PlaylistPanel.styleScroll(scroll, table);
		
		AddPanel.setLabelAttributes(songNameLabel);
		AddPanel.setLabelAttributes(songYearLabel);
		
		AddPanel.setTextfieldsAttributes(songNameText);
		AddPanel.setTextfieldsAttributes(songYearText);
		
		AddPanel.styleButtons(searchButton);
		
		PlaylistPanel.setPanelBorder(northPanel);
		northPanel.setOpaque(false);
		northPanel.add(songNameLabel);
		northPanel.add(songYearLabel);
		northPanel.add(new JLabel());
		northPanel.add(songNameText);
		northPanel.add(songYearText);
		northPanel.add(searchButton);
		searchButton.addActionListener(this);
		    
		centerPanel.setOpaque(false);
		centerPanel.add(scroll, BorderLayout.CENTER);
		
		this.add(northPanel, BorderLayout.NORTH);
		this.add(centerPanel, BorderLayout.CENTER);
		
		DatabaseManager.refreshSearchTable();
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == searchButton) {
			String searchName = songNameText.getText();
			
			boolean isNameGood = (!searchName.isEmpty() && searchName.length() <= 100);
			boolean isYearGood = (!songYearText.getText().isEmpty() && songYearText.getText().chars().allMatch(Character::isDigit));
			
			if (isNameGood || isYearGood) {
				int searchYear = 0;
				
				if (isYearGood) {
					searchYear = Integer.parseInt(songYearText.getText());
				}
				DatabaseManager.searchSong(searchName, searchYear, isNameGood, isYearGood);
			}
			
			songNameText.setText("");
			songYearText.setText("");
		}
	}
}