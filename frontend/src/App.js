import React, { useState, useEffect, useCallback } from 'react';
import axios from 'axios';
import './App.css';

const API_BASE_URL = '/api';

function App() {
  const [songs, setSongs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [keyword, setKeyword] = useState('');
  const [sortBy, setSortBy] = useState('song');

  const fetchSongs = useCallback(async () => {
    try {
      setLoading(true);
      setError(null);
      
      const params = {
        sortBy: sortBy
      };
      
      if (keyword.trim()) {
        params.keyword = keyword.trim();
      }

      const response = await axios.get(`${API_BASE_URL}/songs`, { params });
      setSongs(response.data);
    } catch (err) {
      setError('Failed to fetch songs. Please try again later.');
    } finally {
      setLoading(false);
    }
  }, [keyword, sortBy]);

  useEffect(() => {
    fetchSongs();
  }, [fetchSongs]);

  const handleKeywordChange = (e) => {
    setKeyword(e.target.value);
  };

  const handleSortChange = (e) => {
    setSortBy(e.target.value);
  };

  return (
    <div className="App">
      <div className="container">
        <div className="controls">
          <div className="search-box">
            <input
              type="text"
              placeholder="Search by song name or album name..."
              value={keyword}
              onChange={handleKeywordChange}
              className="search-input"
            />
          </div>

          <div className="sort-options">
            <label className="sort-label">Sort by:</label>
            <div className="radio-group">
              <label className="radio-option">
                <input
                  type="radio"
                  value="song"
                  checked={sortBy === 'song'}
                  onChange={handleSortChange}
                />
                <span>Song Name</span>
              </label>
              <label className="radio-option">
                <input
                  type="radio"
                  value="album"
                  checked={sortBy === 'album'}
                  onChange={handleSortChange}
                />
                <span>Album Name</span>
              </label>
            </div>
          </div>
        </div>

        {loading && (
          <div className="loading">
            <div className="spinner"></div>
            <p>Loading songs...</p>
          </div>
        )}

        {error && (
          <div className="error">
            <p>{error}</p>
          </div>
        )}

        {!loading && !error && songs.length === 0 && (
          <div className="empty-state">
            <p>No songs found.</p>
          </div>
        )}

        {!loading && !error && songs.length > 0 && (
          <div className="results">
            <p className="results-count">{songs.length} song{songs.length !== 1 ? 's' : ''} found</p>
            <div className="songs-list">
              {songs.map((song, index) => (
                <div key={index} className="song-card">
                  <img
                    src={song.artworkUrl100}
                    alt={`${song.trackName} album art`}
                    className="album-art"
                  />
                  <div className="song-info">
                    <h3 className="song-name">{song.trackName}</h3>
                    <p className="album-name">{song.collectionName}</p>
                    <p className="artist-name">{song.artistName}</p>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}

export default App;
