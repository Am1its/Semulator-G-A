// API Configuration
const API_BASE_URL = 'http://localhost:8080';

const API = {
  LOGIN: `${API_BASE_URL}/api/login`,
  PROGRAMS: `${API_BASE_URL}/api/programs`,
  USERS: `${API_BASE_URL}/api/users`,
  STATISTICS: `${API_BASE_URL}/api/statistics`,
  EXECUTE: `${API_BASE_URL}/api/execute`,
  ADD_CREDITS: `${API_BASE_URL}/api/addCredits`,
  FUNCTIONS: `${API_BASE_URL}/api/functions`,
  INSTRUCTIONS: `${API_BASE_URL}/api/instructions`,
  DEBUG: `${API_BASE_URL}/api/debug`
};

export default API;
