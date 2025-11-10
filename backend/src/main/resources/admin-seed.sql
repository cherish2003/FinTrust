-- Create default admin user for FinTrust Banking App
-- Username: admin
-- Password: admin123

USE fintrust;

-- Create admin user (BCrypt hashed password for 'admin123')
INSERT INTO users (username, email, password, role, created_at, updated_at)
VALUES ('admin', 'admin@fintrust.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye7lxtK4HwE3Z8JGrE8Q1i8j8P8hY3HLu', 'ADMIN', NOW(), NOW());

-- Create admin profile using the user_id from the previous insert
INSERT INTO admins (username, email, user_id, created_at)
SELECT 'admin', 'admin@fintrust.com', id, NOW() 
FROM users 
WHERE username = 'admin';

-- Verify the admin was created
SELECT u.id, u.username, u.email, u.role, a.admin_id
FROM users u
LEFT JOIN admins a ON u.id = a.user_id
WHERE u.username = 'admin';
