import React, { useState, useEffect } from 'react';
import './App.css';
import { AuthProvider, useAuth } from './context/AuthContext';
import Login from './components/Login';
import CarList from './components/CarList';
import ReservationForm from './components/ReservationForm';
import ReservationList from './components/ReservationList';
import AdminPanel from './components/AdminPanel';
import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

function AppContent() {
  const { user, logout, isAdmin } = useAuth();
  const [cars, setCars] = useState([]);
  const [reservations, setReservations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    if (user) {
      fetchCars();
      fetchReservations();
    }
  }, [user]);

  const fetchCars = async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/cars`);
      setCars(response.data);
      setLoading(false);
    } catch (err) {
      setError('Failed to fetch cars');
      setLoading(false);
      console.error(err);
    }
  };

  const fetchReservations = async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/reservations`);
      setReservations(response.data);
    } catch (err) {
      console.error('Failed to fetch reservations:', err);
    }
  };

  const handleReservationCreated = () => {
    fetchCars();
    fetchReservations();
  };

  const handleReservationDeleted = () => {
    fetchCars();
    fetchReservations();
  };

  const handleCarsUpdated = () => {
    fetchCars();
  };

  if (loading) {
    return <div className="loading">Loading...</div>;
  }

  if (error) {
    return <div className="error">{error}</div>;
  }

  return (
    <div className="app">
      <header className="app-header">
        <div className="header-content">
          <div>
            <h1>🚗 Car Rental System</h1>
            <p>Reserve your car today!</p>
          </div>
          <div className="user-info">
            <span className="username">Welcome, {user?.username}</span>
            {isAdmin() && <span className="admin-badge">Admin</span>}
            <button onClick={logout} className="logout-btn">Logout</button>
          </div>
        </div>
      </header>
      
      <div className="app-content">
        <div className="main-section">
          {isAdmin() && (
            <AdminPanel cars={cars} onCarsUpdated={handleCarsUpdated} />
          )}
          <CarList cars={cars} isAdmin={isAdmin()} />
          <ReservationForm 
            cars={cars} 
            onReservationCreated={handleReservationCreated}
          />
        </div>
        
        <div className="sidebar">
          <ReservationList 
            reservations={reservations}
            onReservationDeleted={handleReservationDeleted}
            isAdmin={isAdmin()}
            currentUser={user}
          />
        </div>
      </div>
    </div>
  );
}

function App() {
  return (
    <AuthProvider>
      <AppRouter />
    </AuthProvider>
  );
}

function AppRouter() {
  const { isAuthenticated } = useAuth();

  if (!isAuthenticated) {
    return <Login />;
  }

  return <AppContent />;
}

export default App;
