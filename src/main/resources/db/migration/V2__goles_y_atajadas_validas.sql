ALTER TABLE Detalle_Penalti
    ADD CONSTRAINT chk_estadisticas_validas CHECK (goles IN(0,1) AND atajadas IN(0,1) AND goles + atajadas = 1);