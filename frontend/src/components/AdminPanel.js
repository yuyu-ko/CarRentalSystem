import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './AdminPanel.css';

const API_BASE_URL = 'http://localhost:8080/api';

function AdminPanel({ cars, onCarsUpdated }) {
  const [editingCar, setEditingCar] = useState(null);
  const [totalCount, setTotalCount] = useState('');

  const handleEdit = (car) => {
    setEditingCar(car);
    setTotalCount(car.totalCount.toString());
  };

  const handleCancel = () => {
    setEditingCar(null);
    setTotalCount('');
  };

  const handleSave = async () => {
    try {
      await axios.post(`${API_BASE_URL}/cars`, {
        type: editingCar.type,
        totalCount: parseInt(totalCount)
      });
      
      onCarsUpdated();
      handleCancel();
    } catch (error) {
      alert('Update failed: ' + (error.response?.data?.message || error.message));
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

  return (
    <div className="admin-panel">
      <h2>📊 Admin Panel</h2>
      <div className="admin-cars-list">
        {cars.map((car) => (
          <div key={car.id} className="admin-car-item">
            <div className="admin-car-info">
              <h3>{getCarTypeLabel(car.type)}</h3>
              {editingCar?.id === car.id ? (
                <div className="admin-edit-form">
                  <label>
                    Total Count:
                    <input
                      type="number"
                      min="0"
                      value={totalCount}
                      onChange={(e) => setTotalCount(e.target.value)}
                    />
                  </label>
                  <div className="admin-edit-buttons">
                    <button onClick={handleSave} className="save-btn">Save</button>
                    <button onClick={handleCancel} className="cancel-btn">Cancel</button>
                  </div>
                </div>
              ) : (
                <div className="admin-car-details">
                  <p>Total: {car.totalCount}</p>
                  <p>Available: {car.availableCount}</p>
                  <button onClick={() => handleEdit(car)} className="edit-btn">
                    Edit Inventory
                  </button>
                </div>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

export default AdminPanel;
