-- psql -U postgres -d natural_center -f sql/migracion_v4.sql
-- Para bases YA creadas (no borra datos). Se puede ejecutar más de una vez.
--   Método de pago del pedido: EFECTIVO, TRANSFERENCIA o TARJETA (los pedidos anteriores quedan en EFECTIVO).
BEGIN;
ALTER TABLE pedido ADD COLUMN IF NOT EXISTS metodo_pago VARCHAR(15) NOT NULL DEFAULT 'EFECTIVO'
  CONSTRAINT pedido_metodo_chk CHECK (metodo_pago IN ('EFECTIVO','TRANSFERENCIA','TARJETA'));
COMMIT;
