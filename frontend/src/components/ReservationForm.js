import React, { useState } from 'react';
import axios from 'axios';
import './ReservationForm.css';

const API_BASE_URL = 'http://localhost:8080/api';

function ReservationForm({ cars, onReservationCreated }) {
  const [formData, setFormData] = useState({
    carType: '',
    startDateTime: '',
    numberOfDays: 1
  });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: name === 'numberOfDays' ? parseInt(value) || 1 : value
    }));
    setError('');
    setSuccess('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);

    // Validation
    if (!formData.carType || !formData.startDateTime) {
      setError('Please fill in all fields');
      setLoading(false);
      return;
    }

    if (formData.numberOfDays < 1) {
      setError('Number of days must be at least 1');
      setLoading(false);
      return;
    }

    try {
      // Format datetime for API (ISO 8601 format)
      const dateTime = new Date(formData.startDateTime);
      const isoDateTime = dateTime.toISOString();

      const response = await axios.post(`${API_BASE_URL}/reservations`, {
        carType: formData.carType,
        startDateTime: isoDateTime,
        numberOfDays: formData.numberOfDays
      });

      setSuccess('Reservation created successfully!');
      setFormData({
        carType: '',
        startDateTime: '',
        numberOfDays: 1
      });
      
      setTimeout(() => {
        onReservationCreated();
        setSuccess('');
      }, 2000);
    } catch (err) {
      if (err.response && err.response.data && err.response.data.message) {
        setError(err.response.data.message);
      } else {
        setError('Failed to create reservation. Please try again.');
      }
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const getCarTypeLabel = (type) => {
    switch (type) {
      case 'SEDAN':
        return 'Sedan';
      case 'SUV':
        return 'SUV';
      case 'VAN':
        return 'Van';
      default:
        return type;
    }
  };

  // Get minimum datetime (current time)
  const getMinDateTime = () => {
    const now = new Date();
    now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
    return now.toISOString().slice(0, 16);
  };

  return (
    <div className="reservation-form">
      <h2>Create Reservation</h2>
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label htmlFor="carType">Car Type *</label>
          <select
            id="carType"
            name="carType"
            value={formData.carType}
            onChange={handleChange}
            required
          >
            <option value="">Select a car type</option>
            {cars.map((car) => (
              <option 
                key={car.id} 
                value={car.type}
              >
                {getCarTypeLabel(car.type)}
              </option>
            ))}
          </select>
        </div>

        <div className="form-group">
          <label htmlFor="startDateTime">Start Date & Time *</label>
          <input
            type="datetime-local"
            id="startDateTime"
            name="startDateTime"
            value={formData.startDateTime}
            onChange={handleChange}
            min={getMinDateTime()}
            required
          />
        </div>

        <div className="form-group">
          <label htmlFor="numberOfDays">Number of Days *</label>
          <input
            type="number"
            id="numberOfDays"
            name="numberOfDays"
            value={formData.numberOfDays}
            onChange={handleChange}
            min="1"
            required
          />
        </div>

        {error && <div className="error-message">{error}</div>}
        {success && <div className="success-message">{success}</div>}

        <button type="submit" className="submit-button" disabled={loading}>
          {loading ? 'Creating...' : 'Create Reservation'}
        </button>
      </form>
    </div>
  );
}

export default ReservationForm;
