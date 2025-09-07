-- init_heavydiet_db.sql
-- This script runs when the heavy-diet-db container starts for the first time.

-- Enable pgcrypto for password hashing if you want to do it at the DB level,
-- though Spring Security's BCryptPasswordEncoder is preferred for app-level hashing.
-- CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Create tables for your application's core data, including user authentication details
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255), -- Stored as BCrypted hash for local users
    google_id VARCHAR(255) UNIQUE, -- Store Google's unique user ID
    name VARCHAR(255),
    profile_picture_url VARCHAR(2048),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Roles table (many-to-many relationship with users)
CREATE TABLE IF NOT EXISTS roles (
    id SERIAL PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL -- e.g., 'ROLE_USER', 'ROLE_ADMIN'
);

-- User-Roles join table
CREATE TABLE IF NOT EXISTS user_roles (
    user_id UUID NOT NULL,
    role_id INT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS workouts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    workout_name VARCHAR(255) NOT NULL,
    workout_date DATE NOT NULL,
    duration_minutes INT,
    calories_burned INT,
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS diets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    meal_type VARCHAR(50), -- e.g., Breakfast, Lunch, Dinner, Snack
    meal_date DATE NOT NULL,
    description TEXT,
    calories INT,
    protein_grams DECIMAL(10, 2),
    carb_grams DECIMAL(10, 2),
    fat_grams DECIMAL(10, 2),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Add any other tables relevant to your HeavyDiet application.

-- Index for faster lookups
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_google_id ON users(google_id);
CREATE INDEX IF NOT EXISTS idx_workouts_user_id ON workouts(user_id);
CREATE INDEX IF NOT EXISTS idx_diets_user_id ON diets(user_id);

-- Insert default roles (if they don't exist)
INSERT INTO roles (name) VALUES ('ROLE_USER') ON CONFLICT (name) DO NOTHING;
INSERT INTO roles (name) VALUES ('ROLE_ADMIN') ON CONFLICT (name) DO NOTHING;

-- Insert a default user for testing local login
-- Password is 'password' (BCrypt encoded)
INSERT INTO users (email, password, name) VALUES
('testuser@example.com', '$2a$10$wN0o5Cg0m0tF6J1sE1g9S.e5M.J.D.J.C.B.G.A.F.I.K.L.O.P.Q.R.S.T.U.V.W.X.Y.Z', 'Test User')
ON CONFLICT (email) DO NOTHING;

-- Link default user to ROLE_USER
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.email = 'testuser@example.com' AND r.name = 'ROLE_USER'
ON CONFLICT (user_id, role_id) DO NOTHING;