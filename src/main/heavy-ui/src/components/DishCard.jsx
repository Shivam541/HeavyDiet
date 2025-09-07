import React from 'react';
import styles from '../styles/DishCard.module.css';

/**
 * DishCard Component
 * A reusable component to display a single dish.
 * It uses a CSS Module for styling to ensure consistent and encapsulated styles.
 * @param {object} props - The component props.
 * @param {object} props.dish - The dish object containing name, price, and image.
 * @param {function} props.onClick - Function to handle click events on the card.
 */
const DishCard = ({ dish, onClick }) => {
  return (
    <div onClick={onClick} className={styles.dishCardWrapper}>
      <div className={styles.dishCardContainer}>
        <img
          src={dish.image}
          alt={dish.name}
          className={styles.dishImage}
          onError={(e) => {
            e.target.onerror = null;
            e.target.src = "https://placehold.co/400x300/F0F0F0/000000?text=Image+Not+Found";
          }}
        />
        <h3 className={styles.dishName}>{dish.name}</h3>
        <p className={styles.dishPrice}>${dish.price.toFixed(2)}</p>

        {dish.nutrients && (
          <div className={styles.nutrientsContainer}>
            <span className={styles.nutrientItem}>
              <span className={styles.nutrientValue}>{dish.nutrients.protein}</span> protein
            </span>
            <span className={styles.nutrientItem}>
              <span className={styles.nutrientValue}>{dish.nutrients.carbs}</span> carbs
            </span>
            <span className={styles.nutrientItem}>
              <span className={styles.nutrientValue}>{dish.nutrients.fats}</span> fats
            </span>
          </div>
        )}
      </div>
    </div>
  );
};

export default DishCard;