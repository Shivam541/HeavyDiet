This document outlines the frontend requirements for the Heavy Diet application, focusing on user experience, design, and core functionality for both the user and admin panels. The application will be built using React with a modern, responsive design.

1. Core Technology Stack
   Framework: React 18+ (using Vite for a fast setup).

Styling: Tailwind CSS for a utility-first approach. Tailwind's responsive prefixes (sm:, md:, lg:) will be used to ensure the app looks great on all devices.

Design: A glassmorphism aesthetic will be implemented. This involves creating blurred, translucent panels to showcase dishes and information beautifully.

State Management: React's built-in useState and useContext hooks will be sufficient for this scale, or a lightweight library like Zustand can be considered for slightly more complex state.

Authentication: The frontend will integrate with Google's OAuth2 client library for authentication.

Routing: React Router for handling client-side navigation between different views (e.g., home, order history, admin dashboard).

2. Design and User Interface
   The application will have a clean, modern look with a glassmorphism theme.

Color Palette: The color scheme will be based on your "green, woody, and soil" theme, using muted greens, earthy browns, and a clean off-white background.

Glassmorphism: Tailwind CSS will be used to create the effect with classes like bg-white/10 backdrop-blur-md rounded-2xl shadow-lg. Dishes, buttons, and information panels will all use this visual style.

Responsive Layout: The design will be fully responsive, ensuring a consistent and optimal user experience on mobile phones, tablets, and desktops.

3. User Panel
   This panel is designed for a seamless customer experience.

Authentication: A prominent "Sign In with Google" button will be the primary entry point.

Main Dish View:

A hero section at the top with a store name and tagline.

A navigation bar for filtering dishes by category: "All," "Snacks," "Main Course," "Desserts/Sweets."

A grid of beautiful glassmorphic "Dish Cards." Each card will show the dish's logo/image, name, price, and a quick summary of nutrients (protein, carbs, fats).

Dish Detail View:

A modal or new page will open when a dish is selected.

It will display a larger image, full ingredient list, a detailed nutrient breakdown, and a clear "Add to Cart" button.

Cart & Checkout:

A slide-out or separate page for the user's cart.

The cart will show a list of items, quantities, and a total price.

The checkout process will include:

Order Type Selection: Radio buttons for "Pickup" or "Eat There."

Pickup Time Scheduling: A simple time picker for the user to select their pickup time (e.g., "in 10 minutes," or a specific time slot).

Payment: Integration with a payment gateway. For a simple implementation, this could redirect to the gateway's page or open a modal for payment details.

Order History: A dedicated page where users can view their past orders, their current status, and details.

4. Admin Panel
   This panel is for the merchant to manage the business.

Dashboard:

A central view showing key store-level metrics aggregated from the backend. This would include total revenue, a graph of revenue per month, and a count of total transactions.

A list of pending or active orders, with the ability to update their status (e.g., from "Pending" to "Preparing").

Dish Management:

A list of all dishes for the store.

Buttons to "Add New Dish," "Edit," and "Delete."

A form for adding/editing a dish with fields for name, price, description, category, nutrient values, and an option to upload an image.

Store Management (Minimal): A simple page to view and edit the store's information like name and address.

5. Additional Considerations
   Error Handling: The UI will display user-friendly error messages for failed API calls or invalid inputs.

Loading States: A loading spinner or skeleton screen will be shown while fetching data from the backend.

Browser Compatibility: The application will be tested on modern browsers to ensure a consistent experience.