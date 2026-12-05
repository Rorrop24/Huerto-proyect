-- Cuentas de demostración (una por cada rol). Las contraseñas están en el README; aquí solo va su hash.
INSERT INTO usuarios (id, nombre, correo, rol, hash_contrasena, sal) VALUES
    (1, 'Profesor Carlos Silva', 'docente@huerto.cl', 'DOCENTE', 'cSNQoWQ3yET8+xHSjUMw5L2tU2bZonHw7GbUHvTZ1S0=', 'ds5Ed4RM+/+DIkJVuvZnQA=='),
    (2, 'Estudiante Mateo Rojas', 'mateo@huerto.cl', 'ALUMNO', 'ctM2cnP+FMeDcuodpWEHA+ZNbHRWSvCNPu0tbDnzh8I=', 'Tyzpq9KvPkCGAimbMJRSmg=='),
    (3, 'Estudiante Sofía Muñoz', 'sofia@huerto.cl', 'ALUMNO', 'tTUxiyplP+bqJI1dEIYcUYa6YbhBb6IOj+v7yEQWqEI=', 'y9h5sXICXZegcvdONtNFbA=='),
    (4, 'Estudiante Diego Pérez', 'diego@huerto.cl', 'ALUMNO', 'zFJX1DoSF/x43x+StQuJDvG4iMdwpEDltm3NMSDhzgU=', '9pXuA3HUblCtAY1r7jBzEQ=='),
    (5, 'Administradora Ana Torres', 'admin@huerto.cl', 'ADMINISTRADOR', 'UzCJ0eCs1QXyLRSQhkZ0WalVDSwkdUw3gqsh9HEdX7w=', 'YgmVd6PluhhmLxI+mng0qg=='),
    (6, 'Encargado Pedro Soto', 'mantencion@huerto.cl', 'ENCARGADO', 'm6RSKZInZNrkRnX68ODGmEodnrGol5n2lvumxmKpKQA=', 'himS3pxce3B+JPbqqw4JIg==');
