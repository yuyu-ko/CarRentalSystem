import React, { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import './Login.css';

function Login() {
  const [isRegister, setIsRegister] = useState(false);
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login, register } = useAuth();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    if (isRegister) {
      if (password !== confirmPassword) {
        setError('Passwords do not match');
        return;
      }
      if (password.length < 3) {
        setError('Password must be at least 3 characters');
        return;
      }
    }

    setLoading(true);

    const result = isRegister 
      ? await register(username, password)
      : await login(username, password);
    
    if (!result.success) {
      setError(result.message);
      setLoading(false);
    }
  };

  const switchMode = () => {
    setIsRegister(!isRegister);
    setError('');
    setPassword('');
    setConfirmPassword('');
  };

  return (
    <div className="login-container">
      <div className="login-box">
        <h2>🚗 Car Rental System</h2>
        <h3>{isRegister ? 'Register' : 'Login'}</h3>
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="username">Username</label>
            <input
              type="text"
              id="username"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="Enter username"
              required
              autoFocus
            />
          </div>
          
          <div className="form-group">
            <label htmlFor="password">Password</label>
            <input
              type="password"
              id="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Enter password"
              required
            />
          </div>

          {isRegister && (
            <div className="form-group">
              <label htmlFor="confirmPassword">Confirm Password</label>
              <input
                type="password"
                id="confirmPassword"
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                placeholder="Confirm password"
                required
              />
            </div>
          )}

          {error && <div className="error-message">{error}</div>}

          <button type="submit" className="login-button" disabled={loading}>
            {loading 
              ? (isRegister ? 'Registering...' : 'Logging in...') 
              : (isRegister ? 'Register' : 'Login')
            }
          </button>
        </form>
        
        <div className="login-switch">
          <button type="button" onClick={switchMode} className="switch-button">
            {isRegister 
              ? 'Already have an account? Login' 
              : "Don't have an account? Register"
            }
          </button>
        </div>
        
        <div className="login-hint">
          <p>Admin account: admin / admin</p>
        </div>
      </div>
    </div>
  );
}

export default Login;
