import React, { useState, useEffect } from 'react';
import axios from 'axios';
import API from '../api-config';
import './LoginScreen.css';

function LoginScreen({ onLoginSuccess }) {
  const [username, setUsername] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleLogin = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      const response = await axios.post(API.LOGIN, { username }, {
        headers: { 'Content-Type': 'application/json' }
      });

      if (response.data.success) {
        // Store username in localStorage
        localStorage.setItem('currentUser', response.data.username);
        onLoginSuccess(response.data.username);
      } else {
        setError(response.data.message || 'Login failed');
      }
    } catch (err) {
      setError('Connection error. Make sure server is running on http://localhost:8080');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-container">
      <div className="login-box">
        <h1>S-Emulator</h1>
        <h2>Web Client</h2>
        
        <form onSubmit={handleLogin}>
          <div className="form-group">
            <label htmlFor="username">Username</label>
            <input
              id="username"
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="Enter your username"
              disabled={loading}
            />
          </div>

          {error && <div className="error-message">{error}</div>}

          <button 
            type="submit" 
            disabled={loading || !username}
            className="login-btn"
          >
            {loading ? 'Logging in...' : 'Login'}
          </button>
        </form>
      </div>
    </div>
  );
}

export default LoginScreen;
