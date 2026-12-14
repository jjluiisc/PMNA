var parametros = {
        datafields: [
            {name: "compania", type: "string"},
            {name: "codigo", type: "string"},
            {name: "descripcion", type: "string"},
            {name: "idpaquete", type: "number"},
            {name: "status", type: "string"}
        ],
        columns: [
            {text: "Id", datafield: "idpaquete", width: "15%"},
            {text: "Descripcion", datafield: "descripcion", width: "40%"},
            {text: "Estatus", datafield: "status", width: "20%"}
        ]
    };

var m_sourceDetail = {
        localdata: [],
        id: "idpaquete",
        datafields: parametros.datafields,
        datatype: "array"
    };

function initGridDetalle() {    
    
    var dataAdapter = new $.jqx.dataAdapter(m_sourceDetail);
    var $grid = $("#grid-multialmacen");
    $grid.jqxGrid({
        width: "100%",
        height: 200,
        altrows: true,
        sortable: true,
        source: dataAdapter,
        columns: parametros.columns
    });
};

function buscaMultialmacenes(codigo) {
    var onAceptar = function() {
    };
    var onFail = function(err) {
        var msg = "Error al buscar los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(msg);
    };
    var onError = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            precaucion(response.mensaje, onAceptar);
            notify_warning(response.mensaje);
        } else {
            error(response.exception, onAceptar);
            notify_error(response.exception);
        }
        limpiaMultialmacenes();
    };
    var onComplete = function(response) {
        m_sourceDetail.localdata = response;

        var $grid = $("#grid-multialmacen");
        $grid.jqxGrid("updatebounddata", "cells");
        $grid.jqxGrid("clearselection");

        limpiarDetalle();

        notify_info("Listo.");
    };
    notify_info("Buscando los registros ...");
    lista("mx.com.quezada.web.dao.entity.PaqueteDAO", "compania = '"+usuario.compania+"' "
        +" AND codigo LIKE '%"+codigo+"%'", "idpaquete DESC",
        onComplete, onError, onFail);
};

function limpiaMultialmacenes() {
    m_sourceDetail.localdata = [];

    var $grid = $("#grid-multialmacen");
    $grid.jqxGrid("clear");
    $grid.jqxGrid("clearselection");
};

function limpiarDetalle() {
    
    var $forma =$("#datos-multialmacen");
    limpiaValoresForma($forma);

    notify_info("Listo.");
};


function validaDatosDetalle() {
    var $form = $("#datos-multialmacen");
    var pass = validaDatosForma($form);
    if (!pass)
        notify_error("Hay errores con los datos, favor de corregirlos.");
    return pass;
};

function guardarDetalle() {
    
    if (!validaDatosDetalle())
        return;

    var valores = getValoresForma("#datos-multialmacen");

    valores["compania"] = usuario.compania;
    valores["usuario"] = usuario.usuario;
    valores["codigo"] = $("#datos [name=codigo]").val();
    valores["compania"] =  $("#datos [name=compania]").val();
    valores["descripcion"] =  $("#datos [name=descripcion]").val();

    var $btn = $("#btn-detail-guardar");

    var onAceptar = function() {
        $btn.focus();
    };
    var onFail = function(err) {
        var msg = "Error al ejecutar la accion en el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(msg);
    };
    var onError = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            precaucion(response.mensaje, onAceptar);
            notify_warning(response.mensaje);
        } else {
            error(response.exception, onAceptar);
            notify_error(response.exception);
        }
    };
    var onComplete = function(response) {
        var $grid = $("#grid-multialmacen");
        var rowdata = response;

        var _rowdata = $grid.jqxGrid("getrowdatabyid", rowdata.flpromocion);
        if (_rowdata) {
            var commit = $grid.jqxGrid("updaterow", rowdata.flpromocion, rowdata);
            $grid.jqxGrid("ensurerowvisible", _rowdata.boundindex);
        } else {
            var commit = $grid.jqxGrid("addrow", rowdata.flpromocion, rowdata, "first");
            $grid.jqxGrid("ensurerowvisible", 0);
        }
        $grid.jqxGrid("clearselection");
        
        limpiarDetalle();
    };
    notify_secondary("Agregando el registro de detalle ...");
    accion("mx.com.quezada.web.dao.entity.MultialmacenDAO", "save", JSON.stringify(valores),
        onComplete, onError, onFail);
};

function borrarDetalle() {
   
    var $grid = $("#grid-multialmacen");
    var selectedrowindex = $grid.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        notify_warning("Debe de seleccionar un rengl&oacute;n.");
        return;
    }

    var valores = $grid.jqxGrid("getrowdata", selectedrowindex);

    var onAceptar = function() {
        borrarDetalleConfirmado(selectedrowindex, valores);
    };
    pregunta("&iquest;Esta seguro de borrar este almacen <b>"+valores.almacen+"</b>?", onAceptar);
};

 function borrarDetalleConfirmado(selectedrowindex, valores) {
    var _this = this;

    var $btn = $("#btn-detail-borrar");

    var onAceptar = function() {
        $btn.focus();
    };
    var onFail = function(err) {
        var msg = "Error al ejecutar la accion en el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(msg);
    };
    var onError = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            precaucion(response.mensaje, onAceptar);
            notify_warning(response.mensaje);
        } else {
            error(response.exception, onAceptar);
            notify_error(response.exception);
        }
    };
    var onComplete = function(response) {
        var $grid = $("#grid-multialmacen");

        var rowid = $grid.jqxGrid("getrowid", selectedrowindex);
        var commit = $grid.jqxGrid("deleterow", rowid);
        $grid.jqxGrid("ensurerowvisible", 0);
        $grid.jqxGrid("clearselection");

        limpiarDetalle();
    };
    notify_secondary("Borrando el registro de detalle ...");
    accion("mx.com.quezada.web.dao.entity.MultialmacenDAO", "delete", JSON.stringify(valores),
        onComplete, onError, onFail);
};

function busquedaReferencias(entity, $clave, $claveDescripcion){
    var onAceptar = function(err) {
        $clave.select();
        $clave.focus();
    };
    
    var $notify = $("#notificacion");
    
    var onError = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            notify_warning(response.mensaje, $notify);
        } else {
            notify_error(response.exception, $notify);
        }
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
        //ondata(response);
        if(entity == "LineaDAO"){
            $clave.val(response[0].linea);
            $claveDescripcion.val(response[0].descripcion);
        }else if(entity == "ClaveUnidadSatDAO"){
            $clave.val(response[0].claveunidadsat);
            $claveDescripcion.val(response[0].nombre);
        }else if(entity == "ClaveProductoServicioDAO"){
            $clave.val(response[0].claveproductoservicio);
            $claveDescripcion.val(response[0].nombre);
        }else if(entity == "ClaveMaterialPeligrosoDAO"){
            $clave.val(response[0].clavematerialpeligroso);
            $claveDescripcion.val(response[0].nombre);
        }else if(entity == "ClaveEmbalajeDAO"){
            $clave.val(response[0].embalaje);
            $claveDescripcion.val(response[0].descrpcionembalaje);
        }
    };
    var where = "", orden = "";        
    if(entity == "LineaDAO"){
        where = "compania = '"+usuario.compania+"' AND linea = '"+$clave.val()+"'";
        orden = "linea"
    }else if(entity == "ClaveUnidadSatDAO"){
        var where = "claveunidadsat = '"+$clave.val()+"'";
        orden = "nombre"
    }else if(entity == "ClaveProductoServicioDAO"){
        where = "claveproductoservicio = '"+$clave.val()+"'";
        orden = "nombre"
    }else if(entity == "ClaveMaterialPeligrosoDAO"){
        where = "clavematerialpeligroso = '"+$clave.val()+"'";
        orden = "nombre"
    }else if(entity == "ClaveEmbalajeDAO"){
        where = "embalaje = '"+$clave.val()+"'";
        orden = "embalaje";
    }
    
    lista("mx.com.quezada.web.dao.entity."+entity, where, orden,
        onCompleteII, onErrorII, onFailII);
};

$(document).on('change', '#tipoproducto', function () {
    if($('#tipoproducto').val() == "S"){
        $("#datos [name=minimo]").val(0); 
        $("#datos [name=maximo]").val(0);
    }
});

////////////////////////

function initCatalogo() {
    var _catalogo;
    var catalogo = new catalogoABC();
    catalogo.registroCatalogo = "mx.com.quezada.web.dao.entity.ProductoDAO";
    catalogo.sourceDetail = [];

    catalogo.initialize = function() {
        var $compania = $("#datos [name=compania]");
        $compania.val(usuario.compania);
        var onComplete = function(response) {
            var $razonsocial = $("#datos [name=compania_razonsocial]");
            $razonsocial.val(response.razonsocial);
        };
        buscarCompania(usuario.compania, onComplete);
        
        $("#nuevo-span").click(function() {
            _catalogo.nuevoRegistro();
        });
        
        var $notify = $("#notificacion");
        
        var $clavelinea = $("#datos [name=clavelinea]");
        var $nombrelinea = $("#datos [name=nombrelinea]");
        
        var completeL = function(record) {
            $clavelinea.val(record.linea);
            $nombrelinea.val(record.descripcion);
        };
        var errorL = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje, $notify);
            } else {
                notify_error(response.exception, $notify);
            }
        };
        autoBusquedaLinea($clavelinea, completeL, errorL);

        $clavelinea.focus();
        ////////////////////////////////////////////////////////////////////////
        
        // unidad de medida

        var $claveunidadsat = $("#datos [name=claveunidadsat]");
        var $nombreclaveunidadsat = $("#datos [name=nombreclaveunidadsat]");
        
        var completeUS = function(record) {
            $claveunidadsat.val(record.claveunidadsat);
            $nombreclaveunidadsat.val(record.nombre);
        };
        var errorUS = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje, $notify);
            } else {
                notify_error(response.exception, $notify);
            }
        };
        autoBusquedaClaveUnidadSat($claveunidadsat, completeUS, errorUS);

        $claveunidadsat.focus();        
        ////////////////////////////////////////////////////////////////////////
        
        /// clave producto servicio sat
        
        var $claveproductoservicio = $("#datos [name=claveproductoservicio]");
        var $nombreclaveproductoservicio = $("#datos [name=nombreclaveproductoservicio]");
        
        var completePSS = function(record) {
            $claveproductoservicio.val(record.claveproductoservicio);
            $nombreclaveproductoservicio.val(record.nombre);
        };
        var errorPSS = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje, $notify);
            } else {
                notify_error(response.exception, $notify);
            }
        };
        autoBusquedaClaveProductoServicio($claveproductoservicio, completePSS, errorPSS);

        $claveproductoservicio.focus();        
        ////////////////////////////////////////////////////////////////////////
        
        /// clave material peligroso
        
        var $clavematerialpeligroso = $("#datos [name=clavematerialpeligroso]");
        var $nombreclavematerialpeligroso = $("#datos [name=nombreclavematerialpeligroso]");
        var clavematerialpeligroso = $clavematerialpeligroso.val();
        
        var completeMP = function(record) {
            $clavematerialpeligroso.val(record.clavematerialpeligroso);
            $nombreclavematerialpeligroso.val(record.nombre);
        };
        var errorMP = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje, $notify);
            } else {
                notify_error(response.exception, $notify);
            }
        };
        autoBusquedaClaveMaterialPeligroso($clavematerialpeligroso, completeMP, errorMP);
        $clavematerialpeligroso.focus();        
        /////////////////////////////////////////////////////////////////////
        
        /// embalaje
        
        var $embalaje = $("#datos [name=embalaje]");
        var $descrpcionembalaje = $("#datos [name=descrpcionembalaje]");
        
        var completeEM = function(record){
            $embalaje.val(record.embalaje);
            $descrpcionembalaje.val(record.descrpcionembalaje);
        };
        var errorEM = function(response){
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje, $notify);
            } else {
                notify_error(response.exception, $notify);
            }
        };
        autoBusquedaEmbalaje($embalaje, completeEM, errorEM);
        $embalaje.focus();
        
        /////////////////////////////////////////////////////////////////////

        var $codigo = $("#datos [name=codigo]");
        $codigo.keypress(function(e) {
            if (e.keyCode===13) {
                _catalogo.buscarRegistros();
                if($("#datos [name=codigo]").val() != "" && $("#datos [name=codigo]").val() != undefined)
                {
                    buscaMultialmacenes($("#datos [name=codigo]").val());
                }
            }
        });
        $codigo.focus();        
        
        initGridDetalle();
        
        notify_info("Listo.");
    };
    
    catalogo.nuevoRegistroValores = function() {
        var $compania = $("#datos [name=compania]");
        var compania = $compania.val();
        if (compania==="") {
            $compania.focus();
            return;
        }

        var valores = {
            compania: compania
        };
        return JSON.stringify(valores);
    };

    catalogo.nuevoRegistroOnComplete = function(response) {
        var $idproducto = $("#datos [name=idproducto]");
        var $codigo = $("#datos [name=codigo]");
        $idproducto.val(response.idproducto);
        $codigo.val(response.codigo);
        
        deshabilitaCodigo();

        notify_info("Listo.");
    };

    catalogo.buscarRegistrosValores = function() {
        var $codigo = $("#datos [name=codigo]");
        var codigo = $codigo.val();

        return usuario.compania+"|"+codigo;
    };
    
    catalogo.buscarRegistrosOnComplete = function(response) {
        pasaValoresForma("#datos", response);
        notify_info("Listo.");
        
        ///////////////////////////////////////////////////////////
        var $clave = $("#datos [name=clavelinea]");
        var $claveDescripcion = $("#datos [name=nombrelinea]");
        busquedaReferencias("LineaDAO", $clave, $claveDescripcion);
        ///////////////////////////////////////////////////////////
        var $claveunidadsat = $("#datos [name=claveunidadsat]");
        var $nombreclaveunidadsat = $("#datos [name=nombreclaveunidadsat]");
        busquedaReferencias("ClaveUnidadSatDAO", $claveunidadsat, $nombreclaveunidadsat);
	///////////////////////////////////////////////////////////
	var $claveproductoservicio = $("#datos [name=claveproductoservicio]");
        var $nombreclaveproductoservicio = $("#datos [name=nombreclaveproductoservicio]");
        busquedaReferencias("ClaveProductoServicioDAO", $claveproductoservicio, $nombreclaveproductoservicio);
        ///////////////////////////////////////////////////////////
        var $clavematerialpeligroso = $("#datos [name=clavematerialpeligroso]");
        var $nombreclavematerialpeligroso = $("#datos [name=nombreclavematerialpeligroso]");
        var clavematerialpeligroso = $clavematerialpeligroso.val();
        if (clavematerialpeligroso != ""){
            busquedaReferencias("ClaveMaterialPeligrosoDAO", $clavematerialpeligroso, $nombreclavematerialpeligroso);
        }
        ///////////////////////////////////////////////////////////
        var $embalaje = $("#datos [name=embalaje]");
        var $descrpcionembalaje = $("#datos [name=descrpcionembalaje]");
        var embalaje = $embalaje.val();
        if (embalaje != ""){
            busquedaReferencias("ClaveEmbalajeDAO", $embalaje, $descrpcionembalaje);
        }
        ///////////////////////////////////////////////////////////
        
        buscaMultialmacenes($("#datos [name=codigo]").val());
        
        deshabilitaCodigo();
    };

    catalogo.buscarRegistrosBusqueda = function(complete, error) {
        var $codigo = $("#datos [name=codigo]");       
        busquedaProducto(usuario.compania, $codigo.val(), complete, error);
    };

    catalogo.buscarRegistrosOnAceptar = function() {
        var $codigo = $("#datos [name=codigo]");
        $codigo.select();
        $codigo.focus();
        
        deshabilitaCodigo();
    };

    catalogo.guardarRegistroOnComplete = function(response) {
        notify_success("Registro guardado correctamente.");
    };

    catalogo.borrarRegistroConfirmadoOnComplete = function(response) {
        notify_success("Registro borrado correctamente.");

        _catalogo.limpiarRegistro();
        limpiaMultialmacenes();
    };

    catalogo.limpiarRegistroInit = function() {
        limpiaMultialmacenes();
        habilitaCodigo();
        var $codigo = $("#datos [name=codigo]");
        $codigo.val("");
        $codigo.focus();
    };
    
    catalogo.reportesRegistro = function() {
        var $codigo = $("#datos [name=codigo]");
        var codigo = $codigo.val();
        var $descripcion = $("#datos [name=descripcion]");
        var descripcion = $descripcion.val();

        var opciones = [
            {nombre: "Movimientos de Inventario", funcion: "ejecutaReporte('MovimientosInventario','compania="+usuario.compania+"&codigo="+codigo+"&filtro="+descripcion+"'); return false;"},
            {nombre: "Kardex", funcion: "ejecutaReporte('Kardex','compania="+usuario.compania+"&codigo="+codigo+"&filtro="+descripcion+"'); return false;"}
        ];
        abreOpciones("Reportes de Productos", opciones);
    };

    catalogo.initCaptura();

    _catalogo = catalogo;
}

function deshabilitaCodigo(){
    $("#datos [name=codigo]").attr("disabled", true);
}

function habilitaCodigo(){
    $("#datos [name=codigo]").attr("disabled", false);
}
