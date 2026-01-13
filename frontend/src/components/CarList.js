import React from 'react';
import './CarList.css';

function CarList({ cars, isAdmin }) {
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
    <div className="car-list">
      <h2>Available Cars</h2>
      <div className="cars-grid">
        {cars.map((car) => (
          <div key={car.id} className="car-card">
            <div className="car-icon">{getCarIcon(car.type)}</div>
            <h3>{getCarTypeLabel(car.type)}</h3>
            {isAdmin && (
              <div className="car-info">
                <div className="info-item">
                  <span className="label">Total:</span>
                  <span className="value">{car.totalCount}</span>
                </div>
                <div className="info-item">
                  <span className="label">Available:</span>
                  <span className={`value ${car.availableCount === 0 ? 'unavailable' : 'available'}`}>
                    {car.availableCount}
                  </span>
                </div>
              </div>
            )}
            {isAdmin && car.availableCount === 0 && (
              <div className="unavailable-badge">Fully Booked</div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}

export default CarList;
