-- psql -U postgres -d natural_center -f sql/datos_demo.sql
-- OPCIONAL: agrega 8 pedidos de ejemplo del "Cliente Demo" para que Pedidos y Reportes no se vean vacíos
-- (estados, sucursales, domicilios y métodos de pago variados). Descuenta el stock de los no cancelados.
-- Solo se ejecuta si todavía NO hay pedidos, así que correrlo dos veces no duplica nada.
DO $$
DECLARE u INT; pid INT; sid INT; prod INT; pr NUMERIC; tot NUMERIC; o RECORD; it RECORD;
BEGIN
  IF (SELECT count(*) FROM pedido) > 0 THEN
    RAISE NOTICE 'Ya hay pedidos: no se agregaron datos de ejemplo.';
    RETURN;
  END IF;
  SELECT id INTO u FROM usuario WHERE correo = 'cliente@correo.com';
  IF u IS NULL THEN RAISE NOTICE 'No existe el cliente demo.'; RETURN; END IF;
  FOR o IN SELECT * FROM (VALUES
    (75, 'Andalucía',    'RECOGER',   'EFECTIVO',      'ENTREGADO', '[["Moringa en cápsulas",1],["Aromática de manzanilla",2]]'::jsonb),
    (50, 'Bugalagrande', 'DOMICILIO', 'TRANSFERENCIA', 'ENTREGADO', '[["Omega 3",1]]'::jsonb),
    (35, 'Andalucía',    'RECOGER',   'TARJETA',       'ENTREGADO', '[["Sábila (aloe vera) en gel",2],["Árnica homeopática",1]]'::jsonb),
    (20, 'Bugalagrande', 'RECOGER',   'EFECTIVO',      'ENTREGADO', '[["Cúrcuma en polvo",2],["Té de jengibre y limón",2]]'::jsonb),
    (12, 'Andalucía',    'DOMICILIO', 'EFECTIVO',      'CANCELADO', '[["Caléndula en crema",1]]'::jsonb),
    (6,  'Bugalagrande', 'RECOGER',   'TARJETA',       'LISTO',     '[["Moringa en cápsulas",2]]'::jsonb),
    (2,  'Andalucía',    'DOMICILIO', 'TRANSFERENCIA', 'PENDIENTE', '[["Omega 3",1],["Sábila (aloe vera) en gel",1]]'::jsonb),
    (0,  'Bugalagrande', 'RECOGER',   'EFECTIVO',      'PENDIENTE', '[["Aromática de manzanilla",3]]'::jsonb)
  ) AS t(dias, suc, tipo, pago, estado, items) LOOP
    SELECT id INTO sid FROM sucursal WHERE ciudad = o.suc;
    INSERT INTO pedido(usuario_id, sucursal_id, fecha, tipo_entrega, direccion_entrega, metodo_pago, estado, total)
      VALUES (u, sid, now() - (o.dias || ' days')::interval - interval '3 hours', o.tipo,
              CASE WHEN o.tipo = 'DOMICILIO' THEN 'Calle 10 # 5-20, barrio Centro' END, o.pago, o.estado, 0)
      RETURNING id INTO pid;
    tot := 0;
    FOR it IN SELECT e->>0 AS nombre, (e->>1)::int AS cant FROM jsonb_array_elements(o.items) e LOOP
      SELECT id, precio INTO prod, pr FROM producto WHERE nombre = it.nombre;
      INSERT INTO detalle_pedido(pedido_id, producto_id, cantidad, precio_unitario, porcentaje_descuento)
        VALUES (pid, prod, it.cant, pr, 0);
      tot := tot + pr * it.cant;
      IF o.estado <> 'CANCELADO' THEN
        UPDATE inventario SET stock = GREATEST(stock - it.cant, 0) WHERE producto_id = prod AND sucursal_id = sid;
      END IF;
    END LOOP;
    UPDATE pedido SET total = tot WHERE id = pid;
  END LOOP;
END $$;
