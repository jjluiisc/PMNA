function buscarCuentaPorPagarPagos(texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.CuentaPorCobrarPagosDAO",
        where: "compania = '"+usuario.compania+"' AND cliente = '"+texto+"' AND uuid IS NULL",
        order: "fecreacion DESC",
        height: 370,
        title: "Cuenta por Pagar Pagos",
        datafields: [
            {name: "compania", type: "string"},
            {name: "cliente", type: "string"},
            {name: "idpagos", type: "int"},
            {name: "fecreacion", type: "string"},
            {name: "usuario", type: "string"},
            {name: "formapago", type: "string"},
            {name: "fepago", type: "string"},
            {name: "pago", type: "number"},
            {name: "numoperacion", type: "string"},
            {name: "rfcemisor", type: "string"},
            {name: "nombanco", type: "string"},
            {name: "ctaordenante", type: "string"},
            {name: "uuid", type: "string"}
        ],
        columns: [
            {text: "Fe.Pago", datafield: "fepago", width: "15%"},
            {text: "Pago", datafield: "pago", cellsalign: "right", cellsformat: "c2", width: "12%"},
            {text: "F.Pago", datafield: "formapago", width: "5%"},
            {text: "Operacion", datafield: "numoperacion", width: "20%"},
            {text: "Emisor", datafield: "rfcemisor", width: "20%"},
            {text: "Banco", datafield: "nombanco", width: "15%"},
            {text: "UUID", datafield: "uuid", width: "13%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaCompras(texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.CompraDAO",
        where: "compania = '"+usuario.compania+"' AND "+texto,
        order: "femodificacion DESC",
        height: 370,
        title: "Compras",
        datafields: [
            {name: "compania", type: "string"},
            {name: "flcompra", type: "int"},
            {name: "flrecepcion", type: "int"},
            {name: "proveedor", type: "string"},
            {name: "fecreacion", type: "string"},
            {name: "status", type: "string"},
            {name: "femodificacion", type: "string"},
            {name: "usuario", type: "string"},
            {name: "compradas", type: "number"},
            {name: "recibidas", type: "number"}
        ],
        columns: [
            {text: "Compra", datafield: "flcompra", width: "10%"},
            {text: "Status", datafield: "status", width: "8%"},
            {text: "Proveedor", datafield: "proveedor", width: "10%"},
            {text: "Fe.Modificaci&oacute;n", datafield: "femodificacion", width: "25%"},
            {text: "Usuario", datafield: "usuario", width: "15%"},
            {text: "Compradas", datafield: "compradas", width: "16%"},
            {text: "Recibidas", datafield: "recibidas", width: "16%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaRecepciones(texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.RecepcionDAO",
        where: "compania = '"+usuario.compania+"' AND "+texto,
        order: "femodificacion DESC",
        height: 370,
        title: "Recepciones",
        datafields: [
            {name: "compania", type: "string"},
            {name: "flcompra", type: "int"},
            {name: "flrecepcion", type: "int"},
            {name: "proveedor", type: "string"},
            {name: "fecreacion", type: "string"},
            {name: "status", type: "string"},
            {name: "femodificacion", type: "string"},
            {name: "usuario", type: "string"},
            {name: "referencia", type: "string"},
            {name: "almacen", type: "int"},
        ],
        columns: [
            {text: "Recepcion", datafield: "flrecepcion", width: "20%"},
            {text: "Status", datafield: "status", width: "15%"},
            {text: "Proveedor", datafield: "proveedor", width: "10%"},
            {text: "Fe.Modificaci&oacute;n", datafield: "femodificacion", width: "25%"},
            {text: "Usuario", datafield: "usuario", width: "30%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaPagos(texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.PagoDAO",
        where: "compania = '"+usuario.compania+"' AND (descripcion LIKE '%"+texto+"%' OR pago LIKE '%"+texto+"%')",
        order: "descripcion",
        height: 370,
        title: "Pago",
        datafields: [
            {name: "compania", type: "string"},
            {name: "pago", type: "string"},
            {name: "descripcion", type: "string"},
            {name: "puntos", type: "string"},
            {name: "credito", type: "string"},
            {name: "imagen", type: "string"}
        ],
        columns: [
            {text: "Pago", datafield: "pago", width: "40%"},
            {text: "Descripci&oacute;n", datafield: "descripcion", width: "60%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaContenedoresPendientes(compania, equipo, onComplete, onError) {
    var parametros = {
        coleccion: "mx.com.quezada.web.collection.surtido.ContenedoresSurtidoCollection",
        chooseone: true,
        where: "cs.compania = '"+compania+"' AND cs.equipo = '"+equipo+"' AND cs.status = 'PE' ",
        height: 370,
        title: "Contenedores Surtido",
        datafields: [
            {name: "compania", type: "string"},
            {name: "flcontenedor", type: "int"},
            {name: "flpedido", type: "int"},
            {name: "florden", type: "int"},
            {name: "referencia", type: "string"},
            {name: "status", type: "string"},
            {name: "fechastatus", type: "date"},
            {name: "usuario", type: "string"},
            {name: "fecha", type: "date"},
            {name: "tiempo", type: "number"},
            {name: "equipo", type: "string"},
            {name: "verificador", type: "string"},
            {name: "fechainicio", type: "date"},
            {name: "fechatermino", type: "date"},
            {name: "documento", type: "string"},
            {name: "cliente", type: "string"},
            {name: "nombrecliente", type: "string"},
            {name: "fecreacion", type: "date"},
            {name: "femodificacion", type: "date"},
            {name: "surtidas", type: "number"},
            {name: "total", type: "number"},
            {name: "verificadas", type: "number"}
        ],
        columns: [
            {text: "Contenedor", datafield: "flcontenedor", width: "5%"},
            {text: "Pedido", datafield: "flpedido", width: "10%"},
            {text: "Cliente", datafield: "nombrecliente", width: "55%"},
            {text: "Referencia", datafield: "referencia", width: "10%"},
            {text: "Creacion", datafield: "fecha", width: "20%", cellsformat: "d/M/yyyy HH:mm:ss"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaProductos(compania, texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.ProductoDAO",
        chooseone: false,
        where: "compania = '"+compania+"' AND (descripcion LIKE '%"+texto+"%' OR codigo LIKE '%"+texto+"%' OR clavealterna LIKE '%"+texto+"%') AND clasificacion = 'V'",
        order: "descripcion",
        height: 370,
        title: "Productos",
        datafields: [
            {name: "compania", type: "string"},
            {name: "codigo", type: "string"},
            {name: "clavealterna", type: "string"},
            {name: "descripcion", type: "string"},
            {name: "linea", type: "string"},
            {name: "unidadmedida", type: "string"},
            {name: "unidadesempaque", type: "number"},
            {name: "existencia", type: "number"},
            {name: "costopromedio", type: "number"},
            {name: "ultimocosto", type: "number"},
            {name: "status", type: "number"},
            {name: "modificacion", type: "string"},
            {name: "idproducto", type: "number"}
        ],
        columns: [
            {text: "Codigo", datafield: "codigo", width: "30%"},
            {text: "Descripcion", datafield: "descripcion", width: "70%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaProducto(compania, texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.ProductoDAO",
        chooseone: false,
        where: "compania = '"+compania+"' AND codigo LIKE '%"+texto+"%' OR clavealterna LIKE '%"+texto+"%'",
        order: "codigo",
        height: 370,
        title: "Productos",
        datafields: [
            {name: "compania", type: "string"},
            {name: "codigo", type: "string"},
            {name: "descripcion", type: "string"},
            {name: "descripcioncorta", type: "string"},
            {name: "clavealterna", type: "string"},
            {name: "clavealternados", type: "string"},
            {name: "clavelinea", type: "string"},
            {name: "unidadmedida", type: "string"},
            {name: "unidadventa", type: "number"},
            {name: "status", type: "string"},
            {name: "ubicacionpricipal", type: "string"},
            {name: "peso", type: "number"},
            {name: "volumen", type: "number"},
            {name: "existencia", type: "number"},
            {name: "costopromedio", type: "number"},
            {name: "ultimocosto", type: "number"},
            {name: "tipoproducto", type: "string"},
            {name: "iva", type: "number"},
            {name: "ieps", type: "number"},
            {name: "claveunidadsat", type: "string"},
            {name: "claveproductoservicio", type: "string"},
            {name: "materialpeligroso", type: "string"},
            {name: "clavematerialpeligroso", type: "string"},
            {name: "embalaje", type: "string"},
            {name: "descrpcionembalaje", type: "string"},
            {name: "modificacion", type: "string"},
            {name: "fechaalta", type: "string"},
            {name: "minimo", type: "number"},
            {name: "maximo", type: "number"},
            {name: "marca", type: "string"},
            {name: "idproducto", type: "number"}
        ],
        columns: [
            {text: "Codigo", datafield: "codigo", width: "15%"},
            {text: "Clave Alterna", datafield: "clavealterna", width: "15%"},
            {text: "Descripcion", datafield: "descripcion", width: "70%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaLineas(compania, texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.LineaDAO",
        chooseone: false,
        where: "compania = '"+compania+"' AND (descripcion LIKE '%"+texto+"%' OR linea LIKE '%"+texto+"%')",
        order: "descripcion",
        height: 370,
        title: "Lineas",
        datafields: [
            {name: "compania", type: "string"},
            {name: "linea", type: "string"},
            {name: "descripcion", type: "string"}
        ],
        columns: [
            {text: "Linea", datafield: "linea", width: "30%"},
            {text: "Descripcion", datafield: "descripcion", width: "70%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaAlmacenes(compania, texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.AlmacenDAO",
        chooseone: false,
        where: "compania = '"+compania+"' AND (almacen LIKE '%"+texto+"%' OR descripcion LIKE '%"+texto+"%')",
        order: "descripcion",
        height: 370,
        title: "Almacenes",
        datafields: [
            {name: "compania", type: "string"},
            {name: "almacen", type: "number"},
            {name: "status", type: "string"},
            {name: "descripcion", type: "string"},
            {name: "encargado", type: "string"},
            {name: "modificacion", type: "string"},
            {name: "idalmacen", type: "number"}
        ],
        columns: [
            {text: "Almacen", datafield: "almacen", width: "30%"},
            {text: "Descripcion", datafield: "descripcion", width: "70%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaVendedores(compania, texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.VendedorDAO",
        chooseone: false,
        where: "compania = '"+compania+"' AND (nombre LIKE '%"+texto+"%' OR vendedor LIKE '%"+texto+"%')",
        order: "nombre",
        height: 370,
        title: "Vendedores",
        datafields: [
            {name: "compania", type: "string"},
            {name: "vendedor", type: "string"},
            {name: "nombre", type: "string"},
            {name: "idvendedor", type: "number"}
        ],
        columns: [
            {text: "Vendedor", datafield: "vendedor", width: "30%"},
            {text: "Nombre", datafield: "nombre", width: "70%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaLineas(compania, texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.LineaDAO",
        chooseone: false,
        where: "compania = '"+compania+"' AND (descripcion LIKE '%"+texto+"%' OR linea LIKE '%"+texto+"%')",
        order: "descripcion",
        height: 370,
        title: "Lineas",
        datafields: [
            {name: "compania", type: "string"},
            {name: "linea", type: "string"},
            {name: "descripcion", type: "string"},
            {name: "idlinea", type: "number"}
        ],
        columns: [
            {text: "Linea", datafield: "linea", width: "30%"},
            {text: "Descripcion", datafield: "descripcion", width: "70%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaEmpleados(texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.EmpledoDAO",
        chooseone: false,
        where: "numero LIKE '%"+texto+"%' OR nombre LIKE '%"+texto+"%' OR puesto LIKE '%"+texto+"%' ",
        order: "numero",
        height: 370,
        title: "Empleados",
        datafields: [
            {name: "numero", type: "string"},
            {name: "altaimss", type: "date"},
            {name: "estado", type: "string"},
            {name: "planta", type: "string"},
            {name: "estado", type: "string"},
            {name: "turno", type: "string"},
            {name: "area", type: "string"},
            {name: "nombre", type: "string"},
            {name: "puesto", type: "string"},
            {name: "tipopuesto", type: "string"},
            {name: "prestamomonto", type: "string"},
            {name: "prestamofaltante", type: "string"},
            {name: "curp", type: "string"},
            {name: "rfc", type: "string"},
            {name: "fechanacimiento", type: "date"},
            {name: "nss", type: "string"},
            {name: "domicilio", type: "string"},
            {name: "ultimogradoestudios", type: "string"},
            {name: "titulo", type: "string"},
            {name: "cedula", type: "string"},
            {name: "cartillamilitar", type: "string"},
            {name: "constanciaantecedentes", type: "string"},
            {name: "licenciamanejo", type: "string"},
            {name: "licenciaportacion", type: "string"},
            {name: "pertenecelicenciaempresa", type: "string"},
            {name: "tipolicenciaempresa", type: "string"},
            {name: "retenciones", type: "string"},
            {name: "certificadomedico", type: "string"},
            {name: "tiposangre", type: "string"},
            {name: "banco", type: "string"},
            {name: "cuenta", type: "string"},
            {name: "claveinterbancaria", type: "string"},
            {name: "correo", type: "string"},
            {name: "alergias", type: "string"},
            {name: "enfermedades", type: "string"},
            {name: "contactoemergencia", type: "string"},
            {name: "nombrecontactoemergencia", type: "string"},
            {name: "parentescoprimercontacto", type: "string"},
            {name: "segundocontactoemergencia", type: "string"},
            {name: "nombresegundocontactoemergencia", type: "string"},
            {name: "parentescosegundocontacto", type: "string"},
            {name: "expediente", type: "string"}
        ],
        columns: [
            {text: "Numero", datafield: "numero", width: "30%"},
            {text: "Nombre", datafield: "nombre", width: "70%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaMotivos(compania, texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.MotivoAjusteDAO",
        chooseone: false,
        where: "compania = '"+compania+"' AND (descripcion LIKE '%"+texto+"%' OR motivo LIKE '%"+texto+"%')",
        order: "descripcion",
        height: 370,
        title: "Motivos",
        datafields: [
            {name: "compania", type: "string"},
            {name: "motivo", type: "string"},
            {name: "descripcion", type: "string"},
            {name: "idmotivo", type: "number"}
        ],
        columns: [
            {text: "Motivo", datafield: "motivo", width: "30%"},
            {text: "Descripcion", datafield: "descripcion", width: "70%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaClaveProductoServicios(texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.ClaveProductoServicioDAO",
        chooseone: false,
        where: " (nombre LIKE '%"+texto+"%' OR claveproductoservicio LIKE '%"+texto+"%')",
        order: "claveproductoservicio",
        height: 370,
        title: "Producto Servicio",
        datafields: [
            {name: "claveproductoservicio", type: "string"},
            {name: "nombre", type: "string"}
        ],
        columns: [
            {text: "Clave", datafield: "claveproductoservicio", width: "30%"},
            {text: "Nombre", datafield: "nombre", width: "70%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaClaveUnidadSat(texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.ClaveUnidadSatDAO",
        chooseone: false,
        where: " (nombre LIKE '%"+texto+"%' OR claveunidadsat LIKE '%"+texto+"%')",
        order: "claveunidadsat",
        height: 370,
        title: "Unidad",
        datafields: [
            {name: "claveunidadsat", type: "string"},
            {name: "nombre", type: "string"}
        ],
        columns: [
            {text: "Clave", datafield: "claveunidadsat", width: "30%"},
            {text: "Nombre", datafield: "nombre", width: "70%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaMultialmacenes(compania, texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.MultialmacenDAO",
        chooseone: false,
        where: "compania = '"+compania+"' AND (codigo LIKE '%"+texto+"%' OR descripcion LIKE '%"+texto+"%')",
        order: "descripcion",
        height: 370,
        title: "Multialmacenes",
        datafields: [
            {name: "compania", type: "string"},
            {name: "codigo", type: "string"},
            {name: "descripcion", type: "string"},
            {name: "almacen", type: "number"},
            {name: "status", type: "string"},
            {name: "ubicacion", type: "string"},
            {name: "existencia", type: "number"}
        ],
        columns: [
            {text: "Codigo", datafield: "codigo", width: "20%"},
            {text: "Descripcion", datafield: "descripcion", width: "70%"},
            {text: "Almacen", datafield: "almacen", width: "10%"},
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaClientes(compania, texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.ClienteDAO",
        chooseone: false,
        where: "compania = '"+compania+"' AND (cliente LIKE '%"+texto+"%' OR nombre LIKE '%"+texto+"%' OR rfc LIKE '%"+texto+"%')",
        order: "nombre",
        height: 370,
        title: "Clientes",
        datafields: [
            {name: "compania", type: "string"},
            {name: "cliente", type: "string"},
            {name: "status", type: "string"},
            {name: "nombre", type: "string"},
            {name: "rfc", type: "string"},
            {name: "direccion", type: "string"},
            {name: "telefono", type: "string"},
            {name: "email", type: "string"},
            {name: "credito", type: "string"},
            {name: "plazo", type: "int"},
            {name: "regimenfiscal", type: "string"},
            {name: "limitecredito", type: "number"},
            {name: "saldo", type: "number"},
            {name: "prdescuento", type: "number"},
            {name: "vendedor", type: "string"},
            {name: "listaprecio", type: "int"},
            {name: "clavepais", type: "string"},
            {name: "metododepago", type: "string"},
            {name: "formadepago", type: "string"},
            {name: "usocfdi", type: "string"},
            {name: "ventasacumuladas", type: "number"},
            {name: "modificacion", type: "string"},
            {name: "idcliente", type: "number"}
        ],
        columns: [
            {text: "Cliente", datafield: "cliente", width: "20%"},
            {text: "Nombre", datafield: "nombre", width: "65%"},
            {text: "RFC", datafield: "rfc", width: "15%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaProveedores(texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.ProveedorDAO",
        where: "compania = '"+usuario.compania+"' AND (razonsocial LIKE '%"+texto+"%' OR proveedor LIKE '%"+texto+"%')",
        order: "razonsocial",
        height: 370,
        title: "Proveedor",
        datafields: [
            {name: "compania", type: "string"},
            {name: "proveedor", type: "string"},
            {name: "razonsocial", type: "string"},
            {name: "rfc", type: "string"},           
            
            {name: "calle", type: "string"},
            {name: "interior", type: "string"},
            {name: "exterior", type: "string"},
            {name: "colonia", type: "string"},
            {name: "localidad", type: "string"},
            {name: "poblacion", type: "string"},
            {name: "entidadfederativa", type: "string"},
            {name: "pais", type: "string"},
            {name: "codigopostal", type: "string"},
            {name: "telefono", type: "string"},
            {name: "email", type: "string"},
            {name: "credito", type: "string"},
            {name: "diasplazo", type: "number"},
            {name: "saldo", type: "number"},
            {name: "limitecredito", type: "number"},
            {name: "idproveedor", type: "number"}            
        ],
        columns: [
            {text: "Proveedor", datafield: "proveedor", width: "40%"},
            {text: "Raz&oacute;n Social", datafield: "razonsocial", width: "60%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaPerfiles(texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.PerfilDAO",
        chooseone: false,
        where: "(descripcion LIKE '%"+texto+"%' OR perfil LIKE '%"+texto+"%')",
        order: "descripcion",
        height: 370,
        title: "Perfiles",
        datafields: [
            {name: "perfil", type: "string"},
            {name: "descripcion", type: "string"}
        ],
        columns: [
            {text: "Perfil", datafield: "perfil", width: "30%"},
            {text: "Nombre", datafield: "descripcion", width: "70%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaUsuarios(compania, texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.UsuarioDAO",
        chooseone: false,
        where: "compania = '"+compania+"' AND (nombre LIKE '%"+texto+"%' OR usuario LIKE '%"+texto+"%')",
        order: "nombre",
        height: 370,
        title: "Usuarios",
        datafields: [
            {name: "compania", type: "string"},
            {name: "usuario", type: "string"},
            {name: "password", type: "string"},
            {name: "perfil", type: "string"},
            {name: "estado", type: "string"},
            {name: "nombre", type: "string"},
            {name: "email", type: "string"},
            {name: "vendedor", type: "string"}
        ],
        columns: [
            {text: "Usuario", datafield: "usuario", width: "30%"},
            {text: "Nombre", datafield: "nombre", width: "60%"},
            {text: "Perfil", datafield: "perfil", width: "10%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaUbicaciones(compania, texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.UbicacionDAO",
        chooseone: false,
        where: "compania = '"+compania+"' AND (descripcion LIKE '%"+texto+"%' OR ubicacion LIKE '%"+texto+"%')",
        order: "ubicacion",
        height: 370,
        title: "Ubicaciones",
        datafields: [
            {name: "compania", type: "string"},
            {name: "ubicacion", type: "string"},
            {name: "descripcion", type: "string"}
        ],
        columns: [
            {text: "Ubicacion", datafield: "ubicacion", width: "30%"},
            {text: "Descripcion", datafield: "descripcion", width: "70%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaSurtidores(compania, texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.SurtidorDAO",
        chooseone: false,
        where: "compania = '"+compania+"' AND (nombre LIKE '%"+texto+"%' OR surtidor LIKE '%"+texto+"%')",
        order: "surtidor",
        height: 370,
        title: "Mecanicos",
        datafields: [
            {name: "compania", type: "string"},
            {name: "surtidor", type: "string"},
            {name: "password", type: "string"},
            {name: "almacen", type: "string"},
            {name: "estado", type: "string"},
            {name: "nombre", type: "string"}
        ],
        columns: [
            {text: "Mecanico", datafield: "surtidor", width: "30%"},
            {text: "Almacen", datafield: "almacen", width: "30%"},
            {text: "Nombre", datafield: "nombre", width: "40%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaCamionetas(compania, texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.CamionetaDAO",
        chooseone: false,
        where: "compania = '"+compania+"' AND (camioneta LIKE '%"+texto+"%' OR modelo LIKE '%"+texto+"%')",
        order: "camioneta",
        height: 370,
        title: "Camionetas",
        datafields: [
            {name: "compania", type: "string"},
            {name: "camioneta", type: "string"},
            {name: "placa", type: "string"},
            {name: "almacen", type: "string"},
            {name: "modelo", type: "string"},
            {name: "anio", type: "string"},
            {name: "estado", type: "string"},
            {name: "idcamioneta", type: "number"}
        ],
        columns: [
            {text: "Camioneta", datafield: "camioneta", width: "30%"},
            {text: "Placas", datafield: "placa", width: "30%"},
            {text: "Almacen", datafield: "almacen", width: "40%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaVerificadores(compania, texto, onComplete, onError) {
    var parametros = {
        registro: "mx.com.quezada.web.dao.entity.VerificadorDAO",
        chooseone: false,
        where: "compania = '"+compania+"' AND (nombre LIKE '%"+texto+"%' OR verificador LIKE '%"+texto+"%')",
        order: "verificador",
        height: 370,
        title: "Verificadores",
        datafields: [
            {name: "compania", type: "string"},
            {name: "verificador", type: "string"},
            {name: "password", type: "string"},
            {name: "equipo", type: "string"},
            {name: "estado", type: "string"},
            {name: "nombre", type: "string"}
        ],
        columns: [
            {text: "Verificador", datafield: "verificador", width: "30%"},
            {text: "Equipo", datafield: "equipo", width: "30%"},
            {text: "Nombre", datafield: "nombre", width: "40%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaDirecciones(texto, onComplete, onError) {
    var parametros = {
        coleccion: "mx.com.quezada.web.collection.ClienteDireccionesCollection",
        chooseone: false,
        where: texto,
        order: "calle",
        height: 370,
        title: "Direcciones",
        datafields: [
            {name: "direccion", type: "string"},
            {name: "calle", type: "string"},
            {name: "noexterior", type: "string"},
            {name: "nointerior", type: "string"},
            {name: "colonia", type: "string"},
            {name: "dscolonia", type: "string"},
            {name: "poblacion", type: "string"},
            {name: "dspoblacion", type: "string"},
            {name: "entidadfederativa", type: "string"},
            {name: "dsentidadfederativa", type: "string"},
            {name: "pais", type: "string"},
            {name: "dspais", type: "string"},
            {name: "codigopostal", type: "string"}
        ],
        columns: [
            {text: "Calle", datafield: "calle", width: "20%"},
            {text: "No.Ext.", datafield: "noexterior", width: "5%"},
            {text: "No.Int.", datafield: "nointerior", width: "5%"},
            {text: "Colonia", datafield: "dscolonia", width: "20%"},
            {text: "Poblacion", datafield: "dspoblacion", width: "20%"},
            {text: "Entidad Federativa", datafield: "dsentidadfederativa", width: "20%"},
            {text: "C.P.", datafield: "codigopostal", width: "10%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedaColonias(texto, onComplete, onError) {
    var parametros = {
        coleccion: "mx.com.quezada.web.collection.ColoniasCollection",
        chooseone: false,
        where: "(c.nombre LIKE '%"+texto+"%' OR c.codigopostal LIKE '%"+texto+"%')",
        order: "nombre",
        height: 370,
        title: "Colonias",
        datafields: [
            {name: "colonia", type: "string"},
            {name: "dscolonia", type: "string"},
            {name: "poblacion", type: "string"},
            {name: "dspoblacion", type: "string"},
            {name: "entidadfederativa", type: "string"},
            {name: "dsentidadfederativa", type: "string"},
            {name: "pais", type: "string"},
            {name: "dspais", type: "string"},
            {name: "nombre", type: "string"},
            {name: "codigopostal", type: "string"}
        ],
        columns: [
            {text: "Colonia", datafield: "dscolonia", width: "40%"},
            {text: "Poblacion", datafield: "dspoblacion", width: "30%"},
            {text: "Entidad Federativa", datafield: "dsentidadfederativa", width: "20%"},
            {text: "C.P.", datafield: "codigopostal", width: "10%"}
        ]
    };

    busquedas(parametros, onComplete, onError);
}

function busquedas(parametros, onComplete, onError, onCancelar) {
    var onFailII = function(err) {
        error("Error al obtener la lista de registros ["+parametros.registro+";"+parametros.where+"].<br><br><b>("+
            err.status+") "+err.statusText+"</b>");
    };
    var onErrorII = function(response) {
        if (onError) {
            onError(response);
        } else {
            notify_error(response.mensaje);
        }
    };
    var onCompleteII = function(response) {

        if (parametros.chooseone===false
                &&response.length===1) {
            var selectedRowData = response[0];

            if (onComplete)
                onComplete(selectedRowData);

            return;
        }

        var selectedRowData;

        var aceptar = function() {
            var $grid = $("#grid_search");
            var selectedrowindex = $grid.jqxGrid("getselectedrowindex");
            if (selectedrowindex===-1) {
                notify_error("Debe de seleccionar un registro.", $notify);
                return;
            }

            selectedRowData = $grid.jqxGrid("getrowdata", selectedrowindex);
            $grid.jqxGrid("clearselection");
            $grid.jqxGrid({handlekeyboardnavigation: null});

            $modalDialogBusquedas.modal("hide");
        };

        var source = {
            localdata: response,
            datafields: parametros.datafields,
            datatype: "array"
        };
        var dataAdapter = new $.jqx.dataAdapter(source);
        var $grid = $("<div id=\"grid_search\"></div>");
        $grid.jqxGrid({
            width: "100%",
            height: parametros.height - 120,
            altrows: true,
            sortable: true,
            source: dataAdapter,
            columns: parametros.columns,
            ready: function() {
                $grid.jqxGrid("clearselection");
                $grid.jqxGrid("focus");
            },
            handlekeyboardnavigation: function(event) {
                var key = event.charCode ? event.charCode :
                    event.keyCode ? event.keyCode : 0;
                if (key===13) {
                    aceptar();
                    return true;
                }
                return false;
            }
        });

        var $buttonAceptar = $("<button type=\"button\" class=\"btn btn-outline-success\">Aceptar</button>");
        $buttonAceptar.click(function() {
            aceptar();
        });
        var $buttonCancelar = $("<button type=\"button\" class=\"btn btn-outline-secondary\">Cancelar</button>");
        $buttonCancelar.click(function() {
            notify_info("Listo.");
            selectedRowData = null;
            $modalDialogBusquedas.modal("hide");
        });

        var $content = $("<hr><div class=\"space\"></div><div id=\"busquedas-notificacion\">Listo.</div>");

        $("#modalDialogBusquedasLabel").html(parametros.title);
        $("#modalDialogBusquedasDocument").addClass("modal-lg");
        $("#modalDialogBusquedasHeader").removeClass();
        $("#modalDialogBusquedasHeader").addClass("modal-header bg-info text-white");
        $("#modalDialogBusquedasBody").empty();
        $("#modalDialogBusquedasBody").append($grid);
        $("#modalDialogBusquedasBody").append($content);
        $("#modalDialogBusquedasFooter").empty();
        $("#modalDialogBusquedasFooter").append($buttonCancelar);
        $("#modalDialogBusquedasFooter").append($buttonAceptar);

        var $notify = $("#busquedas-notificacion");
        notify_info("Listo.", $notify);

        if (response.length===0)
            notify_warning("No se encontro ning&uacute;n registro.", $notify);

        $modalDialogBusquedas.unbind("shown.bs.modal");
        $modalDialogBusquedas.on("shown.bs.modal", function() {
            $modalDialogBusquedas.focus();
        });
        $modalDialogBusquedas.unbind("hidden.bs.modal");
        $modalDialogBusquedas.on("hidden.bs.modal", function() {
            if (selectedRowData) {
                if (onComplete)
                    onComplete(selectedRowData);
            } else {
                if (onCancelar)
                    onCancelar();
            }
        });

        $modalDialogBusquedas.modal({
            backdrop: "static"
        });
    };

    notify_secondary("Obteniendo registros ...");
    if (parametros.coleccion)
        coleccion(parametros.coleccion, parametros.where, onCompleteII, onErrorII, onFailII);
    else
        lista(parametros.registro, parametros.where, parametros.order, onCompleteII, onErrorII, onFailII);
}

function buscarCompania(compania, onComplete, onAceptar) {
    var onAceptarII = function() {
        if (onAceptar)
            onAceptar();
    };
    var onFailII = function(err) {
        var mensaje = "Error al buscar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(mensaje);
    };
    var onErrorII = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            precaucion(response.mensaje, onAceptarII);
            notify_warning(response.mensaje);
        } else {
            error(response.exception, onAceptarII);
            notify_error(response.exception);
        }
    };
    var onCompleteII = function(response) {
        if (onComplete)
            onComplete(response);
    };
    notify_secondary("Buscando el registro ...");
    registro("mx.com.quezada.web.dao.entity.CompaniaDAO", compania,
        onCompleteII, onErrorII, onFailII);
}

function buscarConfiguracion(compania, onComplete, onAceptar) {
    var onAceptarII = function() {
        if (onAceptar)
            onAceptar();
    };
    var onFailII = function(err) {
        var mensaje = "Error al buscar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(mensaje);
    };
    var onErrorII = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            warning(response.mensaje, onAceptarII);
        } else {
            error(response.exception, onAceptarII);
        }
    };
    var onCompleteII = function(response) {
        if (onComplete)
            onComplete(response);
    };
    var data = {
        id: "Configuracion",
        compania: compania
    };

    mvc(data, onCompleteII, onFailII, onErrorII);
}

function buscarPaquete(idpaquete, onComplete, onAceptar) {
    var onAceptarII = function() {
        if (onAceptar)
            onAceptar();
    };
    var onFailII = function(err) {
        var mensaje = "Error al buscar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(mensaje);
    };
    var onErrorII = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            precaucion(response.mensaje, onAceptarII);
            notify_warning(response.mensaje);
        } else {
            error(response.exception, onAceptarII);
            notify_error(response.exception);
        }
    };
    var onCompleteII = function(response) {
        if (onComplete)
            onComplete(response);
    };
    notify_secondary("Buscando el registro ...");
    registro("mx.com.quezada.web.dao.entity.PaqueteDAO", idpaquete,
        onCompleteII, onErrorII, onFailII);
}

function buscarUsuario(_usuario, onComplete, onAceptar) {
    var onAceptarII = function() {
        if (onAceptar)
            onAceptar();
    };
    var onFailII = function(err) {
        var mensaje = "Error al buscar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(mensaje);
    };
    var onErrorII = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            precaucion(response.mensaje, onAceptarII);
            notify_warning(response.mensaje);
        } else {
            error(response.exception, onAceptarII);
            notify_error(response.exception);
        }
    };
    var onCompleteII = function(response) {
        if (onComplete)
            onComplete(response);
    };
    notify_secondary("Buscando el registro ...");
    registro("mx.com.quezada.web.dao.entity.UsuarioDAO", _usuario,
        onCompleteII, onErrorII, onFailII);
}

function buscarCliente(cliente, onComplete, onAceptar) {
    var onAceptarII = function() {
        if (onAceptar)
            onAceptar();
    };
    var onFailII = function(err) {
        var mensaje = "Error al buscar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(mensaje);
    };
    var onErrorII = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            precaucion(response.mensaje, onAceptarII);
            notify_warning(response.mensaje);
        } else {
            error(response.exception, onAceptarII);
            notify_error(response.exception);
        }
    };
    var onCompleteII = function(response) {
        if (onComplete)
            onComplete(response);
    };
    notify_secondary("Buscando el registro ...");
    registro("mx.com.quezada.web.dao.entity.ClienteDAO", usuario.compania+"|"+cliente,
        onCompleteII, onErrorII, onFailII);
}

function buscarVendedor(vendedor, onComplete, onAceptar) {
    var onAceptarII = function() {
        if (onAceptar)
            onAceptar();
    };
    var onFailII = function(err) {
        var mensaje = "Error al buscar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(mensaje);
    };
    var onErrorII = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            precaucion(response.mensaje, onAceptarII);
            notify_warning(response.mensaje);
        } else {
            error(response.exception, onAceptarII);
            notify_error(response.exception);
        }
    };
    var onCompleteII = function(response) {
        if (onComplete)
            onComplete(response);
    };
    notify_secondary("Buscando el registro ...");
    registro("mx.com.quezada.web.dao.entity.VendedorDAO", usuario.compania+"|"+vendedor,
        onCompleteII, onErrorII, onFailII);
}

function buscarAlmacenOrigen(numalmacenorigen, onComplete, onAceptar) {
    var onAceptarII = function() {
        if (onAceptar)
            onAceptar();
    };
    var onFailII = function(err) {
        var mensaje = "Error al buscar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(mensaje);
    };
    var onErrorII = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            precaucion(response.mensaje, onAceptarII);
            notify_warning(response.mensaje);
        } else {
            error(response.exception, onAceptarII);
            notify_error(response.exception);
        }
    };
    var onCompleteII = function(response) {
        if (onComplete)
            onComplete(response);
    };
    notify_secondary("Buscando el registro ...");
    registro("mx.com.quezada.web.dao.entity.AlmacenDAO", usuario.compania+"|"+numalmacenorigen,
        onCompleteII, onErrorII, onFailII);
}

function buscarAlmacenDestino(numalmacendestino, onComplete, onAceptar) {
    var onAceptarII = function() {
        if (onAceptar)
            onAceptar();
    };
    var onFailII = function(err) {
        var mensaje = "Error al buscar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(mensaje);
    };
    var onErrorII = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            precaucion(response.mensaje, onAceptarII);
            notify_warning(response.mensaje);
        } else {
            error(response.exception, onAceptarII);
            notify_error(response.exception);
        }
    };
    var onCompleteII = function(response) {
        if (onComplete)
            onComplete(response);
    };
    notify_secondary("Buscando el registro ...");
    registro("mx.com.quezada.web.dao.entity.AlmacenDAO", usuario.compania+"|"+numalmacendestino,
        onCompleteII, onErrorII, onFailII);
}

function autoBusquedaCodigo($codigo, onComplete, onError) {
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $codigo.select();
            $codigo.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteIII = function(response) {
            ondata(response);
        };
        var onCompleteII = function(response) {
            if (response.length===0) {
                var data = {
                    id: "BusquedaProductos",
                    valor: value
                };
                mvc(data, onCompleteIII, onFailII, onErrorII);
                return;
            }
            ondata(response);
        };
        var data = {
            id: "Productos",
            valor: value
        };
        mvc(data, onCompleteII, onFailII, onErrorII);
    };
    var result = function(record, value) {
        if (!record.descripcion)
            record.descripcion = "";
        return record.descripcion.includes(value)
            || record.codigo.includes(value);
    };
    var render = function(record, value) {
        return "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+replaceAll(record.codigo, value, "<strong>"+value+"</strong>")+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">Reservada: <b>"+formatNumber(record.reservada)
                +"</b>&nbsp;&nbsp;Existencia: <b>"+formatNumber(record.existencia)
                +"</b>&nbsp;&nbsp;Disponible: <b>"+formatNumber(record.existencia - record.reservada)+"</b></td>"
                +"</tr></table>"
                +"<span class=\"f_size_large\">"+replaceAllIgnoreCase(record.descripcion, value, "<strong>"+value+"</strong>")+"</span>";
    };
    var click = function(input, record) {
        onComplete(record);
    };
    // 99 para que nunca inicie la autobusqueda, solamente hasta el ENTER
    autocomplete(99, $codigo[0], data, result, render, click);

    $codigo.focus();
}


function autoBusquedaPaquete($paquete, onComplete, onError) {
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $paquete.select();
            $paquete.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteIII = function(response) {
            ondata(response);
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var data = {
            id: "Paquetes",
            valor: value
        };
        mvc(data, onCompleteII, onFailII, onErrorII);
    };
    var result = function(record, value) {
        if (!record.descripcion)
            record.descripcion = "";
        return record.descripcion.includes(value)
            || record.codigo.includes(value);
    };
    var render = function(record, value) {
        return "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+replaceAll(record.codigo, value, "<strong>"+value+"</strong>")+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">Reservada: <b>"+formatNumber(record.reservada)
                +"</b>&nbsp;&nbsp;Existencia: <b>"+formatNumber(record.existencia)
                +"</b>&nbsp;&nbsp;Disponible: <b>"+formatNumber(record.existencia - record.reservada)+"</b></td>"
                +"</tr></table>"
                +"<span class=\"f_size_large\">"+replaceAllIgnoreCase(record.descripcion, value, "<strong>"+value+"</strong>")+"</span>";
    };
    var click = function(input, record) {
        onComplete(record);
    };
    // 99 para que nunca inicie la autobusqueda, solamente hasta el ENTER
    autocomplete(99, $paquete[0], data, result, render, click);

    $paquete.focus();
}

function autoBusquedaCodigoDevolucion($codigo, referencia, onComplete, onError) {
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $codigo.select();
            $codigo.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteIII = function(response) {
            ondata(response);
        };
        var onCompleteII = function(response) {
            if (response.length===0) {
                var data = {
                    id: "BusquedaProductosDevolucion",
                    valor: value,
                    referencia: referencia.val()
                };
                mvc(data, onCompleteIII, onFailII, onErrorII);
                return;
            }
            ondata(response);
        };
        var data = {
            id: "Productos",
            valor: value
        };
        mvc(data, onCompleteII, onFailII, onErrorII);
    };
    var result = function(record, value) {
        if (!record.descripcion)
            record.descripcion = "";
        return record.descripcion.includes(value)
            || record.codigo.includes(value);
    };
    var render = function(record, value) {
        return "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+replaceAll(record.codigo, value, "<strong>"+value+"</strong>")+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">Reservada: <b>"+formatNumber(record.reservada)
                +"</b>&nbsp;&nbsp;Existencia: <b>"+formatNumber(record.existencia)
                +"</b>&nbsp;&nbsp;Disponible: <b>"+formatNumber(record.existencia - record.reservada)+"</b></td>"
                +"</tr></table>"
                +"<span class=\"f_size_large\">"+replaceAllIgnoreCase(record.descripcion, value, "<strong>"+value+"</strong>")+"</span>";
    };
    var click = function(input, record) {
        onComplete(record);
    };
    // 99 para que nunca inicie la autobusqueda, solamente hasta el ENTER
    autocomplete(99, $codigo[0], data, result, render, click);

    $codigo.focus();
}

function autoBusquedaCodigoDevolucionVenta($codigo, documento, onComplete, onError) {
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $codigo.select();
            $codigo.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteIII = function(response) {
            ondata(response);
        };
        var onCompleteII = function(response) {
            if (response.length===0) {
                var data = {
                    id: "BusquedaProductosDevolucionVenta",
                    valor: value,
                    documento: documento.val()
                };
                mvc(data, onCompleteIII, onFailII, onErrorII);
                return;
            }
            ondata(response);
        };
        var data = {
            id: "Productos",
            valor: value
        };
        mvc(data, onCompleteII, onFailII, onErrorII);
    };
    var result = function(record, value) {
        if (!record.descripcion)
            record.descripcion = "";
        return record.descripcion.includes(value)
            || record.codigo.includes(value);
    };
    var render = function(record, value) {
        return "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+replaceAll(record.codigo, value, "<strong>"+value+"</strong>")+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">Reservada: <b>"+formatNumber(record.reservada)
                +"</b>&nbsp;&nbsp;Existencia: <b>"+formatNumber(record.existencia)
                +"</b>&nbsp;&nbsp;Disponible: <b>"+formatNumber(record.existencia - record.reservada)+"</b></td>"
                +"</tr></table>"
                +"<span class=\"f_size_large\">"+replaceAllIgnoreCase(record.descripcion, value, "<strong>"+value+"</strong>")+"</span>";
    };
    var click = function(input, record) {
        onComplete(record);
    };
    // 99 para que nunca inicie la autobusqueda, solamente hasta el ENTER
    autocomplete(1, $codigo[0], data, result, render, click);

    $codigo.focus();
}

function buscarProveedor(proveedor, onComplete, onAceptar) {
    var onAceptarII = function() {
        if (onAceptar)
            onAceptar();
    };
    var onFailII = function(err) {
        var mensaje = "Error al buscar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(mensaje);
    };
    var onErrorII = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            precaucion(response.mensaje, onAceptarII);
            notify_warning(response.mensaje);
        } else {
            error(response.exception, onAceptarII);
            notify_error(response.exception);
        }
    };
    var onCompleteII = function(response) {
        if (onComplete)
            onComplete(response);
    };
    notify_secondary("Buscando el registro ...");
    registro("mx.com.quezada.web.dao.entity.ProveedorDAO", usuario.compania+"|"+proveedor,
        onCompleteII, onErrorII, onFailII);
}


function autoBusquedaProveedor($proveedor, onComplete, onError) {
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $proveedor.select();
            $proveedor.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = "compania = '"+usuario.compania+"' AND (proveedor LIKE '%"+value+"%' OR razonsocial LIKE '%"+value+"%')";
        lista("mx.com.quezada.web.dao.entity.ProveedorDAO", where, "razonsocial",
            onCompleteII, onErrorII, onFailII);
    };
    var result = function(record, value) {
        return record.razonsocial.includes(value)
            || record.proveedor.includes(value);
    };
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.proveedor+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.rfc+"</td>"
                +"</tr></table>"
                +"<span class=\"f_size_medium\">"+record.razonsocial+"</span>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(1, $proveedor[0], data, result, render, click);

    $proveedor.focus();
}

function autoBusquedaCliente($cliente, onComplete, onError) {
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $cliente.select();
            $cliente.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = "compania = '"+usuario.compania+"' AND (cliente LIKE '%"+value+"%' OR rfc LIKE '%"+value+"%' OR nombre LIKE '%"+value+"%')";
        if (usuario.vendedor!=="")
            where += " AND vendedor = '"+usuario.vendedor+"'";
        lista("mx.com.quezada.web.dao.entity.ClienteDAO", where, "nombre",
            onCompleteII, onErrorII, onFailII);
    };
    var result = function(record, value) {
        return (record.nombre && record.nombre.includes(value))
            || (record.rfc && record.rfc.toUpperCase().includes(value))
            || record.cliente.includes(value);
    };
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.cliente+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.rfc+"</td>"
                +"</tr></table>"
                +"<span class=\"f_size_medium\">"+record.nombre+"</span>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(99, $cliente[0], data, result, render, click);

    $cliente.focus();
}

function autoBusquedaVendedor($vendedor, onComplete, onError) {
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $vendedor.select();
            $vendedor.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = "compania = '"+usuario.compania+"' AND (vendedor LIKE '%"+value+"%' OR nombre LIKE '%"+value+"%')";
        lista("mx.com.quezada.web.dao.entity.VendedorDAO", where, "nombre",
            onCompleteII, onErrorII, onFailII);
    };
    var result = function(record, value) {
        return (record.nombre && record.nombre.includes(value))
            || record.vendedor.includes(value);
    };
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.vendedor+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.clasificacion+"</td>"
                +"</tr></table>"
                +"<span class=\"f_size_medium\">"+record.nombre+"</span>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(3, $vendedor[0], data, result, render, click);

    $vendedor.focus();
}

function autoBusquedaClaveProductoServicio($claveproductoservicio, onComplete, onError) {
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $claveproductoservicio.select();
            $claveproductoservicio.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = " (nombre LIKE '%"+value+"%' OR claveproductoservicio LIKE '%"+value+"%')";
        lista("mx.com.quezada.web.dao.entity.ClaveProductoServicioDAO", where, "nombre",
            onCompleteII, onErrorII, onFailII);
    };
    var result = function(record, value) {
        return (record.nombre && record.nombre.includes(value))
            || record.claveproductoservicio.includes(value);
    };
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.claveproductoservicio+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.nombre+"</td>"
                +"</tr></table>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(5, $claveproductoservicio[0], data, result, render, click);

    $claveproductoservicio.focus();
}

function autoBusquedaClaveUnidadSat($claveunidadsat, onComplete, onError) {
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $claveunidadsat.select();
            $claveunidadsat.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = " (nombre LIKE '%"+value+"%' OR claveunidadsat LIKE '%"+value+"%')";
        lista("mx.com.quezada.web.dao.entity.ClaveUnidadSatDAO", where, "nombre",
            onCompleteII, onErrorII, onFailII);
    };
    var result = function(record, value) {
        return (record.nombre && record.nombre.includes(value))
            || record.claveunidadsat.includes(value);
    };
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.claveunidadsat+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.nombre+"</td>"
                +"</tr></table>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(2, $claveunidadsat[0], data, result, render, click);

    $claveunidadsat.focus();
}

function autoBusquedaClaveMaterialPeligroso($clavematerialpeligroso, onComplete, onError) {
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $clavematerialpeligroso.select();
            $clavematerialpeligroso.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = " (nombre LIKE '%"+value+"%' OR clavematerialpeligroso LIKE '%"+value+"%')";
        lista("mx.com.quezada.web.dao.entity.ClaveMaterialPeligrosoDAO", where, "nombre",
            onCompleteII, onErrorII, onFailII);
    };
    var result = function(record, value) {
        return (record.nombre && record.nombre.includes(value))
            || record.clavematerialpeligroso.includes(value);
    };
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.clavematerialpeligroso+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.nombre+"</td>"
                +"</tr></table>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(2, $clavematerialpeligroso[0], data, result, render, click);

    $clavematerialpeligroso.focus();
}

function autoBusquedaEmbalaje($embalaje, onComplete, onError) {
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $embalaje.select();
            $embalaje.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = " (descrpcionembalaje LIKE '%"+value+"%' OR embalaje LIKE '%"+value+"%')";
        lista("mx.com.quezada.web.dao.entity.ClaveEmbalajeDAO", where, "descrpcionembalaje",
            onCompleteII, onErrorII, onFailII);
    };
    var result = function(record, value) {
        return (record.descrpcionembalaje && record.descrpcionembalaje.includes(value))
            || record.embalaje.includes(value);
    };
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.embalaje+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.descrpcionembalaje+"</td>"
                +"</tr></table>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(2, $embalaje[0], data, result, render, click);

    $embalaje.focus();
}

function buscarOrdenCompraDetalle(codigo, flcompra, onComplete, onAceptar) {
    var onAceptarII = function() {
        if (onAceptar)
            onAceptar();
    };
    var onFailII = function(err) {
        var mensaje = "Error al buscar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(mensaje);
    };
    var onErrorII = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            precaucion(response.mensaje, onAceptarII);
            notify_warning(response.mensaje);
        } else {
            error(response.exception, onAceptarII);
            notify_error(response.exception);
        }
    };
    var onCompleteII = function(response) {
        if (onComplete)
            onComplete(response);
    };
    notify_secondary("Buscando el registro ...");
    registro("mx.com.quezada.web.dao.entity.CompraDetalleDAO", usuario.compania+"|"+flcompra+"|"+codigo,
        onCompleteII, onErrorII, onFailII);
}

function autoBusquedaAlmacenOrigen($numalmacenorigen, onComplete, onError) {
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $numalmacenorigen.select();
            $numalmacenorigen.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = "compania = '"+usuario.compania+"' AND (almacen LIKE '%"+value+"%' OR descripcion LIKE '%"+value+"%')";
        lista("mx.com.quezada.web.dao.entity.AlmacenDAO", where, "descripcion",
            onCompleteII, onErrorII, onFailII);
    };
    var result = function(record, value) {
        return (record.descripcion && record.descripcion.includes(value))
            || (record.almacen+"").includes(value);
    };
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.almacen+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.descripcion+"</td>"
                +"</tr></table>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(1, $numalmacenorigen[0], data, result, render, click);

    $numalmacenorigen.focus();
}

function autoBusquedaAlmacenDestino($numalmacendestino, onComplete, onError) {
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $numalmacendestino.select();
            $numalmacendestino.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = "compania = '"+usuario.compania+"' AND (almacen LIKE '%"+value+"%' OR descripcion LIKE '%"+value+"%')";
        lista("mx.com.quezada.web.dao.entity.AlmacenDAO", where, "descripcion",
            onCompleteII, onErrorII, onFailII);
    };
    var result = function(record, value) {
        return (record.descripcion && record.descripcion.includes(value))
            || (record.almacen+"").includes(value);
    };
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.almacen+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.descripcion+"</td>"
                +"</tr></table>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(1, $numalmacendestino[0], data, result, render, click);
    
    $numalmacendestino.focus();
}

function autoBusquedaLinea($linea, onComplete, onError){
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $linea.select();
            $linea.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = "compania = '"+usuario.compania+"' AND (linea LIKE '%"+value+"%' OR descripcion LIKE '%"+value+"%')";        
            
        lista("mx.com.quezada.web.dao.entity.LineaDAO", where, "linea",
            onCompleteII, onErrorII, onFailII);
    };
    var result = function(record, value) {
        return (record.linea && record.linea.includes(value))
            || (record.descripcion && record.descripcion.includes(value));
    };
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.linea+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.descripcion+"</td>"
                +"</tr></table>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(1, $linea[0], data, result, render, click);
    
    $linea.focus();
}

function autoBusquedaMotivos($motivo, onComplete, onError){
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $motivo.select();
            $motivo.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = "compania = '"+usuario.compania+"' AND (motivo LIKE '%"+value+"%' OR descripcion LIKE '%"+value+"%')";        
            
        lista("mx.com.quezada.web.dao.entity.MotivoAjusteDAO", where, "motivo",
            onCompleteII, onErrorII, onFailII);
    };
    var result = function(record, value) {
        return (record.motivo && record.motivo.includes(value))
            || (record.descripcion && record.descripcion.includes(value));
    };
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.motivo+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.descripcion+"</td>"
                +"</tr></table>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(1, $motivo[0], data, result, render, click);
    
    $motivo.focus();
}

function autoBusquedaAlmacen($almacen, onComplete, onError){
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $almacen.select();
            $almacen.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = "compania = '"+usuario.compania+"' AND (almacen LIKE '%"+value+"%' OR descripcion LIKE '%"+value+"%')";
        lista("mx.com.quezada.web.dao.entity.AlmacenDAO", where, "almacen",
            onCompleteII, onErrorII, onFailII);
    };
    var result = function(record, value) {
        return (record.almacen && (record.almacen+"").includes(value))
            || (record.descripcion && record.descripcion.includes(value));
    };
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.almacen+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.descripcion+"</td>"
                +"</tr></table>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(1, $almacen[0], data, result, render, click);
    
    $almacen.focus();
}

function autoBuscarCliente($cliente, onComplete, onError){
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $cliente.select();
            $cliente.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = "compania = '"+usuario.compania+"' AND (cliente LIKE '%"+value+"%' OR nombre LIKE '%"+value+"%' OR rfc LIKE '%"+value+"%')";
        lista("mx.com.quezada.web.dao.entity.ClienteDAO", where, "cliente",
            onCompleteII, onErrorII, onFailII);
    };
    var result = function(record, value) {
        return (record.cliente && (record.cliente+"").includes(value))
            || (record.nombre && record.nombre.includes(value));
    };
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.cliente+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.nombre+"</td>"
                +"</tr></table>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(1, $cliente[0], data, result, render, click);
    
    $cliente.focus();
}

function autoBuscarFactura($seriedocumento, $clienteI, onComplete, onError){
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $seriedocumento.select();
            $seriedocumento.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = "compania = '"+usuario.compania+"' AND (TIP_DOC LIKE '%"+value+"%' OR CVE_DOC LIKE '%"+value+"%') AND CVE_CLPV = '"+$clienteI.val()+"' AND STATUS = 'E'";
        lista("mx.com.quezada.web.dao.entity.ASPELFacturaDAO", where, "CVE_DOC",
            onCompleteII, onErrorII, onFailII);
    };
    var result = function(record, value) {
        return (record.TIP_DOC && (record.TIP_DOC+"").includes(value))
            || (record.CVE_DOC && record.CVE_DOC.includes(value));
    };
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.TIP_DOC+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.CVE_DOC+"</td>"
                +"</tr></table>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(1, $seriedocumento[0], data, result, render, click);
    
    $seriedocumento.focus();
}

function autoBuscarVenta($seriedocumento, $clienteI, onComplete, onError){
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $seriedocumento.select();
            $seriedocumento.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = "compania = '"+usuario.compania+"' AND (documento LIKE '%"+value.trim()+"%') AND cliente = '"+$clienteI.val()+"' AND status = 'FI'";
        lista("mx.com.quezada.web.dao.entity.PedidoDAO", where, "flpedido",
            onCompleteII, onErrorII, onFailII);
    };
    var result = function(record, value) {
        return (record.TIP_DOC && (record.TIP_DOC+"").includes(value))
            || (record.CVE_DOC && record.CVE_DOC.includes(value));
    };
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.TIP_DOC+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.CVE_DOC+"</td>"
                +"</tr></table>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(1, $seriedocumento[0], data, result, render, click);
    
    $seriedocumento.focus();
}

function autoBusquedaCodigos($codigo, onComplete, onError) {
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $codigo.select();
            $codigo.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = "compania = '"+usuario.compania+"' AND (codigo LIKE '%"+value+"%' OR descripcion LIKE '%"+value+"%' OR clavealterna LIKE '%"+value+"%')";
        lista("mx.com.quezada.web.dao.entity.ProductoDAO", where, "codigo",
            onCompleteII, onErrorII, onFailII);
    };
    var result = function(record, value) {
        return (record.codigo && (record.codigo+"").includes(value))
            || (record.descripcion && record.descripcion.includes(value));
    };
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.codigo+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.descripcion+"</td>"
                +"</tr></table>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(1, $codigo[0], data, result, render, click);
    
    $codigo.focus();
}

function autoBusquedaVendedor($vendedor, onComplete, onError){
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $vendedor.select();
            $vendedor.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = "compania = '"+usuario.compania+"' AND (vendedor LIKE '%"+value+"%' OR nombre LIKE '%"+value+"%')";
        lista("mx.com.quezada.web.dao.entity.VendedorDAO", where, "vendedor",
            onCompleteII, onErrorII, onFailII);
    };
    var result = function(record, value) {
        return (record.vendedor && record.vendedor.includes(value))
            || (record.nombre && record.nombre.includes(value));
    };
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.vendedor+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.nombre+"</td>"
                +"</tr></table>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(1, $vendedor[0], data, result, render, click);
    
    $vendedor.focus();
}

function autoBusquedaSurtidor($surtidor, onComplete, onError){
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $surtidor.select();
            $surtidor.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = "compania = '"+usuario.compania+"' AND estado = 'A' AND (almacen LIKE '%"+value+"%' OR surtidor LIKE '%"+value+"%' OR nombre LIKE '%"+value+"%')";
        lista("mx.com.quezada.web.dao.entity.SurtidorDAO", where, "surtidor",
            onCompleteII, onErrorII, onFailII);
    };
    
    var result = function(record, value) {
        return (record.surtidor && record.surtidor.includes(value))
            || (record.almacen && (record.almacen+"").includes(value));
    };
        
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.surtidor+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.almacen+"</td>"
                +"</tr></table>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(1, $surtidor[0], data, result, render, click);
    
    $surtidor.focus();
}

function autoBusquedaCliente($cliente, onComplete, onError) {
    var data = function(value, ondata) {
        value = value.toUpperCase();
        var onAceptar = function(err) {
            $cliente.select();
            $cliente.focus();
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (onError) {
                onError(response);
            } else {
                if (response.exception.indexOf("WebException")!==-1) {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                } else {
                    error(response.exception, onAceptar);
                    notify_error(response.exception);
                }
            }
        };
        var onCompleteII = function(response) {
            ondata(response);
        };
        var where = "compania = '"+usuario.compania+"' AND (cliente LIKE '%"+value+"%' OR rfc LIKE '%"+value+"%' OR nombre LIKE '%"+value+"%')";
        if (usuario.vendedor!=="")
            where += " AND vendedor = '"+usuario.vendedor+"'";
        lista("mx.com.quezada.web.dao.entity.ClienteDAO", where, "nombre",
            onCompleteII, onErrorII, onFailII);
    };
    var result = function(record, value) {
        return (record.nombre && record.nombre.includes(value))
            || (record.rfc && record.rfc.toUpperCase().includes(value))
            || record.cliente.includes(value);
    };
    var render = function(record, value) {
        var html = "<table class=\"full_width\"><tr>"
                +"<td class=\"half_width f_size_large\">"+record.cliente+"</td>"
                +"<td class=\"half_width t_align_r f_size_large\">"+record.rfc+"</td>"
                +"</tr></table>"
                +"<span class=\"f_size_medium\">"+record.nombre+"</span>";
        return replaceAll(html, value, "<strong>"+value+"</strong>");
    };
    var click = function(input, record) {
        onComplete(record);
    };
    autocomplete(1, $cliente[0], data, result, render, click);

    $cliente.focus();
}

function seleccionaCantidad(onSelected, onCanceled) {

    var onComplete = function(response) {
        var $content = $(response);

        var selectedRowData;

        var aceptar = function () {
            var $form = $("#cantidad-datos");
            var pass = validaDatosForma($form);
            if (!pass) {
                notify_error("Hay errores con los datos, favor de corregirlos.", $notify);
                return;
            }

            selectedRowData = getValoresForma("#cantidad-datos");
            $modalDialog3.modal("hide");
        };

        var $buttonAceptar = $("<button type=\"button\" class=\"btn btn-outline-success\">Aceptar</button>");
        $buttonAceptar.click(function() {
            aceptar();
        });
        var $buttonCancelar = $("<button type=\"button\" class=\"btn btn-outline-secondary\">Cancelar</button>");
        $buttonCancelar.click(function() {
            selectedRowData = null;
            $modalDialog3.modal("hide");
        });

        $("#modalDialog3Label").html("Selecci&oacute;n de Cantidad");
        $("#modalDialog3Header").removeClass();
        $("#modalDialog3Header").addClass("modal-header bg-info text-white");
        $("#modalDialog3Body").empty();
        $("#modalDialog3Body").append($content);
        $("#modalDialog3Footer").empty();
        $("#modalDialog3Footer").append($buttonCancelar);
        $("#modalDialog3Footer").append($buttonAceptar);

        var $cantidad = $("#cantidad-datos input[name=cantidad]");
        var $notify = $("#cantidad-notificacion");

        var agrega = function(value) {
            var cantidad = parseFloat($cantidad.val());
            if (isNaN(cantidad))
                cantidad = 0.0;

            cantidad += value;
            if (cantidad<1.0)
                cantidad = 1.0;

            $cantidad.val(cantidad);
            $cantidad.select();
            $cantidad.focus();
        };

        $("#btn-cantidad-suma").click(function() {
            agrega(1.0);
            return false;
        });
        $("#btn-cantidad-resta").click(function() {
            agrega(-1.0);
            return false;
        });

        $cantidad.keypress(function(e) {
            if (e.keyCode===13) {
                aceptar();
                return false;
            }
        });

        notify_info("Listo.", $notify);

        $modalDialog3.unbind("shown.bs.modal");
        $modalDialog3.on("shown.bs.modal", function() {
            $cantidad.focus();
        });
        $modalDialog3.unbind("hidden.bs.modal");
        $modalDialog3.on("hidden.bs.modal", function() {
            if (selectedRowData) {
                if (onSelected)
                    onSelected(selectedRowData);
            } else {
                if (onCanceled)
                    onCanceled();
            }
        });

        $modalDialog3.modal({
            backdrop: "static"
        });
    };

    loadPage("view/surtido/cantidad-seleccion.html", onComplete);
}

function seleccionaEquipoSurtido(onSelected, onCanceled) {

    var onComplete = function(response) {
        var $content = $(response);

        var registro;
        var aceptar = function () {
            var $form = $("#buscar-surtidor-datos");
            var pass = validaDatosForma($form);
            if (!pass) {
                notify_error("Hay errores con los datos, favor de corregirlos.", $notify);
                return;
            }

            registro = getValoresForma("#buscar-surtidor-datos");
            $modalDialog3.modal("hide");
        };

        var $buttonAceptar = $("<button type=\"button\" class=\"btn btn-outline-success\">Aceptar</button>");
        $buttonAceptar.click(function() {
            aceptar();
        });
        var $buttonCancelar = $("<button type=\"button\" class=\"btn btn-outline-secondary\">Cancelar</button>");
        $buttonCancelar.click(function() {
            registro = null;
            $modalDialog3.modal("hide");
        });

        $("#modalDialog3Label").html("Selecci&oacute;n de Equipo de Surtido");
        $("#modalDialog3Document").addClass("modal-lg");
        $("#modalDialog3Header").removeClass();
        $("#modalDialog3Header").addClass("modal-header bg-info text-white");
        $("#modalDialog3Body").empty();
        $("#modalDialog3Body").append($content);
        $("#modalDialog3Footer").empty();
        $("#modalDialog3Footer").append($buttonCancelar);
        $("#modalDialog3Footer").append($buttonAceptar);

        var $select = $("#buscar-surtidor-datos [name=equipo]");
        var $notify = $("#buscar-surtidor-notificacion");

        var onFailII = function(err) {
            var msg = "Error al buscar los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
            notify_error(msg, $notify);
        };
        var onErrorII = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje, $notify);
            } else {
                notify_error(response.exception, $notify);
            }
        };
        var onCompleteII = function(response) {
            for (var i=0; i<response.length; i++) {
                $select.append($("<option></option>").attr("value",
                    response[i].equipo).text(response[i].equipo));
            }
            notify_info("Listo.", $notify);
        };

        notify_secondary("Buscando los Equipos de Surtido ...", $notify);
        coleccion("mx.com.quezada.web.collection.surtido.EquiposSurtidoCollection", "s.compania = '"+usuario.compania+"'",
            onCompleteII, onErrorII, onFailII);

        $modalDialog3.unbind("shown.bs.modal");
        $modalDialog3.on("shown.bs.modal", function() {
            $select.focus();
        });
        $modalDialog3.unbind("hidden.bs.modal");
        $modalDialog3.on("hidden.bs.modal", function() {
            if (registro) {
                if (onSelected)
                    onSelected(registro);
            } else {
                if (onCanceled)
                    onCanceled();
            }
        });

        $modalDialog3.modal({
            backdrop: "static"
        });
    };

    loadPage("view/surtido/surtidor-seleccion.html", onComplete);
}

function seleccionaEquipoVerficacion(onSelected, onCanceled) {

    var onComplete = function(response) {
        var $content = $(response);

        var registro;
        var aceptar = function () {
            var $form = $("#buscar-verificador-datos");
            var pass = validaDatosForma($form);
            if (!pass) {
                notify_error("Hay errores con los datos, favor de corregirlos.", $notify);
                return;
            }

            registro = getValoresForma("#buscar-verificador-datos");
            $modalDialog3.modal("hide");
        };

        var $buttonAceptar = $("<button type=\"button\" class=\"btn btn-outline-success\">Aceptar</button>");
        $buttonAceptar.click(function() {
            aceptar();
        });
        var $buttonCancelar = $("<button type=\"button\" class=\"btn btn-outline-secondary\">Cancelar</button>");
        $buttonCancelar.click(function() {
            registro = null;
            $modalDialog3.modal("hide");
        });

        $("#modalDialog3Label").html("Selecci&oacute;n de Equipo de Surtido");
        $("#modalDialog3Document").addClass("modal-lg");
        $("#modalDialog3Header").removeClass();
        $("#modalDialog3Header").addClass("modal-header bg-info text-white");
        $("#modalDialog3Body").empty();
        $("#modalDialog3Body").append($content);
        $("#modalDialog3Footer").empty();
        $("#modalDialog3Footer").append($buttonCancelar);
        $("#modalDialog3Footer").append($buttonAceptar);

        var $select = $("#buscar-verificador-datos [name=equipo]");
        var $notify = $("#buscar-verificador-notificacion");

        var onFailII = function(err) {
            var msg = "Error al buscar los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
            notify_error(msg, $notify);
        };
        var onErrorII = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje, $notify);
            } else {
                notify_error(response.exception, $notify);
            }
        };
        var onCompleteII = function(response) {
            for (var i=0; i<response.length; i++) {
                $select.append($("<option></option>").attr("value",
                    response[i].equipo).text(response[i].equipo));
            }
            notify_info("Listo.", $notify);
        };

        notify_secondary("Buscando los Equipos de Surtido ...", $notify);
        coleccion("mx.com.quezada.web.collection.surtido.EquiposVerificacionCollection", "v.compania = '"+usuario.compania+"'",
            onCompleteII, onErrorII, onFailII);

        $modalDialog3.unbind("shown.bs.modal");
        $modalDialog3.on("shown.bs.modal", function() {
            $select.focus();
        });
        $modalDialog3.unbind("hidden.bs.modal");
        $modalDialog3.on("hidden.bs.modal", function() {
            if (registro) {
                if (onSelected)
                    onSelected(registro);
            } else {
                if (onCanceled)
                    onCanceled();
            }
        });

        $modalDialog3.modal({
            backdrop: "static"
        });
    };

    loadPage("view/surtido/verificador-seleccion.html", onComplete);
}

function seleccionaMetodoYFormaPago(onSelected, onCanceled) {

    var onComplete = function(response) {
        var $content = $(response);

        var registro;
        var aceptar = function () {
            var $form = $("#buscar-generafacturas-seleccion-metodo-forma-datos");
            var pass = validaDatosForma($form);
            if (!pass) {
                notify_error("Hay errores con los datos, favor de corregirlos.", $notify);
                return;
            }
            
            var select_metodo = $("#select_metodo").val();
            if(select_metodo === undefined || select_metodo === "000") {
                notify_error("Selecciona un metodo de pago.", $notify);
                return;
            }
            
            var select_forma = $("#select_forma").val();
            if(select_forma === undefined || select_forma === "00") {
                notify_error("Selecciona una forma de pago.", $notify);
                return;
            }

            registro = getValoresForma("#buscar-generafacturas-seleccion-metodo-forma-datos");
            $modalDialog3.modal("hide");
        };

        var $buttonAceptar = $("<button type=\"button\" class=\"btn btn-outline-success\">Aceptar</button>");
        $buttonAceptar.click(function() {
            aceptar();
        });
        var $buttonCancelar = $("<button type=\"button\" class=\"btn btn-outline-secondary\">Cancelar</button>");
        $buttonCancelar.click(function() {
            registro = null;
            $modalDialog3.modal("hide");
        });

        $("#modalDialog3Label").html("Seleccione una forma y metodo de pago");
        $("#modalDialog3Document").addClass("modal-lg");
        $("#modalDialog3Header").removeClass();
        $("#modalDialog3Header").addClass("modal-header bg-info text-white");
        $("#modalDialog3Body").empty();
        $("#modalDialog3Body").append($content);
        $("#modalDialog3Footer").empty();
        $("#modalDialog3Footer").append($buttonCancelar);
        $("#modalDialog3Footer").append($buttonAceptar);

        var $select = $("#buscar-generafacturas-seleccion-metodo-forma-datos [name=forma]");
        var $notify = $("#buscar-generafacturas-seleccion-metodo-forma-notificacion");

        /*
        var onFailII = function(err) {
            var msg = "Error al buscar los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
            notify_error(msg, $notify);
        };
        var onErrorII = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje, $notify);
            } else {
                notify_error(response.exception, $notify);
            }
        };
        var onCompleteII = function(response) {
            for (var i=0; i<response.length; i++) {
                $select.append($("<option></option>").attr("value",
                    response[i].equipo).text(response[i].equipo));
            }
            notify_info("Listo.", $notify);
        };

        notify_secondary("Buscando los Equipos de Surtido ...", $notify);
        coleccion("mx.com.quezada.web.collection.surtido.EquiposVerificacionCollection", "v.compania = '"+usuario.compania+"'",
            onCompleteII, onErrorII, onFailII);*/
        
        notify_info("Listo.", $notify);
        
        $modalDialog3.unbind("shown.bs.modal");
        $modalDialog3.on("shown.bs.modal", function() {
            $select.focus();
        });
        $modalDialog3.unbind("hidden.bs.modal");
        $modalDialog3.on("hidden.bs.modal", function() {
            if (registro) {
                if (onSelected)
                    onSelected(registro);
            } else {
                if (onCanceled)
                    onCanceled();
            }
        });

        $modalDialog3.modal({
            backdrop: "static"
        });
    };

    loadPage("view/credito/generafacturas-seleccion-metodo-forma.html", onComplete);
}

function seleccionaTerminal(onSelected, onCanceled) {

    var onComplete = function(response) {
        var $content = $(response);

        var selectedRowData;

        var aceptar = function () {
            var $form = $("#buscar-terminal-datos");
            var pass = validaDatosForma($form);
            if (!pass) {
                notify_error("Hay errores con los datos, favor de corregirlos.", $notify);
                return;
            }

            selectedRowData = getValoresForma("#buscar-terminal-datos");
            $modalDialog3.modal("hide");
        };

        var $buttonAceptar = $("<button type=\"button\" class=\"btn btn-outline-success\">Aceptar</button>");
        $buttonAceptar.click(function() {
            aceptar();
        });
        var $buttonCancelar = $("<button type=\"button\" class=\"btn btn-outline-secondary\">Cancelar</button>");
        $buttonCancelar.click(function() {
            selectedRowData = null;
            $modalDialog3.modal("hide");
        });

        $("#modalDialog3Label").html("Selecci&oacute;n de Terminal");
        $("#modalDialog3Header").removeClass();
        $("#modalDialog3Header").addClass("modal-header bg-info text-white");
        $("#modalDialog3Body").empty();
        $("#modalDialog3Body").append($content);
        $("#modalDialog3Footer").empty();
        $("#modalDialog3Footer").append($buttonCancelar);
        $("#modalDialog3Footer").append($buttonAceptar);

        var $input = $("#buscar-terminal-datos input[name=terminal]");
        var $notify = $("#buscar-terminal-notificacion");

        $input.keypress(function(e) {
            if (e.keyCode===13) {
                aceptar();
                return false;
            }
        });

        notify_info("Listo.", $notify);

        $modalDialog3.unbind("shown.bs.modal");
        $modalDialog3.on("shown.bs.modal", function() {
            $input.focus();
        });
        $modalDialog3.unbind("hidden.bs.modal");
        $modalDialog3.on("hidden.bs.modal", function() {
            if (selectedRowData) {
                if (onSelected)
                    onSelected(selectedRowData);
            } else {
                if (onCanceled)
                    onCanceled();
            }
        });

        $modalDialog3.modal({
            backdrop: "static"
        });
    };

    loadPage("view/almacen/terminal-seleccion.html", onComplete);
}
