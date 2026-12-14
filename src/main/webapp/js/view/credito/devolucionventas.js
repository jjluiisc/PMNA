
function initCaptura() {
    var _detalles;
    var detalles = new maestroDetalleABC();
    detalles.registroMaestro = "mx.com.quezada.web.dao.entity.DevolucionVentaDAO";
    detalles.agregarMaestroHTML = "view/credito/devolucionventas-agregar.html";
    detalles.registroDetalle = "mx.com.quezada.web.dao.entity.DevolucionVentaDetalleDAO";
    detalles.sourceDetalle = [];

    detalles.initGrid = function() {
        var _this = this;

        var parametros = {
            datafields: [
                {name: "compania", type: "string"},
                {name: "flventadevolucion", type: "int"},
                {name: "codigo", type: "string"},
                {name: "descripcion", type: "string"},
                {name: "cantidad", type: "number"},
                {name: "precio", type: "number"},
                {name: "costo", type: "number"},
                {name: "importe", type: "number"},
                {name: "prdescuento", type: "number"},
                {name: "descuento", type: "number"},
                {name: "prieps", type: "number"},
                {name: "ieps", type: "number"},
                {name: "priva", type: "number"},
                {name: "iva", type: "number"},
                {name: "total", type: "number"},
                {name: "femodificacion", type: "string"},
                {name: "clave", type: "string"}
            ],
            columns: [
                {text: "Codigo", datafield: "codigo", width: "15%"},
                {text: "Clave", datafield: "clave", width: "15%"},
                {text: "Descripci&oacute;n", datafield: "descripcion", width: "35%"},
                {text: "Cantidad", datafield: "cantidad", cellsalign: "right", width: "15%"},
                {text: "Precio", datafield: "precio", cellsalign: "right", cellsformat: "c2", width: "10%"},
                {text: "%IVA", datafield: "priva", cellsalign: "right", width: "10%",
                    cellsrenderer: function (row, columnfield, value, defaulthtml, columnproperties) {
                        return _detalles.percentageformatter(value, columnproperties);
                    }
                },
                {text: "Total", datafield: "total", cellsalign: "right", cellsformat: "c2", width: "15%"}
            ]
        };

        _this.sourceDetalle = {
            localdata: [],
            id: "codigo",
            datafields: parametros.datafields,
            datatype: "array"
        };
        var dataAdapter = new $.jqx.dataAdapter(_this.sourceDetalle);
        var $grid = $("#grid-detail");
        $grid.jqxGrid({
            width: "100%",
            height: 400,
            altrows: true,
            sortable: true,
            source: dataAdapter,
            columns: parametros.columns
        });
        $grid.on("rowselect", function (event) {
            var selectedrowindex = event.args.rowindex;
            var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

            pasaValoresForma("#form-detail", rowdata);
        });
    };

    detalles.permiteCaptura = function(response) {
        if (response.status==="PE") {
            $("#form-master :input").removeAttr("disabled");
            $("#form-detail :input").removeAttr("disabled");
            $("#master-comandos :input").removeAttr("disabled");
            $("#detail-comandos :input").removeAttr("disabled");
            $("#form-detail").removeClass("was-validated");
        } else {
            $("#form-master :input").attr("disabled", true);
            $("#form-detail :input").attr("disabled", true);
            $("#detail-comandos :input").attr("disabled", true);
            $("#btn-borrar").attr("disabled", true);
            $("#btn-guardar").attr("disabled", true);
            $("#btn-finalizar").attr("disabled", true);
        }
        
        var $seriedocumento = $("#form-master [name=seriedocumento]");
        var seriedocumento = $seriedocumento.val();
        
        if (seriedocumento==="NV"){
            $("#btn-timbrar").attr("disabled", true);
        } else {
            $("#btn-timbrar").attr("disabled", false);
        }
    };

    detalles.pasaValoresMaestro = function(response) {
        pasaValoresForma("#form-master", response);

        var complete = function(record) {
            $("#form-master [name=nombre]").val(record.nombre);
        };
        buscarCliente(response.cliente, complete);
        
        ///////////////////////////////////////////////////////////
        var $almacen = $("#form-master [name=almacen]");
        var $nombrealmacen = $("#form-master [name=nombrealmacen]");
        busquedaReferencias("AlmacenDAO", $almacen, $nombrealmacen);
        ///////////////////////////////////////////////////////////
        var $seriedocumento = $("#form-master [name=seriedocumento]");
        var seriedocumento = $seriedocumento.val();
        
        if (seriedocumento==="NV"){
            $("#btn-timbrar").attr("disabled", true);
        } else {
            $("#btn-timbrar").attr("disabled", false);
        }
    };

    detalles.primeroMaestroValores = function() {
        return usuario.compania+"|0";
        
        var $seriedocumento = $("#form-master [name=seriedocumento]");
        var seriedocumento = $seriedocumento.val();
        
        if (seriedocumento==="NV"){
            $("#btn-timbrar").attr("disabled", true);
        } else {
            $("#btn-timbrar").attr("disabled", false);
        }
    };

    detalles.anteriorMaestroValores = function() {
        var $flventadevolucion = $("#form-master [name=flventadevolucion]");
        var flventadevolucion = $flventadevolucion.val();

        return usuario.compania+"|"+flventadevolucion;
        
        var $seriedocumento = $("#form-master [name=seriedocumento]");
        var seriedocumento = $seriedocumento.val();
        
        if (seriedocumento==="NV"){
            $("#btn-timbrar").attr("disabled", true);
        } else {
            $("#btn-timbrar").attr("disabled", false);
        }
    };

    detalles.siguienteMaestroValores = function() {
        var $flventadevolucion = $("#form-master [name=flventadevolucion]");
        var flventadevolucion = $flventadevolucion.val();

        return usuario.compania+"|"+flventadevolucion;
        
        var $seriedocumento = $("#form-master [name=seriedocumento]");
        var seriedocumento = $seriedocumento.val();
        
        if (seriedocumento==="NV"){
            $("#btn-timbrar").attr("disabled", true);
        } else {
            $("#btn-timbrar").attr("disabled", false);
        }
    };

    detalles.ultimoMaestroValores = function() {
        return usuario.compania+"|0";
        
        var $seriedocumento = $("#form-master [name=seriedocumento]");
        var seriedocumento = $seriedocumento.val();
        
        if (seriedocumento==="NV"){
            $("#btn-timbrar").attr("disabled", true);
        } else {
            $("#btn-timbrar").attr("disabled", false);
        }
    };

    detalles.cargaMaestro = function() {
        var _this = this;

        _this.ultimoMaestro();
        
        var $seriedocumento = $("#form-master [name=seriedocumento]");
        var seriedocumento = $seriedocumento.val();
        
        if (seriedocumento==="NV"){
            $("#btn-timbrar").attr("disabled", true);
        } else {
            $("#btn-timbrar").attr("disabled", false);
        }
    };

    detalles.initialize = function() {
        var $nombre = $("#form-master [name=nombre]");
        var $cliente = $("#form-master [name=cliente]");
        $cliente.keypress(function(e) {
            if (e.keyCode===13) {
                var aceptar = function (record) {
                    $cliente.select();
                    $cliente.focus();
                };
                var complete = function (record) {
                    $nombre.val(record.nombre);
                };
                buscarCliente($cliente.val(), complete, aceptar);
            }
        });
        
        ////////////////////////////////////////////////////////////////////////        
        var $almacen = $("#form-master [name=almacen]");
        var $nombrealmacen = $("#form-master [name=nombrealmacen]");
        
        $almacen.keypress(function(e) {
            if (e.keyCode===13) {
                var $notify = $("#notificacion");
                
                var completeA = function(record) {
                    $almacen.val(record.almacen);
                    $nombrealmacen.val(record.descripcion);
                };
                var errorA = function(response) {
                    if (response.exception.indexOf("WebException")!==-1) {
                        notify_warning(response.mensaje, $notify);
                    } else {
                        notify_error(response.exception, $notify);
                    }
                };
                autoBusquedaAlmacen($almacen, completeA, errorA);                
            }
        });
        ////////////////////////////////////////////////////////////////////////

        var $codigo = $("#form-detail [name=codigo]");
        var documento = $("#form-master [name=documento]");

        var complete = function(record) {
            _detalles.tengoProducto(record);
        };
        autoBusquedaCodigoDevolucionVenta($codigo, documento, complete);

        var $cantidad = $("#form-detail [name=cantidad]");
        $cantidad.keydown(function(e) {
            var key = e.keyCode;
            switch(key) {
                case 13:
                    _detalles.guardarDetalle();
                    return false;
                case 27:
                    _detalles.limpiarDetalle();
                    return false;
            }
        });

        notify_info("Listo.");
    };

    detalles.agregarMaestroInit = function() {
        var $cliente = $("#form-agregar [name=cliente]");
        var $nombre = $("#form-agregar [name=nombre]");

        var $notify = $("#agregar-notificacion");
        
        $cliente.keypress(function(e) {
            if (e.keyCode===13) {
                var $notify = $("#notificacion");
                
                var completeC = function(record) {
                    $cliente.val(record.cliente);
                    $nombre.val(record.nombre);
                };
                var errorC = function(response) {
                    if (response.exception.indexOf("WebException")!==-1) {
                        notify_warning(response.mensaje, $notify);
                    } else {
                        notify_error(response.exception, $notify);
                    }
                };
                autoBuscarCliente($cliente, completeC, errorC);                
            }
        });
        
        ////////////////////////////////////////////////////////////////////////
        var $seriedocumento = $("#form-agregar [name=seriedocumento]");
        var $documento = $("#form-agregar [name=documento]"); 
        var $clienteI = $("#form-agregar [name=cliente]");
        
        $seriedocumento.keypress(function(e) {
            if (e.keyCode===13) {
                var $notify = $("#notificacion");
                
                var completeD = function(record) {
                    $seriedocumento.val(record.flpedido);
                    $documento.val(record.documento);
                };
                var errorD = function(response) {
                    if (response.exception.indexOf("WebException")!==-1) {
                        notify_warning(response.mensaje, $notify);
                    } else {
                        notify_error(response.exception, $notify);
                    }
                };
                autoBuscarVenta($seriedocumento, $clienteI, completeD, errorD);                
            }
        });
        
        ////////////////////////////////////////////////////////////////////////        
        var $almacen = $("#form-agregar [name=almacen]");
        var $nombrealmacen = $("#form-agregar [name=nombrealmacen]");
        
        $almacen.keypress(function(e) {
            if (e.keyCode===13) {
                var $notify = $("#notificacion");
                
                var completeA = function(record) {
                    $almacen.val(record.almacen);
                    $nombrealmacen.val(record.descripcion);
                };
                var errorA = function(response) {
                    if (response.exception.indexOf("WebException")!==-1) {
                        notify_warning(response.mensaje, $notify);
                    } else {
                        notify_error(response.exception, $notify);
                    }
                };
                autoBusquedaAlmacen($almacen, completeA, errorA);                
            }
        });
        ////////////////////////////////////////////////////////////////////////
        
    };

    detalles.agregarMaestroValores = function(valores) {
        valores["compania"] = usuario.compania;
        valores["usuario"] = usuario.usuario;
    };

    detalles.obtenRegistroMaestro = function() {
        var valores = getValoresForma("#form-master");
        return valores;
    };

    detalles.capturarDetallesWhere = function(rowdata) {
        return "compania = '"+rowdata.compania+"' AND flventadevolucion = "+rowdata.flventadevolucion;
    };

    detalles.capturarDetallesOrder = function(rowdata) {
        return "codigo";
    };

    detalles.capturarDetallesOnError = function(response) {
        // Solo el notify para que no aparezca el dialogo
        if (response.exception.indexOf("WebException")!==-1) {
            //precaucion(response.mensaje, onAceptar);
            notify_warning(response.mensaje);
        } else {
            //error(response.exception, onAceptar);
            notify_error(response.exception);
        }
    };

    detalles.capturarDetallesOnComplete = function(response) {
        _detalles.sourceDetalle.localdata = response;

        var $grid = $("#grid-detail");
        $grid.jqxGrid("updatebounddata", "cells");

        _detalles.limpiarDetalle();

        notify_info("Listo.");
    };

    detalles.limpiarDetalleInit = function() {
        $("#form-detail [name=codigo]").focus();
    };

    detalles.guardarMaestroValores = function(valores) {
        valores["compania"] = usuario.compania;
        valores["usuario"] = usuario.usuario;

        valores["descripcion"] = "Devolucion: "+valores.flventadevolucion+" ["+valores.referencia+"]";
    };

    detalles.guardarMaestroConfirmadoOnComplete = function(response) {
        pasaValoresForma("#form-master", response);
        notify_info("Listo.");
    };

    detalles.borrarMaestroConfirmadoOnComplete = function(response) {
        _detalles.permiteCaptura(response);

        pasaValoresForma("#form-master", response);
        notify_info("Listo.");
    };

    detalles.finalizarMaestroConfirmadoOnComplete = function(response) {
        _detalles.permiteCaptura(response);

        pasaValoresForma("#form-master", response);
        notify_info("Listo.");

        mensaje("<b>Devolucion finalizada correctamente.</b>");
        
        var $seriedocumento = $("#form-master [name=seriedocumento]");
        var seriedocumento = $seriedocumento.val();
        
        if (seriedocumento==="NV"){
            $("#btn-timbrar").attr("disabled", true);
        } else {
            $("#btn-timbrar").attr("disabled", false);
        }
    };

    detalles.imprimirMaestro = function() {
        var $flventadevolucion = $("#form-master [name=flventadevolucion]");
        var flventadevolucion = $flventadevolucion.val();

        var opciones = [
            {nombre: "DevolucionVenta", funcion: "ejecutaReporte('DevolucionVenta','compania="+usuario.compania+"&flventadevolucion="+flventadevolucion+"'); return false;"}
        ];
        abreOpciones("Reportes de Devoluciones Venta", opciones);
    };

    detalles.tengoProducto = function(record) {
        $("#form-detail [name=codigo]").val(record.codigo);
        $("#form-detail [name=clave]").val(record.clave);
        $("#form-detail [name=descripcion]").val(record.descripcion);
        $("#form-detail [name=precio]").val(record.precio);
        $("#form-detail [name=priva]").val(record.priva);
        

        var $flventadevolucion = $("#form-master [name=flventadevolucion]");
        var flventadevolucion = $flventadevolucion.val();
        
        var $documento = $("#form-master [name=documento]");
        var documento = $documento.val();

        var $cantidad = $("#form-detail [name=cantidad]");
        $cantidad.val("1");

        var onAceptar = function() {
            $cantidad.select();
            $cantidad.focus();

            notify_info("Listo.");
        };
        var onFail = function(err) {
            var msg = "Error al ejecutar la accion en el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
            notify_error(msg);
        };
        var onError = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                if (response.mensaje.indexOf("No existe este registro")!==-1) {
                    onAceptar();
                } else {
                    precaucion(response.mensaje, onAceptar);
                    notify_warning(response.mensaje);
                }
            } else {
                error(response.exception, onAceptar);
                notify_error(response.exception);
            }
        };
        var onComplete = function(response) {
            $cantidad.val(response.cantidad);

            onAceptar();
        };
        notify_secondary("Buscando el registro de detalle ...");
        registro(_detalles.registroDetalle, usuario.compania+"|"+flventadevolucion+"|"+record.codigo,
            onComplete, onError, onFail);
    };

    detalles.guardarDetalleValores = function(valores) {
        var $flventadevolucion = $("#form-master [name=flventadevolucion]");
        var flventadevolucion = $flventadevolucion.val();

        valores["compania"] = usuario.compania;
        valores["flventadevolucion"] = flventadevolucion;
    };

    detalles.guardarDetalleOnComplete = function(response) {
        var $grid = $("#grid-detail");
        var rowdata = response;

        var _rowdata = $grid.jqxGrid("getrowdatabyid", rowdata.codigo);
        if (_rowdata) {
            var commit = $grid.jqxGrid("updaterow", rowdata.codigo, rowdata);
            $grid.jqxGrid("ensurerowvisible", _rowdata.boundindex);
        } else {
            var commit = $grid.jqxGrid("addrow", rowdata.codigo, rowdata, "first");
            $grid.jqxGrid("ensurerowvisible", 0);
        }
        $grid.jqxGrid("clearselection");

        _detalles.limpiarDetalle();
    };

    detalles.initCaptura();

    _detalles = detalles;
}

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
        if(entity == "AlmacenDAO"){
            $clave.val(response[0].almacen);
            $claveDescripcion.val(response[0].descripcion);
        }
    };
    var where = "", orden = "";        
    if(entity == "AlmacenDAO"){
        where = "compania = '"+usuario.compania+"' AND almacen = '"+$clave.val()+"'";
        orden = "almacen"
    }
    
    lista("mx.com.quezada.web.dao.entity."+entity, where, orden,
        onCompleteII, onErrorII, onFailII);
};

function timbrarDevolucion(){
    var $uuid = $("#form-master [name=uuid]");
    var uuid = $uuid.val();
    
    if (uuid!=""){
        precaucion("Esta Devolucion ya esta timbrada.", onAceptar);
        notify_warning("Esta Devolucion ya esta timbrada.");
    } else {
        var $flventadevolucion = $("#form-master [name=flventadevolucion]");
        var flventadevolucion = $flventadevolucion.val();
        var devoluciones = flventadevolucion;

        var onAceptar = function() {
            generarCfdiDevolucionConfirmado(devoluciones);
        };
        pregunta("&iquest;Esta seguro de facturar estas devoluciones <b>"+devoluciones+"</b>?", onAceptar);
    }   
}

function generarCfdiDevolucionConfirmado(devoluciones){
    var $cliente = $("#form-master [name=cliente]");
    var cliente = $cliente.val();
        
    var $btn = $("#btn-timbrar");

    var valores = {
        compania: usuario.compania,
        cliente: cliente,
        devoluciones: devoluciones
    };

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

        //var params = "compania="+usuario.compania+"&uuid="+response.uuid;
        //top.location = "/pmna/Reporteador?reporte=Cfdi&"+params;

        notify_info("Listo.");
    };
    notify_secondary("Timbrando la Devolucion ...");
    accion("mx.com.quezada.web.dao.entity.CfdiDAO", "generaDevolucionesCFDI", JSON.stringify(valores),
        onComplete, onError, onFail);
}
