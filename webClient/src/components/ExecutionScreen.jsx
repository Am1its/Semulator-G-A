import React, { useState } from 'react';
import axios from 'axios';
import API from '../api-config';
import './ExecutionScreen.css';

function ExecutionScreen({ username, program, onBack }) {
  const [architecture, setArchitecture] = useState(1);
  const [inputs, setInputs] = useState({});
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');

  const handleExecute = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    setResult(null);

    try {
      const response = await axios.post(API.EXECUTE, {
        username,
        programName: program.name,
        architecture: parseInt(architecture),
        inputs: Object.values(inputs).map(v => parseInt(v) || 0)
      });

      if (response.data.success) {
        setResult(response.data);
      } else {
        setError(response.data.message || 'Execution failed');
      }
    } catch (err) {
      setError('Execution error. Check server connection.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="execution-container">
      <button onClick={onBack} className="back-btn">← Back to Dashboard</button>

      <div className="execution-content">
        <div className="program-info-box">
          <h2>Program: {program.name}</h2>
          <p>Instructions: {program.instructions?.length || 0}</p>
        </div>

        <form onSubmit={handleExecute} className="execution-form">
          <section className="form-section">
            <h3>Architecture</h3>
            <div className="architecture-options">
              {[1, 2, 3, 4].map((arch) => (
                <label key={arch} className="radio-label">
                  <input
                    type="radio"
                    value={arch}
                    checked={architecture === arch.toString()}
                    onChange={(e) => setArchitecture(e.target.value)}
                  />
                  Architecture {arch}
                </label>
              ))}
            </div>
          </section>

          <section className="form-section">
            <h3>Inputs</h3>
            <div className="inputs-grid">
              {/* Dynamic input fields based on program */}
              <div className="input-group">
                <label>x (Input)</label>
                <input
                  type="number"
                  value={inputs.x || ''}
                  onChange={(e) => setInputs({...inputs, x: e.target.value})}
                  placeholder="Enter value"
                />
              </div>
            </div>
          </section>

          {error && <div className="error-message">{error}</div>}

          <button 
            type="submit"
            disabled={loading}
            className="execute-submit-btn"
          >
            {loading ? 'Executing...' : 'Execute Program'}
          </button>
        </form>

        {result && (
          <div className="result-box">
            <h3>Execution Result</h3>
            <div className="result-details">
              <div className="result-item">
                <span className="label">Status:</span>
                <span className="value success">Success</span>
              </div>
              <div className="result-item">
                <span className="label">Result (y):</span>
                <span className="value">{result.result}</span>
              </div>
              <div className="result-item">
                <span className="label">Cycles Used:</span>
                <span className="value">{result.cycleCount}</span>
              </div>
              <div className="result-item">
                <span className="label">Credits Spent:</span>
                <span className="value">{result.creditsSpent}</span>
              </div>
              <div className="result-item">
                <span className="label">Credits Remaining:</span>
                <span className="value">{result.creditsRemaining}</span>
              </div>
            </div>

            {result.variableStates && (
              <div className="variables-box">
                <h4>Final Variable States</h4>
                <table>
                  <tbody>
                    {Object.entries(result.variableStates).map(([name, value]) => (
                      <tr key={name}>
                        <td className="var-name">{name}</td>
                        <td className="var-value">{value}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}

export default ExecutionScreen;
