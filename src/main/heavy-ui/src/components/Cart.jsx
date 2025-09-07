import React from 'react';
import styles from '../styles/Cart.module.css';

/**
 * Cart Component
 * A modal-like view to display all items in the shopping cart with quantity controls.
 * @param {object} props - The component props.
 * @param {Array} props.items - An array of dish objects currently in the cart.
 * @param {function} props.onClose - Function to close the cart view.
 * @param {function} props.onIncreaseQuantity - Function to increase an item's quantity.
 * @param {function} props.onDecreaseQuantity - Function to decrease an item's quantity.
 * @param {function} props.onRemoveItem - Function to remove an item from the cart.
 */
const Cart = ({ items, onClose, onIncreaseQuantity, onDecreaseQuantity, onRemoveItem }) => {
  const total = items.reduce((sum, item) => sum + item.price * item.quantity, 0);

  return (
    <div className={styles.cartOverlay} onClick={onClose}>
      <div className={styles.cartContent} onClick={(e) => e.stopPropagation()}>
        <div className={styles.cartHeader}>
          <h2 className={styles.cartTitle}>Your Cart</h2>
          <button onClick={onClose} className={styles.closeButton}>&times;</button>
        </div>

        {items.length === 0 ? (
          <p className={styles.emptyCartMessage}>Your cart is empty.</p>
        ) : (
          <>
            <ul className={styles.itemList}>
              {items.map(item => (
                <li key={item.id} className={styles.item}>
                  <img src={item.image} alt={item.name} className={styles.itemImage} onError={(e) => {
                      e.target.onerror = null;
                      e.target.src = "https://placehold.co/50x50/F0F0F0/000000?text=Item";
                  }} />
                  <div className={styles.itemDetails}>
                    <h3 className={styles.itemName}>{item.name}</h3>
                    <p className={styles.itemPrice}>${(item.price * item.quantity).toFixed(2)}</p>
                    <div className={styles.quantityControls}>
                      <button onClick={() => onDecreaseQuantity(item.id)} className={styles.quantityButton}>-</button>
                      <span className={styles.quantity}>{item.quantity}</span>
                      <button onClick={() => onIncreaseQuantity(item.id)} className={styles.quantityButton}>+</button>
                    </div>
                  </div>
                  <button onClick={() => onRemoveItem(item.id)} className={styles.removeButton}>
                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" className="lucide lucide-trash-2"><path d="M3 6h18"/><path d="M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6"/><path d="M8 6V4c0-1 1-2 2-2h4c1 0 2 1 2 2v2"/><line x1="10" x2="10" y1="11" y2="17"/><line x1="14" x2="14" y1="11" y2="17"/></svg>
                  </button>
                </li>
              ))}
            </ul>
            <div className={styles.cartSummary}>
              <h3 className={styles.totalTitle}>Total:</h3>
              <p className={styles.totalPrice}>${total.toFixed(2)}</p>
            </div>
            <button className={styles.checkoutButton}>
              Checkout
            </button>
          </>
        )}
      </div>
    </div>
  );
};

export default Cart;