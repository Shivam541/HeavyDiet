// src/api.js

import { initialDishes } from './data.js';

const DISH_API_DELAY = 500; // Simulate network latency
const ORDER_HISTORY_KEY = 'orderHistory';

/**
 * Mocks fetching all dishes from a backend.
 * @returns {Promise<Array>} A promise that resolves with the list of dishes.
 */
export const fetchDishes = () => {
  return new Promise(resolve => {
    setTimeout(() => {
      resolve(initialDishes);
    }, DISH_API_DELAY);
  });
};

/**
 * Mocks fetching past orders from a backend.
 * @returns {Array} An array of past orders from localStorage.
 */
export const fetchOrderHistory = () => {
  try {
    const orders = JSON.parse(localStorage.getItem(ORDER_HISTORY_KEY)) || [];
    return orders;
  } catch (e) {
    console.error("Failed to parse order history from localStorage", e);
    return [];
  }
};

/**
 * Mocks posting a new order to a backend.
 * @param {object} order - The order object to save.
 * @returns {Promise<object>} A promise that resolves with the saved order.
 */
export const postOrder = (order) => {
  return new Promise(resolve => {
    setTimeout(() => {
      const orders = fetchOrderHistory();
      const newOrder = {
        ...order,
        id: Date.now(),
        timestamp: new Date().toISOString()
      };
      orders.push(newOrder);
      try {
        localStorage.setItem(ORDER_HISTORY_KEY, JSON.stringify(orders));
        resolve(newOrder);
      } catch (e) {
        console.error("Failed to save order history to localStorage", e);
        // Still resolve, but log the error
        resolve(newOrder);
      }
    }, DISH_API_DELAY);
  });
};