CREATE TABLE `Jugador` (
                           `id_jugador` INT NOT NULL AUTO_INCREMENT,
                           `nombre_jugador` VARCHAR(100) NOT NULL,
                           `dorsal_jugador` INT NOT NULL,
                           `habilidad_jugador` INT NOT NULL,
                           PRIMARY KEY (`id_jugador`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `Tanda` (
                         `id_tanda` INT NOT NULL AUTO_INCREMENT,
                         `id_arquero` INT NOT NULL,
                         `fecha` DATETIME DEFAULT CURRENT_TIMESTAMP,
                         PRIMARY KEY (`id_tanda`),
                         KEY `id_arquero` (`id_arquero`),
                         CONSTRAINT `Tanda_ibfk_1`
                             FOREIGN KEY (`id_arquero`) REFERENCES `Jugador` (`id_jugador`)
                                 ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `Detalle_Penalti` (
                                   `id_penalti` INT NOT NULL AUTO_INCREMENT,
                                   `id_tanda` INT NOT NULL,
                                   `id_tirador` INT NOT NULL,
                                   `goles` INT NOT NULL DEFAULT 0,
                                   `atajadas` INT NOT NULL DEFAULT 0,
                                   PRIMARY KEY (`id_penalti`),
                                   KEY `id_tanda` (`id_tanda`),
                                   KEY `id_tirador` (`id_tirador`),
                                   CONSTRAINT `Detalle_Penalti_ibfk_1`
                                       FOREIGN KEY (`id_tanda`) REFERENCES `Tanda` (`id_tanda`)
                                           ON DELETE CASCADE,
                                   CONSTRAINT `Detalle_Penalti_ibfk_2`
                                       FOREIGN KEY (`id_tirador`) REFERENCES `Jugador` (`id_jugador`)
                                           ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;