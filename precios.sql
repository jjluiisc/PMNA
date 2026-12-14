
insert ignore into ListaPrecio 
select compania, codigo, 1, ROUND(POWER(10,FLOOR(RAND()*(4-1)+1))*RAND(),2), now() from Producto;

update ListaPrecio set precio = ROUND(POWER(10,FLOOR(RAND()*(4-1)+1))*RAND(),2), modificacion = now() where precio = 0;

update Cliente set listaprecio = 1 where listaprecio is null;

