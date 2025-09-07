import React from 'react';
import styles from '../styles/DishDetailModal.module.css';

/**
 * DishDetailModal Component
 * A modal to display detailed information about a selected dish.
 * @param {object} props - The component props.
 * @param {object} props.dish - The dish object with detailed information.
 * @param {function} props.onClose - Function to close the modal.
 * @param {function} props.onAddToCart - Function to add the dish to the cart.
 */
const DishDetailModal = ({ dish, onClose, onAddToCart }) => {
  const handleAddToCart = () => {
    onAddToCart(dish);
  };

  return (
    <div className={styles.modalOverlay} onClick={onClose}>
      <div className={styles.modalContent} onClick={(e) => e.stopPropagation()}>
        <button onClick={onClose} className={styles.closeButton}>&times;</button>

        <img src={dish.image} alt={dish.name} className={styles.modalImage} onError={(e) => {
          e.target.onerror = null;
          e.target.src = "https://placehold.co/800x600/F0F0F0/000000?text=Image+Not+Found";
        }} />

        <div className={styles.textContainer}>
          <h2 className={styles.dishName}>{dish.name}</h2>
          <p className={styles.dishDescription}>{dish.description}</p>

          <div className={styles.ingredientsContainer}>
            <h3 className={styles.ingredientsTitle}>Ingredients:</h3>
            <ul className={styles.ingredientsList}>
              {dish.ingredients.map((ingredient, index) => (
                <li key={index}>{ingredient}</li>
              ))}
            </ul>
          </div>

          <p className={styles.dishPrice}>${dish.price.toFixed(2)}</p>

          <button onClick={handleAddToCart} className={styles.addToCartButton}>
            Add to Cart
          </button>
        </div>
      </div>
    </div>
  );
};

export default DishDetailModal;