CREATE DATABASE IF NOT EXISTS auth_db CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
CREATE DATABASE IF NOT EXISTS academic_db CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
CREATE DATABASE IF NOT EXISTS campus_db CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
CREATE DATABASE IF NOT EXISTS announcement_db CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
CREATE DATABASE IF NOT EXISTS assistant_db CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;

GRANT ALL PRIVILEGES ON auth_db.* TO 'universidad'@'%';
GRANT ALL PRIVILEGES ON academic_db.* TO 'universidad'@'%';
GRANT ALL PRIVILEGES ON campus_db.* TO 'universidad'@'%';
GRANT ALL PRIVILEGES ON announcement_db.* TO 'universidad'@'%';
GRANT ALL PRIVILEGES ON assistant_db.* TO 'universidad'@'%';

FLUSH PRIVILEGES;
