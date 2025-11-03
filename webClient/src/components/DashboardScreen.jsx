import React, { useState, useEffect } from 'react';
import axios from 'axios';
import API from '../api-config';
import './DashboardScreen.css';

function DashboardScreen({ username, onLogout, onSelectProgram }) {
  const [programs, setPrograms] = useState([]);
  const [statistics, setStatistics] = useState([]);
  const [userCredits, setUserCredits] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true);
        setError('');

        // Fetch programs
        const programsRes = await axios.get(API.PROGRAMS);
        setPrograms(programsRes.data || []);

        // Fetch statistics
        const statsRes = await axios.get(API.STATISTICS);
        setStatistics(statsRes.data || []);

        // Fetch user data
        const userRes = await axios.get(`${API.USERS}/${username}`);
        setUserCredits(userRes.data.credits || 0);
      } catch (err) {
        setError('Failed to load data. Make sure server is running.');
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, [username]);

  if (loading) {
    return <div className="dashboard-container"><div className="loading">Loading...</div></div>;
  }

  return (
    <div className="dashboard-container">
      <div className="dashboard-header">
        <div>
          <h1>Dashboard</h1>
          <p>Welcome, <strong>{username}</strong></p>
        </div>
        <div className="header-actions">
          <div className="credits-badge">
            Credits: <strong>{userCredits}</strong>
          </div>
          <button onClick={onLogout} className="logout-btn">Logout</button>
        </div>
      </div>

      {error && <div className="error-box">{error}</div>}

      <div className="dashboard-content">
        <section className="programs-section">
          <h2>Available Programs</h2>
          <div className="programs-grid">
            {programs.length === 0 ? (
              <p className="no-data">No programs available</p>
            ) : (
              programs.map((program) => (
                <div key={program.name} className="program-card">
                  <div className="program-info">
                    <h3>{program.name}</h3>
                    <p>Lines: {program.instructions?.length || 0}</p>
                  </div>
                  <button 
                    onClick={() => onSelectProgram(program)}
                    className="execute-btn"
                  >
                    Execute
                  </button>
                </div>
              ))
            )}
          </div>
        </section>

        <section className="statistics-section">
          <h2>Execution History</h2>
          <div className="statistics-table">
            {statistics.length === 0 ? (
              <p className="no-data">No execution history</p>
            ) : (
              <table>
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Type</th>
                    <th>Program</th>
                    <th>Architecture</th>
                    <th>Result</th>
                  </tr>
                </thead>
                <tbody>
                  {statistics.slice(-10).map((stat) => (
                    <tr key={stat.id}>
                      <td>{stat.id}</td>
                      <td>{stat.type}</td>
                      <td>{stat.program}</td>
                      <td>Arch {stat.architecture}</td>
                      <td>{stat.result}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        </section>
      </div>
    </div>
  );
}

export default DashboardScreen;
