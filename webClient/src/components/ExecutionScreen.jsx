import React, { useState, useEffect } from 'react';
import axios from 'axios';
import API from '../api-config';
import './ExecutionScreen.css';

function ExecutionScreen({ username, program, onBack }) {
  const [selectedArchitecture, setSelectedArchitecture] = useState('1');
  const [inputs, setInputs] = useState({});
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [instructions, setInstructions] = useState([]);

  useEffect(() => {
    if (program) {
      console.log('Program received in ExecutionScreen:', program);

      // Extract instructions - handle different field names from ProgramDTO
      let instrs = [];

      if (program.instructionsDTO && Array.isArray(program.instructionsDTO)) {
        instrs = program.instructionsDTO;
      } else if (program.instructions && Array.isArray(program.instructions)) {
        instrs = program.instructions;
      }

      console.log('Extracted instructions:', instrs);
      setInstructions(instrs);
    }
  }, [program]);

  const handleInputChange = (key, value) => {
    setInputs({
      ...inputs,
      [key]: value
    });
  };

  const handleExecute = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    setResult(null);

    try {
      // Convert inputs to array format - match ExecutionRequest.java structure
      const inputArray = Object.values(inputs).map(v => {
        const parsed = parseInt(v);
        return isNaN(parsed) ? 0 : parsed;
      });

      const payload = {
        username,
        programName: program.programName,
        type: 'PROGRAM',  // ExecutionRequest expects type field
        architecture: parseInt(selectedArchitecture),
        inputs: inputArray
      };

      console.log('Sending execution request:', payload);

      const response = await axios.post(API.EXECUTE, payload, {
        headers: { 'Content-Type': 'application/json' }
      });

      console.log('Execution response:', response.data);

      if (response.data) {
        // Response should be ExecutionResponse DTO
        setResult(response.data);
      } else {
        setError('No response from server');
      }

    } catch (err) {
      console.error('Execution error:', err);
      const errorMsg = err.response?.data?.message || err.message;
      setError(`Execution error: ${errorMsg}`);
    } finally {
      setLoading(false);
    }
  };

  return (
      <div className="execution-container">
        {/* Back Button */}
        <div className="execution-header">
          <button onClick={onBack} className="back-btn">← Back to Dashboard</button>
          <h1>Execute: {program?.programName || 'Program'}</h1>
        </div>

        <div className="execution-content">
          {/* Program Info Panel */}
          <div className="program-info-panel">
            <div className="info-item">
              <span className="label">Program Name:</span>
              <span className="value">{program?.programName}</span>
            </div>
            <div className="info-item">
              <span className="label">Author:</span>
              <span className="value">{program?.userName || 'Unknown'}</span>
            </div>
            <div className="info-item">
              <span className="label">Instructions:</span>
              <span className="value">{instructions.length}</span>
            </div>
            <div className="info-item">
              <span className="label">Functions:</span>
              <span className="value">{program?.functions?.length || 0}</span>
            </div>
            <div className="info-item">
              <span className="label">Max Degree:</span>
              <span className="value">{program?.maxDegree || 'N/A'}</span>
            </div>
          </div>

          {/* Instructions Display */}
          {instructions.length > 0 && (
              <div className="instructions-panel">
                <h3>Program Instructions ({instructions.length} total)</h3>
                <div className="instructions-list">
                  {instructions.map((inst, idx) => {
                    // Handle InstructionDTO format
                    const instStr = inst.toString ? inst.toString() : JSON.stringify(inst);
                    return (
                        <div key={idx} className="instruction-item">
                          <span className="inst-line">{idx}:</span>
                          <span className="inst-code">{instStr}</span>
                          {inst.cycles && <span className="inst-cycles">(cycles: {inst.cycles})</span>}
                        </div>
                    );
                  })}
                </div>
              </div>
          )}

          {/* Execution Form */}
          <form onSubmit={handleExecute} className="execution-form">
            <h2>Configure Execution</h2>

            {/* Architecture Selection */}
            <fieldset className="form-section">
              <legend>Select Architecture</legend>
              <div className="architecture-group">
                {[1, 2, 3, 4].map((arch) => (
                    <label key={arch} className="radio-option">
                      <input
                          type="radio"
                          name="architecture"
                          value={arch.toString()}
                          checked={selectedArchitecture === arch.toString()}
                          onChange={(e) => setSelectedArchitecture(e.target.value)}
                      />
                      <span>Architecture {arch}</span>
                    </label>
                ))}
              </div>
            </fieldset>

            {/* Input Variables */}
            <fieldset className="form-section">
              <legend>Input Variables</legend>
              <div className="inputs-form-group">
                {/* Display input variables from program if available */}
                {program?.inputVariables && program.inputVariables.length > 0 ? (
                    program.inputVariables.map((varName, idx) => (
                        <div key={idx} className="input-field">
                          <label htmlFor={`input-${varName}`}>{varName}:</label>
                          <input
                              id={`input-${varName}`}
                              type="number"
                              value={inputs[varName] || ''}
                              onChange={(e) => handleInputChange(varName, e.target.value)}
                              placeholder={`Enter ${varName}`}
                              disabled={loading}
                          />
                        </div>
                    ))
                ) : (
                    <div className="input-field">
                      <label htmlFor="input-x">Input (x):</label>
                      <input
                          id="input-x"
                          type="number"
                          value={inputs.x || ''}
                          onChange={(e) => handleInputChange('x', e.target.value)}
                          placeholder="Enter input value"
                          disabled={loading}
                      />
                    </div>
                )}
              </div>
            </fieldset>

            {error && <div className="error-message">{error}</div>}

            <button
                type="submit"
                disabled={loading}
                className="execute-submit-btn"
            >
              {loading ? 'Executing...' : 'Execute Program'}
            </button>
          </form>

          {/* Result Display */}
          {result && (
              <div className="result-section">
                <h2>Execution Results</h2>

                {/* Result Summary */}
                <div className="result-summary">
                  <div className="result-item">
                    <span className="label">Status:</span>
                    <span className={`value ${result.success ? 'success' : 'error'}`}>
                  {result.success ? '✓ Success' : '✗ Completed'}
                </span>
                  </div>

                  {result.result !== undefined && (
                      <div className="result-item">
                        <span className="label">Result (y):</span>
                        <span className="value result-value">{result.result}</span>
                      </div>
                  )}

                  {result.cycleCount !== undefined && (
                      <div className="result-item">
                        <span className="label">Cycles Used:</span>
                        <span className="value">{result.cycleCount}</span>
                      </div>
                  )}

                  {result.creditsSpent !== undefined && (
                      <div className="result-item">
                        <span className="label">Credits Spent:</span>
                        <span className="value">{result.creditsSpent}</span>
                      </div>
                  )}

                  {result.creditsRemaining !== undefined && (
                      <div className="result-item">
                        <span className="label">Credits Remaining:</span>
                        <span className="value">{result.creditsRemaining}</span>
                      </div>
                  )}

                  {result.message && (
                      <div className="result-item">
                        <span className="label">Message:</span>
                        <span className="value">{result.message}</span>
                      </div>
                  )}
                </div>

                {/* Variable States Table */}
                {result.variableStates && Object.keys(result.variableStates).length > 0 && (
                    <div className="variables-section">
                      <h3>Final Variable States</h3>
                      <table className="variables-table">
                        <thead>
                        <tr>
                          <th>Variable Name</th>
                          <th>Final Value</th>
                        </tr>
                        </thead>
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