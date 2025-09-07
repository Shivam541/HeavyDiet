import React, { useState } from 'react';
import DishCard from './components/DishCard.jsx';
import DishDetailModal from './components/DishDetailModal.jsx';
import Cart from './components/Cart.jsx';
import styles from './App.module.css';

function App() {
  const storeData = {
    name: "The Fusion Plate",
    tagline: "Where flavors from around the world meet.",
  };

  const initialDishes = [
    { id: 1, name: "Spicy Tofu Noodles", category: "Main Course", price: 12.99, image: "https://placehold.co/400x300/F0F0F0/000000?text=Dish+1", nutrients: { protein: "25g", carbs: "50g", fats: "15g" }, description: "A fiery mix of firm tofu, crisp vegetables, and al dente noodles tossed in a chili-garlic sauce.", ingredients: ["Tofu", "Noodles", "Bell Peppers", "Carrots", "Onions", "Chili Sauce"] },
    { id: 2, name: "Crispy Spring Rolls", category: "Snacks", price: 6.50, image: "https://placehold.co/400x300/F0F0F0/000000?text=Dish+2", nutrients: { protein: "5g", carbs: "20g", fats: "10g" }, description: "Golden-fried rolls filled with a delicious blend of shredded cabbage, carrots, and glass noodles.", ingredients: ["Rice paper", "Cabbage", "Carrots", "Glass noodles", "Soy sauce"] },
    { id: 3, name: "Chocolate Lava Cake", category: "Desserts/Sweets", price: 8.00, image: "https://placehold.co/400x300/F0F0F0/000000?text=Dish+3", nutrients: { protein: "8g", carbs: "60g", fats: "25g" }, description: "A rich, moist chocolate cake with a warm, gooey molten center, served with a scoop of vanilla ice cream.", ingredients: ["Flour", "Sugar", "Cocoa powder", "Butter", "Eggs", "Vanilla extract"] },
    { id: 4, name: "Mushroom Risotto", category: "Main Course", price: 15.75, image: "https://placehold.co/400x300/F0F0F0/000000?text=Dish+4", nutrients: { protein: "12g", carbs: "45g", fats: "18g" }, description: "Creamy Arborio rice with sautéed wild mushrooms, Parmesan cheese, and a hint of truffle oil.", ingredients: ["Arborio rice", "Mushrooms", "Vegetable broth", "Parmesan cheese", "Onions", "Truffle oil"] },
    { id: 5, name: "Fruit Sorbet", category: "Desserts/Sweets", price: 7.25, image: "https://placehold.co/400x300/F0F0F0/000000?text=Dish+5", nutrients: { protein: "1g", carbs: "35g", fats: "0g" }, description: "A refreshing and light frozen dessert made from a blend of seasonal fresh fruits.", ingredients: ["Seasonal fruits", "Sugar", "Water"] },
    { id: 6, name: "Cheesy Garlic Bread", category: "Snacks", price: 5.99, image: "https://placehold.co/400x300/F0F0F0/000000?text=Dish+6", nutrients: { protein: "10g", carbs: "30g", fats: "12g" }, description: "Toasted artisan bread topped with a rich mix of melted cheeses and a savory garlic butter spread.", ingredients: ["Artisan bread", "Mozzarella cheese", "Cheddar cheese", "Garlic", "Butter", "Parsley"] },
  ];

  const [selectedCategory, setSelectedCategory] = useState("All");
  const [selectedDish, setSelectedDish] = useState(null);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [cartItems, setCartItems] = useState([]);
  const [isCartOpen, setIsCartOpen] = useState(false);

  const categories = ["All", ...new Set(initialDishes.map(dish => dish.category))];

  const handleCategoryChange = (category) => {
    setSelectedCategory(category);
  };

  const openDishModal = (dish) => {
    setSelectedDish(dish);
    setIsModalOpen(true);
  };

  const closeDishModal = () => {
    setIsModalOpen(false);
    setSelectedDish(null);
  };

  const addToCart = (dish) => {
    setCartItems(prevItems => {
      const existingItem = prevItems.find(item => item.id === dish.id);
      if (existingItem) {
        return prevItems.map(item =>
          item.id === dish.id ? { ...item, quantity: item.quantity + 1 } : item
        );
      }
      return [...prevItems, { ...dish, quantity: 1 }];
    });
    closeDishModal();
  };

  // New function to increase the quantity of an item
  const increaseQuantity = (dishId) => {
    setCartItems(prevItems =>
      prevItems.map(item =>
        item.id === dishId ? { ...item, quantity: item.quantity + 1 } : item
      )
    );
  };

  // New function to decrease the quantity of an item
  const decreaseQuantity = (dishId) => {
    setCartItems(prevItems =>
      prevItems.map(item =>
        item.id === dishId ? { ...item, quantity: Math.max(1, item.quantity - 1) } : item
      )
    );
  };

  // New function to remove an item from the cart
  const removeItem = (dishId) => {
    setCartItems(prevItems => prevItems.filter(item => item.id !== dishId));
  };

  const filteredDishes = initialDishes.filter(dish =>
    selectedCategory === "All" || dish.category === selectedCategory
  );

  const totalItemsInCart = cartItems.reduce((total, item) => total + item.quantity, 0);

  return (
    <div className={styles.appContainer}>
      <header className={styles.heroSection}>
        <div className={styles.heroCard}>
          <div className={styles.heroGradient}></div>
          <div className={styles.heroContent}>
            <h1 className={styles.heroTitle}>{storeData.name}</h1>
            <p className={styles.heroTagline}>{storeData.tagline}</p>
          </div>
        </div>
      </header>

      {/* Cart button and item count badge */}
      <button onClick={() => setIsCartOpen(!isCartOpen)} className={styles.cartButton}>
        <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" className="lucide lucide-shopping-cart"><circle cx="8" cy="21" r="1" /><circle cx="19" cy="21" r="1" /><path d="M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12" /></svg>
        {totalItemsInCart > 0 && (
          <span className={styles.cartItemCount}>{totalItemsInCart}</span>
        )}
      </button>

      <nav className={styles.navBar}>
        {categories.map(category => (
          <button
            key={category}
            onClick={() => handleCategoryChange(category)}
            className={`${styles.navButton} ${selectedCategory === category ? styles.navButtonActive : ''}`}
          >
            {category}
          </button>
        ))}
      </nav>

      <main className={styles.dishGrid}>
        {filteredDishes.map(dish => (
          <DishCard key={dish.id} dish={dish} onClick={() => openDishModal(dish)} />
        ))}
      </main>

      {/* Render the modal component if isModalOpen is true */}
      {isModalOpen && selectedDish && (
        <DishDetailModal
          dish={selectedDish}
          onClose={closeDishModal}
          onAddToCart={addToCart}
        />
      )}

      {isCartOpen && (
        <Cart
          items={cartItems}
          onClose={() => setIsCartOpen(false)}
          onIncreaseQuantity={increaseQuantity}
          onDecreaseQuantity={decreaseQuantity}
          onRemoveItem={removeItem}
        />
      )}
    </div>
  );
}

export default App;