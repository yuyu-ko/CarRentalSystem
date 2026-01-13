import React from 'react';
import axios from 'axios';
import './ReservationList.css';

const API_BASE_URL = 'http://localhost:8080/api';

function ReservationList({ reservations, onReservationDeleted, isAdmin = false, currentUser = null }) {
  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to cancel this reservation?')) {
      try {
        await axios.delete(`${API_BASE_URL}/reservations/${id}`);
        onReservationDeleted();
      } catch (err) {
        console.error('Failed to delete reservation:', err);
        alert('Failed to delete reservation. Please try again.');
      }
    }
  };

  const formatDateTime = (dateTimeString) => {
    const date = new Date(dateTimeString);
    return date.toLocaleString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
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

  const getCarIcon = (type) => {
    switch (type) {
      case 'SEDAN':
        return '🚙';
      case 'SUV':
        return '🚗';
      case 'VAN':
        return '🚐';
      default:
        return '🚗';
    }
  };

  return (
    <div className="reservation-list">
      <h2>Reservations</h2>
      {reservations.length === 0 ? (
        <div className="no-reservations">
          <p>No reservations yet</p>
        </div>
      ) : (
        <div className="reservations-container">
          {reservations.map((reservation) => (
            <div key={reservation.id} className="reservation-card">
              <div className="reservation-header">
                <span className="car-icon">{getCarIcon(reservation.carType)}</span>
                <span className="car-type">{getCarTypeLabel(reservation.carType)}</span>
              </div>
              <div className="reservation-details">
                <div className="detail-item">
                  <span className="detail-label">User:</span>
                  <span className="detail-value">{reservation.user?.username || reservation.customerName}</span>
                </div>
                <div className="detail-item">
                  <span className="detail-label">Start:</span>
                  <span className="detail-value">{formatDateTime(reservation.startDateTime)}</span>
                </div>
                <div className="detail-item">
                  <span className="detail-label">End:</span>
                  <span className="detail-value">{formatDateTime(reservation.endDateTime)}</span>
                </div>
                <div className="detail-item">
                  <span className="detail-label">Duration:</span>
                  <span className="detail-value">{reservation.numberOfDays} day(s)</span>
                </div>
              </div>
              <button
                className="delete-button"
                onClick={() => handleDelete(reservation.id)}
              >
                Cancel Reservation
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default ReservationList;
