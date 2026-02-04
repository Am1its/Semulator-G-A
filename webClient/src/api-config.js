const API_BASE_URL = 'http://localhost:8080/s_emulator_server_war_exploded/api';

const API = {
  // Authentication
  LOGIN: `${API_BASE_URL}/login`,

  // Programs
  PROGRAMS: `${API_BASE_URL}/programs`,

  // Users
  USERS: `${API_BASE_URL}/users`,

  // Statistics & History
  STATISTICS: `${API_BASE_URL}/statistics`,

  // Execution
  EXECUTE: `${API_BASE_URL}/execute`,

  // Functions
  FUNCTIONS: `${API_BASE_URL}/functions`,

  // Instructions
  INSTRUCTIONS: `${API_BASE_URL}/instructions`,
};

export default API;