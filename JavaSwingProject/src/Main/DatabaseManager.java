package Main;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
	static Connection connection;

	public DatabaseManager() {
		try {
			Class.forName("org.h2.Driver");

			if (connection == null || connection.isClosed()) {
				connection = DriverManager.getConnection(
						"jdbc:h2:tcp://localhost/D:/eclipse-workspace/JavaSwingProject/database/SpotiFryDatabase",
						"user1", "1234");
			}
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	static void refreshPlaylistCombo() {
		PreparedStatement statement = null;
	    ResultSet resultSet = null;
	    
	    try {
	        PlaylistPanel.playlistsCombo.removeAllItems();
	        
	        statement = connection.prepareStatement("select playlist_name from playlist order by playlist_name asc");
	        resultSet = statement.executeQuery();

	        while (resultSet.next()) {
	            PlaylistPanel.playlistsCombo.addItem(resultSet.getString("playlist_name"));
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    } finally {
	        try {
	            if (resultSet != null) {
	            	resultSet.close();
	            }
	            if (statement != null) {
	            	statement.close();
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	    }
	}

	static void refreshPlaylistTable() {
	    PreparedStatement statement = null;
	    ResultSet resultSet = null;
	    
	    try {
	        PlaylistPanel.tableModel.setRowCount(0);
	        String currentChoice = PlaylistPanel.getCurrentPlaylistChoice();
	        
	        if (currentChoice != null && !currentChoice.isEmpty()) {
	            String getInfoInPlaylist = 
	            		"select ar.artist_name as \"Автор\", " +
	            		"sg.song_title as \"Име\", " + 
	            		"sg.song_genre as \"Жанр\", " +
	            		"sg.song_release_year as \"Издадена през\" " +
	            		"from artists ar " +
	            		"join songs sg on ar.artist_id = sg.artist_id " +
	            		"join playlist_songs ps on ps.song_id = sg.song_id " +
	            		"join playlist pl on pl.playlist_id = ps.playlist_id " +
	            		"where pl.playlist_name = ? " +
	            		"order by ps.position asc";
	            
	            statement = connection.prepareStatement(getInfoInPlaylist);
	            statement.setString(1, currentChoice);
	            resultSet = statement.executeQuery();

	            while (resultSet.next()) {
	                String artist = resultSet.getString("Автор");
	                String songTitle = resultSet.getString("Име");
	                String songGenre = resultSet.getString("Жанр");
	                int year = resultSet.getInt("Издадена през");
	                
	                PlaylistPanel.tableModel.addRow(new Object[] { 
	                    artist,
	                    songTitle,
	                    songGenre,
	                    year
	                });
	            }
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    } finally {
	        try {
	            if (resultSet != null) {
	            	resultSet.close();
	            }
	            if (statement != null) {
	            	statement.close();
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	    }
	}

	static void addPlaylist(String name) {
		PreparedStatement statement = null;
	    
	    try {
	    	statement = connection.prepareStatement("insert into playlist(playlist_name) values(?)");
	    	statement.setString(1, name);
	        
	        if (statement.executeUpdate() > 0) {
	            refreshPlaylistCombo();
	            PlaylistPanel.playlistsCombo.setSelectedItem(name);
	            refreshPlaylistTable();
	        }
	        
	    } catch (SQLException e) {
	        e.printStackTrace();
	    } finally {
	        try {
	            if (statement != null) {
	            	statement.close();
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	    }
	}

	static void removePlaylist(String name) {
	    PreparedStatement statement = null;
	    
	    try {
	    	statement = connection.prepareStatement("delete from playlist where playlist_name = ?");
	    	statement.setString(1, name);
	    	
	        if (statement.executeUpdate() > 0) {
	            refreshPlaylistCombo();
	            refreshPlaylistTable();
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    } finally {
	        try {
	            if (statement != null)  {
	            	statement.close();
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	    }
	}
	
	static void refreshAddTable() {
		PreparedStatement statement = null;
	    ResultSet resultSet = null;
	    
	    try {
	    	AddPanel.songPlaylistCombo.removeAllItems();
	    	
			statement = connection.prepareStatement("select playlist_name from playlist order by playlist_name asc");
			resultSet = statement.executeQuery();

			while (resultSet.next()) {
				AddPanel.songPlaylistCombo.addItem(resultSet.getString("playlist_name"));
			}
			
			AddPanel.tableModel.setRowCount(0);
			String getInfo =
					"select pl.playlist_name \"Плейлист\", ps.position \"Позиция\", sg.song_title \"Песен\" from " +
					"playlist as pl join playlist_songs as ps " +
					"on pl.playlist_id = ps.playlist_id " +
					"left join songs as sg " +
					"on sg.song_id = ps.song_id " +
					"order by pl.playlist_name asc;";
			
			statement = connection.prepareStatement(getInfo);
		    resultSet = statement.executeQuery();
		    
		    while (resultSet.next()) {
		    	String playlist = resultSet.getString("Плейлист");
		    	int position = resultSet.getInt("Позиция");
		    	String songTitle = resultSet.getString("Песен");
		    	
		    	AddPanel.tableModel.addRow(new Object[] {
		    			position,
		    			playlist,
		    			songTitle
		    	});
		    }
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
	        try {
	            if (resultSet != null) {
	            	resultSet.close();
	            }
	            if (statement != null) {
	            	statement.close();
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
		}
	}
	
	static void addRecords(String artistName, String songTitle, int songReleaseYear, String songGenre, String playlistName) {
		PreparedStatement statement = null;
		
		try {
			connection.setAutoCommit(false);

			// За авторите на песните: потърси дали има такъв автор, ако не създай го, вземи
			// неговото ID
			int artistId = getArtistId(artistName);
			// Отново същата процедура за песните
			int songId = getSongId(songTitle, songReleaseYear, songGenre, artistId);
			// Взема id-то на плейлиста който сме избрали, ако той съществува
			int playlistId = getPlaylistId(playlistName);

			if (playlistId != -1) {
				statement = connection.prepareStatement(
				"insert into playlist_songs(playlist_id, song_id, position) " +
				"values(?, ?, (select coalesce(max(position), 0) + 1 from playlist_songs where playlist_id = ?))");

				statement.setInt(1, playlistId);
				statement.setInt(2, songId);
				statement.setInt(3, playlistId);
				statement.execute();
			}

			connection.commit();
		} catch (SQLException e) {
			try {
				connection.rollback();
			} catch (SQLException ex) {
				ex.printStackTrace();
			}
			e.printStackTrace();
		} finally {
			try {
				if (statement != null)  {
					statement.close();
				}
				
				connection.setAutoCommit(true);
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	
	private static int getArtistId(String artistName) throws SQLException {
		int artistId = -1;
		PreparedStatement statement = null;
	    ResultSet resultSet = null;

	    try {
	    	statement = connection.prepareStatement("select artist_id from artists where artist_name = ?");
			statement.setString(1, artistName);
			resultSet = statement.executeQuery();

			if (resultSet.next()) {
				artistId = resultSet.getInt("artist_id");

				return artistId;
			}

			statement = connection.prepareStatement("insert into artists(artist_name) values(?)",
					Statement.RETURN_GENERATED_KEYS);
			statement.setString(1, artistName);
			statement.execute();

			try (ResultSet resulted = statement.getGeneratedKeys()) {
				if (resulted.next()) {
					artistId = resulted.getInt(1);
				}
			}
	    } catch (SQLException e) {
			e.printStackTrace();
		} finally {
	        try {
	            if (resultSet != null) {
	            	resultSet.close();
	            }
	            if (statement != null) {
	            	statement.close();
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	    }
		
		return artistId;
	}

	private static int getSongId(String songTitle, int songReleaseYear, String songGenre, int artistId) throws SQLException {
		int songId = -1;
		PreparedStatement statement = null;
	    ResultSet resultSet = null;

	    try {
	    	statement = connection.prepareStatement("select song_id from songs where song_title = ?");
			statement.setString(1, songTitle);
			resultSet = statement.executeQuery();

			if (resultSet.next()) {
				songId = resultSet.getInt("song_id");

				return songId;
			}

			statement = connection.prepareStatement(
					"insert into songs(song_title, song_release_year, song_genre, artist_id)" + 
					" VALUES(?, ?, ?, ?)",
					Statement.RETURN_GENERATED_KEYS);

			statement.setString(1, songTitle);
			statement.setInt(2, songReleaseYear);
			statement.setString(3, songGenre);
			statement.setInt(4, artistId);
			statement.execute();

			try (ResultSet resulted = statement.getGeneratedKeys()) {
				if (resulted.next()) {
					songId = resulted.getInt(1);
				}
			}
	    } catch (SQLException e) {
			e.printStackTrace();
		} finally {
	        try {
	            if (resultSet != null) {
	            	resultSet.close();
	            }
	            if (statement != null) {
	            	statement.close();
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	    }
	    
		return songId;
	}

	private static int getPlaylistId(String playlistName) throws SQLException {
		int playlistId = -1;
		PreparedStatement statement = null;
	    ResultSet resultSet = null;

	    try {
	    	statement = connection.prepareStatement("select playlist_id from playlist where playlist_name = ?");
			statement.setString(1, playlistName);
			resultSet = statement.executeQuery();

			if (resultSet.next()) {
				playlistId = resultSet.getInt("playlist_id");
			}
	    } catch (SQLException e) {
			e.printStackTrace();
		} finally {
	        try {
	            if (resultSet != null) {
	            	resultSet.close();
	            }
	            if (statement != null) {
	            	statement.close();
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	    }
		
		return playlistId;
	}

	static void removeArtist(String artistName) {
		PreparedStatement statement = null;
		
		try {
			statement = connection.prepareStatement("delete from artists where artist_name = ?");
			statement.setString(1, artistName);
			
			if (statement.executeUpdate() > 0) {
				refreshEditArtistsTable();
			}
		} catch (SQLException e) {
		    e.printStackTrace();
		} finally {
			try {
				if (statement != null) {
					statement.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	
	static void updateArtist(String artistName, String newName) {
		PreparedStatement statement = null;
		ResultSet resultSet = null;
		 
		try {
			int artistId = -1;
			
			statement = connection.prepareStatement("select artist_id from artists where artist_name = ?");
			statement.setString(1, artistName);
			resultSet = statement.executeQuery();

			if (resultSet.next()) {
				artistId = resultSet.getInt("artist_id");
			}
			
			resultSet.close();
			statement.close();
			
			if (artistId != -1) {
				statement = connection.prepareStatement("update artists set artist_name = ? where artist_id = ?");
				statement.setString(1, newName);
				statement.setInt(2, artistId);
				
				if (statement.executeUpdate() > 0) {
					refreshEditArtistsTable();
				}
			}
		} catch (SQLException e) {
		    e.printStackTrace();
		} finally {
			try {
				if (resultSet != null) {
	            	resultSet.close();
	            }
				if (statement != null) {
					statement.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	
	static void removeSong(String songName) {
		PreparedStatement statement = null;
		
		try {
			statement = connection.prepareStatement("delete from songs where song_title = ?");
			statement.setString(1, songName);
			
			if (statement.executeUpdate() > 0) {
				refreshEditSongsTable();
			}
		} catch (SQLException e) {
		    e.printStackTrace();
		} finally {
			try {
				if (statement != null) {
					statement.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	
	static void updateSong(String songName, String newTitle, String newGenre, int newReleaseDate) {
		PreparedStatement statement = null;
		ResultSet resultSet = null;
		
		try {
			int songId = -1;
			
			statement = connection.prepareStatement("select song_id from songs where song_title = ?");
			statement.setString(1, songName);
			resultSet = statement.executeQuery();

			if (resultSet.next()) {
				songId = resultSet.getInt("song_id");
			}
			
			resultSet.close();
			statement.close();
			
			if (songId != -1) {
				statement = connection.prepareStatement(
									"update songs set song_title = ?, song_genre = ?, song_release_year = ? " +
									"where song_id = ?");
				
				statement.setString(1, newTitle);
				statement.setString(2, newGenre);
				statement.setInt(3, newReleaseDate);
				statement.setInt(4, songId);
				
				if (statement.executeUpdate() > 0) {
					refreshEditSongsTable();
				}
			}
		
		} catch (SQLException e) {
		    e.printStackTrace();
		} finally {
			try {
				if (resultSet != null) {
	            	resultSet.close();
	            }
				if (statement != null) {
					statement.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	
	static void refreshEditArtistsTable() {
		PreparedStatement statement = null;
	    ResultSet resultSet = null;
	    
	    try {
			EditPanel.artistTableModel.setRowCount(0);
			String getInfo = "select artist_name \"Име на артист\" " + 
							 "from artists " +
							 "order by artist_name asc";
			
			statement = connection.prepareStatement(getInfo);
		    resultSet = statement.executeQuery();
		    
		    while (resultSet.next()) {
		    		String artist = resultSet.getString("Име на артист");
		    		EditPanel.artistTableModel.addRow(new Object[] { artist });
		    }
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
	        try {
	            if (resultSet != null) {
	            	resultSet.close();
	            }
	            if (statement != null) {
	            	statement.close();
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
		}
	}

	static void refreshEditSongsTable() {
		PreparedStatement statement = null;
	    ResultSet resultSet = null;
	    
	    try {
			EditPanel.songTableModel.setRowCount(0);
			String getInfo = "select song_title \"Песен\", song_release_year \"Година\", song_genre \"Жанр\" " + 
							 "from songs " +
							 "order by song_title asc;";
			
			statement = connection.prepareStatement(getInfo);
		    resultSet = statement.executeQuery();
		    
		    while (resultSet.next()) {
		    		String song = resultSet.getString("Песен");
		    		String songGenre = resultSet.getString("Жанр");
		    		int songDate = resultSet.getInt("Година");
		    		EditPanel.songTableModel.addRow(new Object[] { song, songGenre, songDate});
		    }
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
	        try {
	            if (resultSet != null) {
	            	resultSet.close();
	            }
	            if (statement != null) {
	            	statement.close();
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
		}
	}
	
	static void refreshSearchTable() {
		PreparedStatement statement = null;
	    ResultSet resultSet = null;
	    
	    try {
	    	SearchPanel.tableModel.setRowCount(0);
			String getInfo = 
					"select ar.artist_name \"Автор\", sg.song_title \"Песен\", sg.song_genre \"Жанр\", pl.playlist_name \"Плейлист\", sg.song_release_year \"Издадена\" " +
					"from artists ar join songs sg " +
					"on ar.artist_id = sg.artist_id " +
					"join playlist_songs ps " +
					"on sg.song_id = ps.song_id " +
					"join playlist pl " +
					"on ps.playlist_id = pl.playlist_id " +
					"order by sg.song_title asc;";
			
			statement = connection.prepareStatement(getInfo);
		    resultSet = statement.executeQuery();
		    
		    while (resultSet.next()) {
		    		String artist = resultSet.getString("Автор");
		    		String song = resultSet.getString("Песен");
		    		String genre = resultSet.getString("Жанр");
		    		String playlist = resultSet.getString("Плейлист");
		    		int year = resultSet.getInt("Издадена");
		    		
		    		SearchPanel.tableModel.addRow(new Object[] { artist, song, genre, playlist, year });
		    }
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
	        try {
	            if (resultSet != null) {
	            	resultSet.close();
	            }
	            if (statement != null) {
	            	statement.close();
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
		}
	}
	
	static void searchSong(String searchName, int searchYear, boolean isNameGood, boolean isYearGood) {
		PreparedStatement statement = null;
	    ResultSet resultSet = null;
	    
	    try {
	    	SearchPanel.tableModel.setRowCount(0);
	    	
	    	String searchLine = "";
	    	
	    	if (isNameGood && isYearGood) {
	    		searchLine = "where lower(sg.song_title) like lower(?) and sg.song_release_year >= ? ";
	    	} else if (isNameGood) {
	    		searchLine = "where lower(sg.song_title) like lower(?) ";
	    	} else if (isYearGood) {
	    		searchLine = "where sg.song_release_year >= ? ";
	    	}
	    	
			String getInfo = 
					"select ar.artist_name \"Автор\", sg.song_title \"Песен\", sg.song_genre \"Жанр\", pl.playlist_name \"Плейлист\", sg.song_release_year \"Издадена\" " +
					"from artists ar join songs sg " +
					"on ar.artist_id = sg.artist_id " +
					"join playlist_songs ps " +
					"on sg.song_id = ps.song_id " +
					"join playlist pl " +
					"on ps.playlist_id = pl.playlist_id " +
					searchLine +
					"order by sg.song_title asc;";
			
			statement = connection.prepareStatement(getInfo);
		    
			if (isNameGood && isYearGood) {
				statement.setString(1, searchName + "%");
				statement.setInt(2, searchYear);
	    	} else if (isNameGood) {
	    		statement.setString(1, searchName + "%");
	    	} else if (isYearGood) {
	    		statement.setInt(1, searchYear);
	    	}
			
			resultSet = statement.executeQuery();
			
		    while (resultSet.next()) {
		    		String artist = resultSet.getString("Автор");
		    		String song = resultSet.getString("Песен");
		    		String genre = resultSet.getString("Жанр");
		    		String playlist = resultSet.getString("Плейлист");
		    		int year = resultSet.getInt("Издадена");
		    		
		    		SearchPanel.tableModel.addRow(new Object[] { artist, song, genre, playlist, year });
		    }
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
	        try {
	            if (resultSet != null) {
	            	resultSet.close();
	            }
	            if (statement != null) {
	            	statement.close();
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
		}
	}
}