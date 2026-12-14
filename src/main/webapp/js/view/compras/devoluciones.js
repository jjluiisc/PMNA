
function initCaptura() {
    var _detalles;
    var detalles = new maestroDetalleABC();
    detalles.registroMaestro = "mx.com.quezada.web.dao.entity.DevolucionDAO";
    detalles.agregarMaestroHTML = "/view/compras/devoluciones-agregar.html";
    detalles.registroDetalle = "mx.com.quezada.web.dao.entity.DevolucionDetalleDAO";
    detalles.sourceDetalle = [];

    detalles.initGrid = function() {
        var _this = this;

        var parametros = {
            datafields: [
                {name: "compania", type: "string"},
                {name: "fldevolucion", type: "int"},
                {name: "codigo", type: "string"},
                {name: "descripcion", type: "string"},
                {name: "cantidad", type: "number"},
                {name: "costo", type: "number"},
                {name: "importe", type: "number"},
                {name: "prdescuento", type: "number"},
                {name: "descuento", type: "number"},
                {name: "priva", type: "number"},
                {name: "iva", type: "number"},
                {name: "total", type: "number"},
                {name: "femodificacion", type: "string"}
            ],
            columns: [
                {text: "Codigo", datafield: "codigo", width: "15%"},
                {text: "Descripci&oacute;n", datafield: "descripcion", width: "35%"},
                {text: "Cantidad", datafield: "cantidad", cellsalign: "right", width: "15%"},
                {text: "Costo", datafield: "costo", cellsalign: "right", cellsformat: "c2", width: "10%"},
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
    };

    detalles.pasaValoresMaestro = function(response) {
        pasaValoresForma("#form-master", response);

        var complete = function(record) {
            $("#form-master [name=proveedor_razonsocial]").val(record.razonsocial);
        };
        buscarProveedor(response.proveedor, complete);
        
        ///////////////////////////////////////////////////////////
        var $almacen = $("#form-master [name=almacen]");
        var $nombrealmacen = $("#form-master [name=nombrealmacen]");
        busquedaReferencias("AlmacenDAO", $almacen, $nombrealmacen);
        ///////////////////////////////////////////////////////////
    };

    detalles.primeroMaestroValores = function() {
        return usuario.compania+"|0";
    };

    detalles.anteriorMaestroValores = function() {
        var $fldevolucion = $("#form-master [name=fldevolucion]");
        var fldevolucion = $fldevolucion.val();

        return usuario.compania+"|"+fldevolucion;
    };

    detalles.siguienteMaestroValores = function() {
        var $fldevolucion = $("#form-master [name=fldevolucion]");
        var fldevolucion = $fldevolucion.val();

        return usuario.compania+"|"+fldevolucion;
    };

    detalles.ultimoMaestroValores = function() {
        return usuario.compania+"|0";
    };

    detalles.cargaMaestro = function() {
        var _this = this;

        _this.ultimoMaestro();
    };

    detalles.initialize = function() {
        var $proveedor_razonsocial = $("#form-master [name=proveedor_razonsocial]");
        var $proveedor = $("#form-master [name=proveedor]");
        $proveedor.keypress(function(e) {
            if (e.keyCode===13) {
                var aceptar = function (record) {
                    $proveedor.select();
                    $proveedor.focus();
                };
                var complete = function (record) {
                    $proveedor_razonsocial.val(record.razonsocial);
                };
                buscarProveedor($proveedor.val(), complete, aceptar);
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
        var referencia = $("#form-master [name=referencia]");

        var complete = function(record) {
            _detalles.tengoProducto(record);
        };
        autoBusquedaCodigoDevolucion($codigo, referencia, complete);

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
        var $proveedor = $("#form-agregar [name=proveedor]");
        var $proveedor_razonsocial = $("#form-agregar [name=proveedor_razonsocial]");
        
        var $flrecepcion = $("#form-agregar [name=flrecepcion]");
        var $recepcion_fecha = $("#form-agregar [name=recepcion_fecha]");

        var $notify = $("#agregar-notificacion");
        
        $flrecepcion.keypress(function(e) {
            if (e.keyCode===13) {
                var onComplete = function(record) {
                    $flrecepcion.val(record.flrecepcion);
                    $recepcion_fecha.val(record.femodificacion);

                    $proveedor.val(record.proveedor);
                    var onCompleteII = function(record) {
                        $proveedor_razonsocial.val(record.razonsocial);
                    };
                    buscarProveedor(record.proveedor, onCompleteII);
                };
                var onError = function(error) {
                    notify_error(error.mensaje, $notify);
                };
                busquedaRecepciones("status = 'FI' ", onComplete, onError);
            }
        });
        
        ////////////////////////////////////////////////////////////////////////

        var complete = function(record) {
            $proveedor.val(record.proveedor);
            $proveedor_razonsocial.val(record.razonsocial);
        };
        var error = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje, $notify);
            } else {
                notify_error(response.exception, $notify);
            }
        };
        autoBusquedaProveedor($proveedor, complete, error);
        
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
        return "compania = '"+rowdata.compania+"' AND fldevolucion = "+rowdata.fldevolucion;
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

        valores["descripcion"] = "Devolucion: "+valores.fldevolucion+" ["+valores.referencia+"]";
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
    };

    detalles.imprimirMaestro = function() {
        var $fldevolucion = $("#form-master [name=fldevolucion]");
        var fldevolucion = $fldevolucion.val();

        var opciones = [
            {nombre: "Devolucion", funcion: "ejecutaReporte('Devolucion','compania="+usuario.compania+"&fldevolucion="+fldevolucion+"'); return false;"}
        ];
        abreOpciones("Reportes de Devoluciones", opciones);
    };

    detalles.tengoProducto = function(record) {
        $("#form-detail [name=codigo]").val(record.codigo);
        $("#form-detail [name=descripcion]").val(record.descripcion);
        $("#form-detail [name=costo]").val(record.costopromedio);
        

        var $fldevolucion = $("#form-master [name=fldevolucion]");
        var fldevolucion = $fldevolucion.val();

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
        registro(_detalles.registroDetalle, usuario.compania+"|"+fldevolucion+"|"+record.codigo,
            onComplete, onError, onFail);
    };

    detalles.guardarDetalleValores = function(valores) {
        var $fldevolucion = $("#form-master [name=fldevolucion]");
        var fldevolucion = $fldevolucion.val();

        valores["compania"] = usuario.compania;
        valores["fldevolucion"] = fldevolucion;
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