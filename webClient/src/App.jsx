import React, { useState, useEffect } from 'react';
import LoginScreen from './components/LoginScreen';
import DashboardScreen from './components/DashboardScreen';
import ExecutionScreen from './components/ExecutionScreen';
import "./App.css";

function App() {
  const [currentScreen, setCurrentScreen] = useState('login');
  const [currentUser, setCurrentUser] = useState(null);
  const [selectedProgram, setSelectedProgram] = useState(null);

  // Check for saved user on mount
  useEffect(() => {
    const savedUser = localStorage.getItem('currentUser');
    if (savedUser) {
      setCurrentUser(savedUser);
      setCurrentScreen('dashboard');
    }
  }, []);

  const handleLoginSuccess = (username) => {
    console.log('Login successful:', username);
    setCurrentUser(username);
    setCurrentScreen('dashboard');
  };

  const handleLogout = () => {
    console.log('Logging out');
    localStorage.removeItem('currentUser');
    setCurrentUser(null);
    setCurrentScreen('login');
    setSelectedProgram(null);
  };

  const handleSelectProgram = (program) => {
    console.log('Selected program:', program);
    setSelectedProgram(program);
    setCurrentScreen('execution');
  };

  const handleBackToDashboard = () => {
    console.log('Going back to dashboard');
    setSelectedProgram(null);
    setCurrentScreen('dashboard');
  };

  return (
      <div className="app">
        {currentScreen === 'login' && (
            <LoginScreen onLoginSuccess={handleLoginSuccess} />
        )}

        {currentScreen === 'dashboard' && currentUser && (
            <DashboardScreen
                username={currentUser}
                onLogout={handleLogout}
                onSelectProgram={handleSelectProgram}
            />
        )}

        {currentScreen === 'execution' && currentUser && selectedProgram && (
            <ExecutionScreen
                username={currentUser}
                program={selectedProgram}
                onBack={handleBackToDashboard}
            />
        )}
      </div>
  );
}

export default App;