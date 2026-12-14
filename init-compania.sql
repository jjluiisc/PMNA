
set @compania = '01';
set @pais = '01';

truncate table Sepomex;
load data infile '/tmp/CPdescarga-utf8.txt' into table Sepomex fields terminated by '|';

--
--

truncate Colonia;
truncate Poblacion;
truncate EntidadFederativa;
truncate Pais;

truncate Direccion;

truncate Usuario;
truncate Perfil;
truncate Parametro;

--
--

insert into Compania values ('01', 'INDUSTRIAL QUEZADA S.A. DE C.V.', 'QUEZADA', '0000000001', 'IQU8203055Y3', '', 0, 0, 0);
insert into Compania values ('02', 'AUTO ESPECIALIDADES SA.', 'AUTOESPECIALIDADES', '0000000002', 'AES630903LY9', '', 0, 0, 0);
insert into Compania values ('03', 'ABASTECEDORA MEXICANA AUTOMOTRIZ SA', 'ABASTECEDORA', '0000000003', 'AMA6308277K9', '', 0, 0, 0);

insert into Direccion values ('0000000001', 'SAN ESTEBAN', '48', '1', '090020363', '09002', '09', '01', '02040');
insert into Direccion values ('0000000002', 'SAN ESTEBAN', '48', '1', '090020363', '09002', '09', '01', '02040');
insert into Direccion values ('0000000003', 'SAN ESTEBAN', '48', '1', '090020363', '09002', '09', '01', '02040');

insert into Pais values (@pais, 'MÉXICO');
insert into EntidadFederativa select c_estado, @pais, upper(d_estado) from Sepomex group by c_estado, d_estado;
insert into Poblacion select concat(c_estado, c_mnpio), c_estado, @pais, upper(D_mnpio) from Sepomex group by c_mnpio, c_estado, D_mnpio;
insert into Colonia select concat(c_estado, c_mnpio, id_asenta_cpcons), concat(c_estado, c_mnpio), c_estado, @pais, upper(d_asenta), d_codigo from Sepomex;

insert into Parametro values ('01','Version','0.0.1',1);
insert into Parametro values ('01','VersionFecha','2020-12-29',1);
insert into Parametro values ('02','Version','0.0.1',1);
insert into Parametro values ('02','VersionFecha','2020-12-29',1);
insert into Parametro values ('03','Version','0.0.1',1);
insert into Parametro values ('03','VersionFecha','2020-12-29',1);
insert into VersionUsuario values ('01','*','0.0.1','2020-12-28');
insert into VersionUsuario values ('02','*','0.0.1','2020-12-28');
insert into VersionUsuario values ('03','*','0.0.1','2020-12-28');

insert into Perfil values ('99', 'ADMINISTRADOR');
insert into Usuario values ('joelbecerram@gmail.com', 'mikasa110175', '99', 'A', 'Joel Becerra', 'joelbecerram@gmail.com', 'E2');

truncate table Permiso;

set @row_number = 0;

insert into Permiso values ((@row_number:=@row_number + 1), 'catalogoCompania');
insert into Permiso values ((@row_number:=@row_number + 1), 'catalogoDirecciones');
insert into Permiso values ((@row_number:=@row_number + 1), 'catalogoDireccionesCliente');
insert into Permiso values ((@row_number:=@row_number + 1), 'catalogoPermisos');
insert into Permiso values ((@row_number:=@row_number + 1), 'catalogoPerfiles');
insert into Permiso values ((@row_number:=@row_number + 1), 'catalogoUsuarios');
insert into Permiso values ((@row_number:=@row_number + 1), 'catalogoUbicaciones');
insert into Permiso values ((@row_number:=@row_number + 1), 'catalogoSurtidores');
insert into Permiso values ((@row_number:=@row_number + 1), 'catalogoVerificadores');
insert into Permiso values ((@row_number:=@row_number + 1), 'catalogoPromociones');
insert into Permiso values ((@row_number:=@row_number + 1), 'pedidos');
insert into Permiso values ((@row_number:=@row_number + 1), 'pedidosCaptura');
insert into Permiso values ((@row_number:=@row_number + 1), 'pedidosDetenidosPrecio');
insert into Permiso values ((@row_number:=@row_number + 1), 'pedidosDetenidosCredito');
insert into Permiso values ((@row_number:=@row_number + 1), 'pedidosAutorizarPrecio');
insert into Permiso values ((@row_number:=@row_number + 1), 'pedidosAutorizarCredito');
insert into Permiso values ((@row_number:=@row_number + 1), 'pedidosCancelar');
insert into Permiso values ((@row_number:=@row_number + 1), 'pedidosRegresar');
insert into Permiso values ((@row_number:=@row_number + 1), 'reportePedidos');
insert into Permiso values ((@row_number:=@row_number + 1), 'capturaObservacionesPedido');
insert into Permiso values ((@row_number:=@row_number + 1), 'reportesAlmacen');
insert into Permiso values ((@row_number:=@row_number + 1), 'subePedidos');
insert into Permiso values ((@row_number:=@row_number + 1), 'asignaSurtido');
insert into Permiso values ((@row_number:=@row_number + 1), 'ordenesSurtido');
insert into Permiso values ((@row_number:=@row_number + 1), 'ordenesSurtidoCancelar');
insert into Permiso values ((@row_number:=@row_number + 1), 'asignaVerificacion');
insert into Permiso values ((@row_number:=@row_number + 1), 'contenedoresSurtido');
insert into Permiso values ((@row_number:=@row_number + 1), 'contenedoresSurtidoCancelar');
insert into Permiso values ((@row_number:=@row_number + 1), 'contenedoresSurtidoTerminados');
insert into Permiso values ((@row_number:=@row_number + 1), 'verificaContenedorSurtido');
insert into Permiso values ((@row_number:=@row_number + 1), 'capturaInventario');
insert into Permiso values ((@row_number:=@row_number + 1), 'capturaCapturaInventario');
insert into Permiso values ((@row_number:=@row_number + 1), 'analisisInventarios');
insert into Permiso values ((@row_number:=@row_number + 1), 'generarFacturas');

truncate table PermisoPerfil;

insert into PermisoPerfil
select permiso, '99' from Permiso;

