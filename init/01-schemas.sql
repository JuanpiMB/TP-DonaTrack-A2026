CREATE DATABASE IF NOT EXISTS donatrack_donaciones;
CREATE DATABASE IF NOT EXISTS donatrack_incentivos;
CREATE DATABASE IF NOT EXISTS donatrack_notificaciones;

GRANT ALL PRIVILEGES ON donatrack_donaciones.* TO 'donatrack'@'%';
GRANT ALL PRIVILEGES ON donatrack_incentivos.* TO 'donatrack'@'%';
GRANT ALL PRIVILEGES ON donatrack_notificaciones.* TO 'donatrack'@'%';
FLUSH PRIVILEGES;

