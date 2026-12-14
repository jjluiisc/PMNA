
function initCaptura() {
    var _detalles;
    var detalles = new maestroDetalleABC();
    detalles.registroMaestro = "com.atcloud.erp.dao.entity.TraspasoDAO";
    detalles.agregarMaestroHTML = "/erp/view/diario/traspasos-agregar.html";
    detalles.registroDetalle = "com.atcloud.erp.dao.entity.TraspasoDetalleDAO";
    detalles.sourceDetalle = [];

    detalles.initGrid = function() {
        var _this = this;

        var parametros = {
            datafields: [
                {name: "compania", type: "string"},
                {name: "fltraspaso", type: "int"},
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
            $("#form-master [name=sucursal_razonsocial]").val(record.razonsocial);
        };
        buscarSucursal(response.sucursal, complete);
    };

    detalles.primeroMaestroValores = function() {
        return usuario.compania+"|0";
    };

    detalles.anteriorMaestroValores = function() {
        var $fltraspaso = $("#form-master [name=fltraspaso]");
        var fltraspaso = $fltraspaso.val();

        return usuario.compania+"|"+fltraspaso;
    };

    detalles.siguienteMaestroValores = function() {
        var $fltraspaso = $("#form-master [name=fltraspaso]");
        var fltraspaso = $fltraspaso.val();

        return usuario.compania+"|"+fltraspaso;
    };

    detalles.ultimoMaestroValores = function() {
        return usuario.compania+"|0";
    };

    detalles.cargaMaestro = function() {
        var _this = this;

        _this.ultimoMaestro();
    };

    detalles.initialize = function() {
        var $sucursal_razonsocial = $("#form-master [name=sucursal_razonsocial]");
        var $sucursal = $("#form-master [name=sucursal]");
        $sucursal.keypress(function(e) {
            if (e.keyCode===13) {
                var aceptar = function (record) {
                    $sucursal.select();
                    $sucursal.focus();
                };
                var complete = function (record) {
                    $sucursal_razonsocial.val(record.razonsocial);
                };
                buscarSucursal($sucursal.val(), complete, aceptar);
            }
        });

        var $codigo = $("#form-detail [name=codigo]");

        var complete = function(record) {
            _detalles.tengoProducto(record);
        };
        autoBusquedaCodigo($codigo, complete);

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
        var $sucursal = $("#form-agregar [name=sucursal]");
        var $sucursal_razonsocial = $("#form-agregar [name=sucursal_razonsocial]");

        var $notify = $("#agregar-notificacion");

        var complete = function(record) {
            $sucursal.val(record.sucursal);
            $sucursal_razonsocial.val(record.razonsocial);
        };
        var error = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje, $notify);
            } else {
                notify_error(response.exception, $notify);
            }
        };
        autoBusquedaSucursal($sucursal, complete, error);
    };

    detalles.agregarMaestroValidar = function($notify) {
        var enviarecibe = $("#form-agregar [name=enviarecibe]:checked").val();
        if (!enviarecibe) {
            notify_error("Debe de seleccionar al tipo de traspaso.", $notify);
            return false;
        }

        var $form = $("#form-agregar");

        var pass = validaDatosForma($form);
        if (!pass) {
            notify_error("Hay errores con los datos, favor de corregirlos.", $notify);
            return false;
        }

        return true;
    };

    detalles.agregarMaestroValores = function(valores) {
        valores["compania"] = usuario.compania;
        valores["usuario"] = usuario.usuario;

        valores["enviarecibe"] = $("#form-agregar [name=enviarecibe]:checked").val();
    };

    detalles.obtenRegistroMaestro = function() {
        var valores = getValoresForma("#form-master");
        return valores;
    };

    detalles.capturarDetallesWhere = function(rowdata) {
        return "compania = '"+rowdata.compania+"' AND fltraspaso = "+rowdata.fltraspaso;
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

        valores["descripcion"] = "Traspaso: "+valores.fltraspaso+" ["+valores.referencia+"]";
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

        mensaje("<b>Traspaso finalizado correctamente.</b>");
    };

    detalles.imprimirMaestro = function() {
        var $fltraspaso = $("#form-master [name=fltraspaso]");
        var fltraspaso = $fltraspaso.val();

        var opciones = [
            {nombre: "Traspaso", funcion: "ejecutaReporte('Traspaso','compania="+usuario.compania+"&fltraspaso="+fltraspaso+"'); return false;"}
        ];
        abreOpciones("Reportes de Traspasoes", opciones);
    };

    detalles.tengoProducto = function(record) {
        $("#form-detail [name=codigo]").val(record.codigo);
        $("#form-detail [name=descripcion]").val(record.descripcion);

        var $fltraspaso = $("#form-master [name=fltraspaso]");
        var fltraspaso = $fltraspaso.val();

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
        registro(_detalles.registroDetalle, usuario.compania+"|"+fltraspaso+"|"+record.codigo,
            onComplete, onError, onFail);
    };

    detalles.guardarDetalleValores = function(valores) {
        var $fltraspaso = $("#form-master [name=fltraspaso]");
        var fltraspaso = $fltraspaso.val();

        valores["compania"] = usuario.compania;
        valores["fltraspaso"] = fltraspaso;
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
