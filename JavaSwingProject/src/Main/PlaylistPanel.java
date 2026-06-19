package Main;

import java.awt.BorderLayout;
import java.awt.Color;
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
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings("serial")
public class PlaylistPanel extends JPanel implements ActionListener {
	private final static JPanel mainPanel = new JPanel(new BorderLayout());
	private final static JPanel mainNorthPlaceHolderPanel = new JPanel(new BorderLayout());
	private final static JPanel PhTopPanel = new JPanel(new GridLayout(1, 3, 2, 2));
	private final static JPanel PhBottomPanel = new JPanel(new GridLayout(1, 2, 2, 2));

	private final static JButton addPlaylistButton = new JButton("Добави");
	private final static JButton removePlaylistButton = new JButton("Изтрий плейлист");

	private final static JLabel addPlaylistLabel = new JLabel("Име на плейлист");

	final static JTextField addPlaylistTextfield = new JTextField();

	static JComboBox<String> playlistsCombo = new JComboBox<String>();

	private static JTable playlistsTable;
	private static JScrollPane playlistScroll;
	static DefaultTableModel tableModel;
	
	public PlaylistPanel() {
		tableModel = setupTableModel(new String[]{ "Автор", "Име", "Жанр", "Година"});

		playlistsTable = new JTable(tableModel);
		styleJTable(playlistsTable);
		playlistScroll = new JScrollPane(playlistsTable);
		styleScroll(playlistScroll, playlistsTable);
		
		this.setLayout(new BorderLayout());
		this.setBackground(ApplicationFrame.GRAY_COLOR_20);

		mainPanel.setOpaque(false);
		mainNorthPlaceHolderPanel.setOpaque(false);

		addPlaylistLabel.setFont(ApplicationFrame.BUTTONS_FONT);
		addPlaylistLabel.setForeground(ApplicationFrame.GRAY_COLOR_200);
		addPlaylistLabel.setHorizontalAlignment(JLabel.CENTER);

		addPlaylistTextfield.setFont(ApplicationFrame.BUTTONS_FONT);
		addPlaylistTextfield.setHorizontalAlignment(JTextField.CENTER);
		addPlaylistTextfield.setBackground(ApplicationFrame.GRAY_COLOR_200);
		addPlaylistTextfield.setForeground(ApplicationFrame.GRAY_COLOR_20);

		AddPanel.styleButtons(addPlaylistButton);
		
		PhTopPanel.setOpaque(false);
		PhTopPanel.add(addPlaylistLabel);
		PhTopPanel.add(addPlaylistTextfield);
		PhTopPanel.add(addPlaylistButton);
		
		AddPanel.styleComboboxes(playlistsCombo);
		AddPanel.styleButtons(removePlaylistButton);
		
		PhBottomPanel.setOpaque(false);
		PhBottomPanel.add(playlistsCombo);
		PhBottomPanel.add(removePlaylistButton);

		addPlaylistButton.addActionListener(this);
		removePlaylistButton.addActionListener(this);

		setPanelBorder(mainNorthPlaceHolderPanel);
		mainNorthPlaceHolderPanel.add(PhTopPanel, BorderLayout.NORTH);
		mainNorthPlaceHolderPanel.add(PhBottomPanel, BorderLayout.SOUTH);
		mainPanel.add(mainNorthPlaceHolderPanel, BorderLayout.NORTH);
		mainPanel.add(playlistScroll, BorderLayout.CENTER);

		this.add(mainPanel, BorderLayout.CENTER);
		playlistsCombo.addActionListener(_ -> DatabaseManager.refreshPlaylistTable());
		
		playlistsTable.setModel(tableModel);
		DatabaseManager.refreshPlaylistCombo();
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == addPlaylistButton) {
			String playlistChoice = addPlaylistTextfield.getText();
			
			if (!playlistChoice.isEmpty() && playlistChoice.length() <= 100) {
				DatabaseManager.addPlaylist(playlistChoice);
			}
			
			addPlaylistTextfield.setText("");
		} else if (e.getSource() == removePlaylistButton) {
			if (playlistsCombo.getSelectedItem() != null) {
				String playlistName = getCurrentPlaylistChoice();
				if (!playlistName.isEmpty()) {
					DatabaseManager.removePlaylist(playlistName);
				}
			}
		}
	}
	
	static void setPanelBorder(JPanel panel) {
		panel.setOpaque(false);
		panel.setBorder(BorderFactory.createLineBorder(new Color(30, 80, 30), 2));
	}
	
	static void styleJTable(JTable table) {
		DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
		centerRenderer.setHorizontalAlignment(JLabel.CENTER);
		centerRenderer.setVerticalAlignment(JLabel.CENTER);
		table.setDefaultRenderer(Object.class, centerRenderer);

		table.setFont(new Font("Tahoma", Font.PLAIN, 20));
		table.setBackground(ApplicationFrame.GRAY_COLOR_20);
		table.setForeground(new Color(128, 220, 128));
		table.setFocusable(false);

		table.setShowGrid(true);
		table.setGridColor(ApplicationFrame.GRAY_COLOR_40);
		table.setRowHeight(40);

		table.setSelectionBackground(new Color(70, 100, 70));
		table.setSelectionForeground(new Color(235, 235, 115));
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		table.getTableHeader().setReorderingAllowed(false);
		table.getTableHeader().setBackground(new Color(14, 60, 14));
		table.getTableHeader().setForeground(new Color(64, 180, 64));
		table.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 20));
		table.getTableHeader().setBorder(BorderFactory.createLineBorder(new Color(70, 100, 70), 1));
		table.getTableHeader().setResizingAllowed(false);
		table.getTableHeader().setReorderingAllowed(false);
	}
	
	static void styleScroll(JScrollPane scroll, JTable table) {
		scroll.getViewport().setBackground(ApplicationFrame.GRAY_COLOR_20);
		scroll.setBackground(ApplicationFrame.GRAY_COLOR_20);
		scroll.setBorder(BorderFactory.createLineBorder(ApplicationFrame.GRAY_COLOR_20));
		scroll.setOpaque(false);
	}
	
	static DefaultTableModel setupTableModel(String[] columns) {
	    return new DefaultTableModel(columns, 0) {
	        @Override
	        public boolean isCellEditable(int row, int column) {
	            return false;
	        }
	    };
	}
	
	static String getCurrentPlaylistChoice() {
		if (playlistsCombo.getSelectedItem() != null) {
            return playlistsCombo.getSelectedItem().toString();
        }
		
		return "";
	}
}