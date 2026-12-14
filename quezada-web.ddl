
drop database quezada;
create database quezada;

use quezada;

CREATE TABLE Compania (compania varchar(20) not null, razonsocial varchar(100) not null, nombre varchar(100) not null, 
	direccion varchar(10) not null, rfc varchar(20) not null, telefono varchar(20) not null,
	prdescuentopp double not null, prcomision double not null, prcostoempaque double not null, regimenfiscal varchar(10) not null, 
	PRIMARY KEY (compania)
	) ENGINE=InnoDB;

CREATE TABLE CertificadoSelloDigital (compania varchar(20) not null, nocertificado varchar(20) not null, 
	password varchar(30) not null, fechainicial datetime not null, fechafinal datetime not null,
	archivokey blob, archivocer blob, archivop12 blob,
	PRIMARY KEY (compania, nocertificado),
	FOREIGN KEY (compania) REFERENCES Compania(compania)
	) ENGINE=InnoDB;

CREATE TABLE Direccion (direccion varchar(10) not null, calle varchar(60) not null, noexterior varchar(20), nointerior varchar(20), colonia varchar(60) not null, 
	poblacion varchar(10) not null, entidadfederativa varchar(10) not null, pais varchar(10) not null, codigopostal varchar(10) not null,
	PRIMARY KEY (direccion)
	) ENGINE=InnoDB;

CREATE TABLE Almacen (compania varchar(20) not null, almacen int not null, descripcion varchar(120), 
	PRIMARY KEY (compania, almacen),
	FOREIGN KEY (compania) REFERENCES Compania (compania)
	) ENGINE=InnoDB;

CREATE TABLE Linea (compania varchar(20) not null, linea varchar(20) not null, descripcion varchar(120), 
	PRIMARY KEY (compania, linea),
	FOREIGN KEY (compania) REFERENCES Compania (compania)
	) ENGINE=InnoDB;

CREATE TABLE Producto (compania varchar(20) not null, codigo varchar(20) not null, descripcion varchar(120), linea varchar(20), unidadmedida varchar(10), unidadesempaque double,
	reservada double, existencia double, costopromedio double, ultimocosto double, status varchar(1), clasificacion varchar(1), peso double, volumen double, modificacion datetime, 
	PRIMARY KEY (compania, codigo),
	FOREIGN KEY (compania) REFERENCES Compania (compania)
	) ENGINE=InnoDB;

CREATE TABLE ClaveAlterna (compania varchar(20) not null, codigo varchar(20) not null, clave varchar(20), modificacion datetime, 
	PRIMARY KEY (compania, codigo, clave),
	FOREIGN KEY (compania) REFERENCES Compania (compania)
	) ENGINE=InnoDB;

CREATE TABLE ListaPrecio (compania varchar(20) not null, codigo varchar(20) not null, listaprecio int not null, precio double, modificacion datetime,
	PRIMARY KEY (compania, codigo, listaprecio),
	FOREIGN KEY (compania) REFERENCES Compania (compania)
	) ENGINE=InnoDB;

CREATE TABLE Promocion (compania varchar(20) not null, flpromocion int not null, fecreacion datetime not null, status varchar(2) not null, femodificacion datetime, 
	codigo varchar(20) not null, descripcion varchar(120), usuario varchar(30) not null, feiniciovigencia datetime not null, fefinvigencia datetime,
	cliente varchar(20), nombre varchar(120), tipo varchar(1) not null, escala double not null, precio double not null, prdescuento double not null,
	PRIMARY KEY(compania, flpromocion), 
	FOREIGN KEY(compania, codigo) REFERENCES Producto (compania, codigo),
	FOREIGN KEY(compania) REFERENCES Compania (compania)
	) ENGINE=InnoDB;

CREATE TABLE Cliente (compania varchar(20) not null, cliente varchar(20) not null, status varchar(1), nombre varchar(120), rfc varchar(15), calle varchar(120), 
	interior varchar(30), exterior varchar(30), colonia varchar(60), localidad varchar(60), poblacion varchar(60), entidadfederativa varchar(60), 
	pais varchar(60), codigopostal varchar(10), telefono varchar(30), email varchar(120), clasificacion varchar(10), credito varchar(1), 
	plazo int, limitecredito double, saldo double, prdescuento double, vendedor varchar(20), listaprecio int, latitud double, longitud double, 
	clavepais varchar(20), validarprecios varchar(5), almacen int, modificacion datetime,  
	PRIMARY KEY (compania, cliente)
	) ENGINE=InnoDB;
CREATE TABLE ClienteDireccion (compania varchar(20) not null, cliente varchar(20) not null, direccion varchar(10) not null,
	PRIMARY KEY (compania, cliente, direccion),
	FOREIGN KEY (compania, cliente) REFERENCES Cliente (compania, cliente)
	) ENGINE=InnoDB;

CREATE TABLE Vendedor (
	compania varchar(20) not null, vendedor varchar(20) not null, status varchar(1), nombre varchar(120), clasificacion varchar(10), comision double,
	modificacion datetime, 
	PRIMARY KEY (compania, vendedor)
	) ENGINE=InnoDB;

CREATE TABLE Folio ( 
	compania varchar(20) not null, tipo varchar(20) not null, folio int,
	PRIMARY KEY (compania, tipo),
	FOREIGN KEY (compania) REFERENCES Compania (compania)
	) ENGINE=InnoDB;

CREATE TABLE SubePedido (compania varchar(20) not null, flsubepedido int not null, 
	usuario varchar(30) not null, fecha datetime not null, 
	archivo varchar(120) not null, clase varchar(20) not null, tipo varchar(120) not null, tamano double not null, status varchar(2) not null,
	datos longblob not null, fechaproceso datetime, 
	PRIMARY KEY (compania, flsubepedido)
	) ENGINE=InnoDB;

CREATE TABLE PrePedido (compania varchar(20) not null, flprepedido int not null, flsubepedido int not null, status varchar(2) not null, fecha datetime not null,
	tiempo bigint not null, clase varchar(20) not null, cliente varchar(20) not null, nombrecliente varchar(120) not null, clavepais varchar(20), 
	validarprecios varchar(5), clasificacion varchar(10), referencia varchar(20) not null, prcomision double not null, piezas double not null,
	PRIMARY KEY (compania, flprepedido)
	) ENGINE=InnoDB;

CREATE TABLE PrePedidoDetalle (compania varchar(20) not null, flprepedido int not null, sku varchar(20) not null, descripcion varchar(200) not null,
	piezas double not null, precio double not null, prdescuento double not null, prcomision double not null, flpromocion int not null,
	tipopromocion varchar(1) not null, valorpromocion double not null, 
	PRIMARY KEY (compania, flprepedido, sku)
	) ENGINE=InnoDB;

CREATE TABLE Pedido (
	compania varchar(20) not null, flpedido int not null, flsubepedido int, vendedor varchar(20) not null, cliente varchar(20) not null, nombrecliente varchar(120) not null, 
	clavepais varchar(20), validarprecios varchar(5), clasificacion varchar(10), fecreacion datetime, status varchar(2), femodificacion datetime, usuario varchar(30) not null, 
	referencia varchar(20), validacion varchar(2) not null, documento varchar(20), observaciones int, observacionesprecios int, observacionescredito int, 
	prcomision double not null, direccion varchar(10), enlazado varchar(1) not null,
	PRIMARY KEY(compania, flpedido), 
	FOREIGN KEY(compania) REFERENCES Compania(compania)
	) ENGINE=InnoDB;
CREATE TABLE PedidoDetalle (
	compania varchar(20) not null, flpedido int not null, codigo varchar(20) not null, clave varchar(20) not null, descripcion varchar(120), costo double not null,
	cantidad double not null, preciolista double not null, flpromocion int not null, tipopromocion varchar(1) not null, valorpromocion double not null, 
	precio double not null, preciocliente double not null, importe double not null, prdescuentocomercial double not null, 
	prdescuento double not null, descuento double not null, prieps double not null, ieps double not null, 
	priva double not null, iva double not null, total double not null, femodificacion datetime, precioespecial varchar(1), 
	PRIMARY KEY(compania, flpedido, codigo), 
	FOREIGN KEY(compania, flpedido) REFERENCES Pedido (compania, flpedido)
	) ENGINE=InnoDB;

CREATE TABLE PedidoBitacora (
	compania varchar(20) not null, flpedido int not null, status varchar(2) not null,
	fechabitacora datetime not null, usuario varchar(30) not null, 
	PRIMARY KEY (compania, flpedido, status)
	) ENGINE=InnoDB;

CREATE TABLE OrdenSurtido (compania varchar(20) not null, flsurtido int not null, flpedido int not null, florden int not null, 
	referencia varchar(20), status varchar(2) not null, fechastatus datetime not null, documento varchar(20) not null, 
	usuario varchar(30) not null, fecha datetime not null, tiempo bigint not null, equipo varchar(20) not null, surtidor varchar(30) not null, 
	fechainicio datetime, fechatermino datetime, piezas double not null, total double not null, surtidas double not null, 
	PRIMARY KEY (compania, flsurtido)
	) ENGINE=InnoDB;
CREATE INDEX OrdenSurtidoINDX1 ON OrdenSurtido (compania, flpedido);
CREATE INDEX OrdenSurtidoINDX2 ON OrdenSurtido (compania, status);

CREATE TABLE OrdenSurtidoDetalle (compania varchar(20) not null, flsurtido int not null, fldsurtido int not null, status varchar(2) not null, 
	codigo varchar(20) not null, descripcion varchar(200) not null, ubicacion varchar(40) not null, 
	piezas double not null, precio double not null, total double not null, surtidas double not null, 
	PRIMARY KEY (compania, flsurtido, fldsurtido)
	) ENGINE=InnoDB;

CREATE TABLE OrdenSurtidoDetalleCaja (compania varchar(20) not null, flsurtido int not null, fldsurtido int not null, flcaja int not null, 
	status varchar(2) not null, codigo varchar(20) not null, descripcion varchar(200) not null, surtidas double not null,
	PRIMARY KEY (compania, flsurtido, fldsurtido, flcaja)
	) ENGINE=InnoDB;

CREATE TABLE OrdenSurtidoBitacora (
	id int not null AUTO_INCREMENT, compania varchar(20) not null, flsurtido int not null, 
	flpedido int not null, fechabitacora datetime not null, usuario varchar(30) not null, status varchar(2) not null, 
	PRIMARY KEY (id)
	) ENGINE=InnoDB;
CREATE INDEX OrdenSurtidoBitacoraINDX1 ON OrdenSurtidoBitacora (compania, flpedido);

CREATE TABLE ContenedorSurtido (compania varchar(20) not null, flcontenedor int not null, flsurtido int not null, flpedido int not null, florden int not null, 
	referencia varchar(20), status varchar(2) not null, fechastatus datetime not null, documento varchar(20) not null, 
	usuario varchar(30) not null, fecha datetime not null, tiempo bigint not null, equipo varchar(20) not null, verificador varchar(30) not null, 
	fechainicio datetime, fechatermino datetime, surtidas double not null, total double not null, verificadas double not null, observaciones int,
	PRIMARY KEY (compania, flcontenedor)
	) ENGINE=InnoDB;
CREATE INDEX ContenedorSurtidoINDX1 ON ContenedorSurtido (compania, flpedido);
CREATE INDEX ContenedorSurtidoINDX2 ON ContenedorSurtido (compania, status);

CREATE TABLE ContenedorSurtidoDetalle (compania varchar(20) not null, flcontenedor int not null, fldcontenedor int not null, status varchar(2) not null, 
	codigo varchar(20) not null, descripcion varchar(200) not null, ubicacion varchar(40) not null, contenedor varchar(30) not null,
	piezas double not null, surtidas double not null, precio double not null, total double not null, verificadas double not null, 
	PRIMARY KEY (compania, flcontenedor, fldcontenedor)
	) ENGINE=InnoDB;

CREATE TABLE ContenedorSurtidoBitacora (
	id int not null AUTO_INCREMENT, compania varchar(20) not null, flcontenedor int not null, 
	flpedido int not null, fechabitacora datetime not null, usuario varchar(30) not null, status varchar(2) not null, 
	PRIMARY KEY (id)
	) ENGINE=InnoDB;
CREATE INDEX ContenedorSurtidoBitacoraINDX1 ON ContenedorSurtidoBitacora (compania, flpedido);

CREATE TABLE Surtidor (compania varchar(20) not null, surtidor varchar(30) not null,
	password varchar(20) not null, equipo varchar(20) not null, estado varchar(2), nombre varchar(80) not null, 
	PRIMARY KEY (compania, surtidor)
	) ENGINE=InnoDB;

CREATE TABLE Verificador (compania varchar(20) not null, verificador varchar(30) not null,
	password varchar(20) not null, equipo varchar(20) not null, estado varchar(2), nombre varchar(80) not null, 
	PRIMARY KEY (compania, verificadoverificador)
	) ENGINE=InnoDB;

CREATE TABLE CuentaPorCobrar (
	compania varchar(20) not null, cliente varchar(20) not null, referencia varchar(20) not null, concepto int not null, cargo int not null,
	documento varchar(20) not null, fecha datetime not null, vencimiento datetime not null, importe double, pagos double, saldo double,
	PRIMARY KEY(compania, cliente, referencia, concepto, cargo), 
	FOREIGN KEY(compania) REFERENCES Compania(compania)
	) ENGINE=InnoDB;

CREATE TABLE Observaciones (
	compania varchar(20) not null, flobservaciones int not null, observaciones text not null, usuario varchar(30) not null,
	PRIMARY KEY(compania, flobservaciones), 
	FOREIGN KEY(compania) REFERENCES Compania(compania)
	) ENGINE=InnoDB;


CREATE TABLE Ubicacion (
	compania varchar(20) not null, ubicacion varchar(50) not null, descripcion varchar(100) not null, 
	PRIMARY KEY (compania, ubicacion)
	) ENGINE=InnoDB;

CREATE TABLE Inventario (
	compania varchar(20) not null, flinventario int not null,
	descripcion varchar(40) not null, feinicio datetime, fetermino datetime, status varchar(2), fase varchar(3), fefase datetime,
	feprimerconteo datetime, fesegundoconteo datetime, fetercerconteo datetime,
	PRIMARY KEY (compania, flinventario),
	FOREIGN KEY (compania) REFERENCES Compania (compania)
	) ENGINE=InnoDB;
CREATE TABLE InventarioDetalle (
	fldinventario int not null auto_increment, compania varchar(20) not null, flinventario int not null,
	codigo varchar(20) not null, descripcion varchar(120), costo double, unidadmedida varchar(10), existencia double, ubicacion varchar(50),
	PRIMARY KEY (fldinventario),
	FOREIGN KEY (compania, flinventario) REFERENCES Inventario (compania, flinventario),
	FOREIGN KEY (compania, codigo) REFERENCES Producto (compania, codigo)
	) ENGINE=InnoDB;
CREATE TABLE InventarioUbicacion (
	compania varchar(20) not null, flinventario int not null, ubicacion varchar(50) not null,
	PRIMARY KEY (compania, flinventario, ubicacion),
	FOREIGN KEY (compania, flinventario) REFERENCES Inventario (compania, flinventario)
	) ENGINE=InnoDB;


CREATE INDEX InventarioDetalleINDX1 on InventarioDetalle(compania, flinventario);
CREATE INDEX InventarioDetalleINDX2 on InventarioDetalle(compania, flinventario, codigo);

CREATE TABLE InventarioConteo (
	fldinventario int not null, compania varchar(20) not null, flinventario int not null,
	codigo varchar(20) not null, descripcion varchar(120), costo double, existencia double, existencia1 double, existencia2 double, existencia3 double,
	existenciac double, status varchar(2), terminal varchar(20), 
	PRIMARY KEY (fldinventario),
	FOREIGN KEY (compania, flinventario) REFERENCES Inventario (compania, flinventario),
	FOREIGN KEY (compania, codigo) REFERENCES Producto (compania, codigo)
	) ENGINE=InnoDB;

CREATE INDEX InventarioConteoINDX1 on InventarioConteo(compania, flinventario);
CREATE INDEX InventarioConteoINDX2 on InventarioConteo(compania, flinventario, codigo);

CREATE TABLE InventarioConteoUbicacion (
	flduinventario int not null auto_increment, compania varchar(20) not null, flinventario int not null, fldinventario int not null, 
	codigo varchar(30) not null, descripcion varchar(120) not null, costo double, existencia double, existencia1 double, existencia2 double, existencia3 double,
	existenciac double, ubicacion varchar(50) not null, 
	PRIMARY KEY (flduinventario),
	FOREIGN KEY (compania, flinventario) REFERENCES Inventario (compania, flinventario)
	) ENGINE=InnoDB;

CREATE INDEX InventarioConteoUbicacionINDX1 on InventarioConteoUbicacion(compania, flinventario);
CREATE INDEX InventarioConteoUbicacionINDX2 on InventarioConteoUbicacion(compania, flinventario, codigo, ubicacion);
CREATE INDEX InventarioConteoUbicacionINDX3 on InventarioConteoUbicacion(compania, flinventario, fldinventario);

CREATE TABLE InventarioCaptura (
	compania varchar(20) not null, flcapturainventario int not null, flinventario int not null,
	fecreacion datetime not null, status varchar(2) not null, femodificacion datetime, fetermino datetime, usuario varchar(30) not null,
	terminal varchar(20), fase varchar(3),
	PRIMARY KEY (compania, flcapturainventario),
	FOREIGN KEY (compania) REFERENCES Compania (compania)
	) ENGINE=InnoDB;

CREATE TABLE InventarioCapturaDetalle (
	fldcapturainventario int not null auto_increment, compania varchar(20) not null, flcapturainventario int not null, flinventario int not null,
	status varchar(2), codigo varchar(20) not null, descripcion varchar(120), ubicacion varchar(50) not null, cantidad double not null,
	PRIMARY KEY (fldcapturainventario),
	FOREIGN KEY (compania, flcapturainventario) REFERENCES InventarioCaptura (compania, flcapturainventario),
	FOREIGN KEY (compania, codigo) REFERENCES Producto (compania, codigo)
	) ENGINE=InnoDB;

CREATE INDEX InventarioCapturaDetalleINDX1 ON InventarioCapturaDetalle(compania, flcapturainventario);
CREATE INDEX InventarioCapturaDetalleINDX2 ON InventarioCapturaDetalle(compania, flcapturainventario, codigo);

--
--
--

CREATE TABLE Pais (pais varchar(10) not null, nombre varchar(80) not null,
	PRIMARY KEY (pais)
	) ENGINE=InnoDB;

CREATE TABLE EntidadFederativa (entidadfederativa varchar(10) not null, pais varchar(10) not null, nombre varchar(80) not null, 
	PRIMARY KEY (entidadfederativa)
	) ENGINE=InnoDB;

CREATE TABLE Poblacion (poblacion varchar(10) not null, entidadfederativa varchar(10) not null, pais varchar(10) not null, nombre varchar(80) not null, 
	PRIMARY KEY (poblacion)
	) ENGINE=InnoDB;

CREATE TABLE Colonia (colonia varchar(10) not null, poblacion varchar(10) not null, entidadfederativa varchar(10) not null, pais varchar(10) not null,
	nombre varchar(80) not null, codigopostal varchar(10) not null,
	PRIMARY KEY (colonia)
	) ENGINE=InnoDB;

CREATE TABLE Sepomex (d_codigo varchar(10), d_asenta varchar(80), d_tipo_asenta varchar(80), D_mnpio varchar(80), d_estado varchar(80), d_ciudad varchar(80),
	d_CP varchar(10), c_estado varchar(10), c_oficina varchar(10), c_CP varchar(10), c_tipo_asenta varchar(10), c_mnpio varchar(10), 
	id_asenta_cpcons varchar(10), d_zona varchar(10), c_cve_ciudad varchar(10)
	) ENGINE=InnoDB;

CREATE TABLE Perfil (perfil varchar(5) not null, descripcion varchar(80) not null,
	PRIMARY KEY (perfil)
	) ENGINE=InnoDB;

CREATE TABLE Permiso (permiso int not null, nombre varchar(80) not null,
	PRIMARY KEY (permiso)
	) ENGINE=InnoDB;

CREATE TABLE PermisoPerfil (permiso int not null, perfil varchar(5) not null,
	PRIMARY KEY (permiso, perfil)
	) ENGINE=InnoDB;

CREATE TABLE Usuario (usuario varchar(30) not null,
	password varchar(20) not null, perfil varchar(5) not null, estado varchar(2), nombre varchar(80) not null, email varchar(60) not null, 
	vendedor varchar(20), 
	PRIMARY KEY (usuario)
	) ENGINE=InnoDB;

CREATE TABLE InformacionUsuario (compania varchar(20) not null, usuario varchar(30) not null, password varchar(20), feultsincronizacion datetime,
	PRIMARY KEY(compania, usuario)
	) ENGINE=InnoDB;

CREATE TABLE Dispositivo (compania varchar(20) not null, usuario varchar(30) not null, serie varchar(30) not null, numero varchar(20), sim varchar(30), 
        imei varchar(30), version varchar(10), fecha datetime,
        PRIMARY KEY (compania, usuario, serie),
        FOREIGN KEY (compania) REFERENCES Compania (compania)
        ) ENGINE=InnoDB;

CREATE TABLE Parametro (compania varchar(20) not null, parametro varchar(30) not null, valor varchar(30), activo int, 
	PRIMARY KEY (compania, parametro)
	) ENGINE=InnoDB;

CREATE TABLE ParametroUsuario (compania varchar(20) not null, usuario varchar(30) not null, parametro varchar(30), valor varchar(30), activo int, 
	PRIMARY KEY (compania, usuario, parametro)
	) ENGINE=InnoDB;

CREATE TABLE SentenciaSQL (compania varchar(20) not null, usuario varchar(30) not null, orden int not null, sentencia varchar(512),
	PRIMARY KEY (compania, usuario, orden)
	) ENGINE=InnoDB;

CREATE TABLE VersionUsuario (compania varchar(20) not null, usuario varchar(20) not null, version varchar(20), fecha varchar(10),
	PRIMARY KEY (compania, usuario)
	) ENGINE=InnoDB;

CREATE TABLE VersionSQL (compania varchar(20) not null, version varchar(20) not null, orden int not null, sentencia varchar(512),
	PRIMARY KEY (compania, version, orden)
	) ENGINE=InnoDB;

