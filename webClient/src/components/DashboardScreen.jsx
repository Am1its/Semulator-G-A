import React, { useState, useEffect } from 'react';
import axios from 'axios';
import API from '../api-config';
import './DashboardScreen.css';

function DashboardScreen({ username, onLogout, onSelectProgram }) {
  const [programs, setPrograms] = useState([]);
  const [history, setHistory] = useState([]);
  const [userCredits, setUserCredits] = useState(0);
  const [totalUsers, setTotalUsers] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true);
        setError('');

        // Fetch programs list
        const programsRes = await axios.get(API.PROGRAMS);
        console.log('Programs from server:', programsRes.data);

        let programsData = [];
        if (Array.isArray(programsRes.data)) {
          programsData = programsRes.data;
        } else if (programsRes.data && Array.isArray(programsRes.data.programs)) {
          programsData = programsRes.data.programs;
        }

        setPrograms(programsData);

        // Fetch user data
        const userRes = await axios.get(`${API.USERS}/${username}`);
        console.log('User data:', userRes.data);
        setUserCredits(userRes.data.credits || 0);

        // Fetch execution history
        const historyRes = await axios.get(API.STATISTICS);
        console.log('Statistics:', historyRes.data);

        let historyData = [];
        if (Array.isArray(historyRes.data)) {
          historyData = historyRes.data;
        } else if (historyRes.data && Array.isArray(historyRes.data.data)) {
          historyData = historyRes.data.data;
        }

        setHistory(historyData);
        setTotalUsers(historyData.length || 0);

      } catch (err) {
        console.error('Error fetching data:', err);
        setError(`Failed to load data: ${err.message}`);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
    const interval = setInterval(fetchData, 5000);
    return () => clearInterval(interval);
  }, [username]);

  const handleSelectProgram = (program) => {
    console.log('Selected program:', program);

    // Extract instruction data - handle different field names
    const instructions = program.instructionsDTO ||
        program.basicInstructions ||
        program.instructions || [];

    // Extract functions count
    const functionsCount = program.functions?.length || 0;

    const programData = {
      name: program.programName,
      programName: program.programName,
      userName: program.userName,
      instructions: instructions,
      instructionsDTO: instructions,
      functions: program.functions || [],
      basicInstructions: program.basicInstructions,
      maxDegree: program.maxDegree,
      inputVariables: program.inputVariables,
      functionsCount: functionsCount,
      ...program
    };

    console.log('Passing to ExecutionScreen:', programData);
    onSelectProgram(programData);
  };

  if (loading) {
    return (
        <div className="dashboard-container">
          <div className="loading">Loading...</div>
        </div>
    );
  }

  return (
      <div className="dashboard-container">
        {/* Header */}
        <div className="dashboard-header">
          <div className="header-left">
            <h1>S-Emulator Dashboard</h1>
            <p className="welcome-text">Welcome, <strong>{username}</strong></p>
          </div>
          <div className="header-right">
            <div className="header-stats">
              <div className="stat-item">
                <span className="stat-label">Credits:</span>
                <span className="stat-value">{userCredits}</span>
              </div>
              <div className="stat-item">
                <span className="stat-label">Total Users:</span>
                <span className="stat-value">{totalUsers}</span>
              </div>
            </div>
            <button onClick={onLogout} className="logout-btn">Logout</button>
          </div>
        </div>

        {error && <div className="error-box">{error}</div>}

        <div className="dashboard-content">
          {/* Programs Section */}
          <section className="programs-section">
            <h2>Available Programs ({programs.length})</h2>
            <div className="programs-grid">
              {programs.length === 0 ? (
                  <p className="no-data">No programs uploaded yet</p>
              ) : (
                  programs.map((program, idx) => {
                    // Handle different instruction field names
                    const instrCount = program.instructionsDTO?.length ||
                        program.basicInstructions || 0;
                    const funcCount = program.functions?.length || 0;

                    return (
                        <div key={program.programName || idx} className="program-card">
                          <div className="program-card-content">
                            <h3 className="program-name">{program.programName}</h3>
                            <div className="program-details">
                              <div className="detail-row">
                                <span className="detail-label">Author:</span>
                                <span className="detail-value">{program.userName || 'Unknown'}</span>
                              </div>
                              <div className="detail-row">
                                <span className="detail-label">Instructions:</span>
                                <span className="detail-value">{instrCount}</span>
                              </div>
                              <div className="detail-row">
                                <span className="detail-label">Functions:</span>
                                <span className="detail-value">{funcCount}</span>
                              </div>
                            </div>
                          </div>
                          <button
                              onClick={() => handleSelectProgram(program)}
                              className="execute-btn"
                          >
                            Execute →
                          </button>
                        </div>
                    );
                  })
              )}
            </div>
          </section>

          {/* Execution History Section */}
          <section className="history-section">
            <h2>Execution History ({history.length})</h2>
            <div className="history-table-wrapper">
              {history.length === 0 ? (
                  <p className="no-data">No execution history</p>
              ) : (
                  <table className="history-table">
                    <thead>
                    <tr>
                      <th>Run #</th>
                      <th>Type</th>
                      <th>Program</th>
                      <th>Generation</th>
                      <th>Result</th>
                    </tr>
                    </thead>
                    <tbody>
                    {history.slice(-10).reverse().map((entry, idx) => (
                        <tr key={idx}>
                          <td>{entry.runNum || '-'}</td>
                          <td>{entry.type || '-'}</td>
                          <td>{entry.name || '-'}</td>
                          <td>{entry.generation || entry.runDegree || '-'}</td>
                          <td className="result-cell">{entry.yResult || '-'}</td>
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