
function initCaptura() {
    var _cuentaporcobrar = new cuentaporcobrar();

    _cuentaporcobrar.$cliente = $("#form-master [name=cliente]");
    _cuentaporcobrar.registroMaestro = "mx.com.quezada.web.dao.entity.CuentaPorCobrarPagoDAO";
    _cuentaporcobrar.sourceMaster = [];
    _cuentaporcobrar.sourceDetail = [];

    _cuentaporcobrar.initialize();
}

function cuentaporcobrar() {
}

cuentaporcobrar.prototype.initialize = function() {
    var _this = this;

    $("#btn-pago").click(function() {
        _this.pagoDialogo();
    });
    $("#btn-cfdi").click(function() {
        _this.cfdiPagos();
    });
    $("#btn-detail-borrar").click(function() {
        _this.borrarDetalle();
    });
    $("#btn-detail-pagar").click(function() {
        _this.pagarDetalle();
    });

    var complete = function(record) {
        _this.datosCliente(record);
    };
    autoBusquedaCliente(_this.$cliente, complete);

    _this.initGrid();

    notify_info("Listo.");
};

cuentaporcobrar.prototype.initGrid = function() {
    var _this = this;

    _this.initGridMaestro();
    _this.initGridDetalle();
};

cuentaporcobrar.prototype.initGridMaestro = function() {
    var _this = this;

    var parametros = {
        datafields: [
            {name: "compania", type: "string"},
            {name: "cliente", type: "string"},
            {name: "documento", type: "string"},
            {name: "fecha", type: "string"},
            {name: "vencimiento", type: "string"},
            {name: "total", type: "number"},
            {name: "pagado", type: "number"},
            {name: "saldo", type: "number"}
        ],
        columns: [
            {text: "Documento", datafield: "documento", width: "15%"},
            {text: "Fecha", datafield: "fecha", width: "20%"},
            {text: "Vencimiento", datafield: "vencimiento", width: "20%"},
            {text: "Total", datafield: "total", cellsalign: "right", cellsformat: "c2", width: "15%"},
            {text: "Pagado", datafield: "pagado", cellsalign: "right", cellsformat: "c2", width: "15%"},
            {text: "Saldo", datafield: "saldo", cellsalign: "right", cellsformat: "c2", width: "15%"}
        ]
    };

    _this.sourceMaster = {
        localdata: [],
        id: "documento",
        datafields: parametros.datafields,
        datatype: "array"
    };
    var dataAdapter = new $.jqx.dataAdapter(_this.sourceMaster);
    var $grid = $("#grid-master");
    $grid.jqxGrid({
        width: "100%",
        height: 200,
        altrows: true,
        sortable: true,
        source: dataAdapter,
        columns: parametros.columns
    });
    $grid.on("rowselect", function (event) {
        var selectedrowindex = event.args.rowindex;
        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

        _this.buscaPagos(rowdata);
    });
};

cuentaporcobrar.prototype.initGridDetalle = function() {
    var _this = this;

    var parametros = {
        datafields: [
            {name: "compania", type: "string"},
            {name: "cliente", type: "string"},
            {name: "documento", type: "string"},
            {name: "idpago", type: "nomber"},
            {name: "fepago", type: "string"},
            {name: "saldoinicial", type: "number"},
            {name: "pago", type: "number"},
            {name: "aplicado", type: "number"},
            {name: "saldo", type: "number"},
            {name: "fecreacion", type: "string"},
            {name: "usuario", type: "string"},
            {name: "uuid", type: "string"}
        ],
        columns: [
            {text: "Documento", datafield: "documento", width: "20%"},
            {text: "#Pago", datafield: "idpago", width: "15%"},
            {text: "F.Pago", datafield: "fepago", width: "20%"},
            {text: "S.Inicial", datafield: "saldoinicial", cellsalign: "right", cellsformat: "c2", width: "15%"},
            {text: "Pago", datafield: "pago", cellsalign: "right", cellsformat: "c2", width: "15%"},
            {text: "Saldo", datafield: "saldo", cellsalign: "right", cellsformat: "c2", width: "15%"}
        ]
    };

    _this.sourceDetail = {
        localdata: [],
        id: "idpago",
        datafields: parametros.datafields,
        datatype: "array"
    };
    var dataAdapter = new $.jqx.dataAdapter(_this.sourceDetail);
    var $grid = $("#grid-detail");
    $grid.jqxGrid({
        width: "100%",
        height: 200,
        altrows: true,
        sortable: true,
        source: dataAdapter,
        columns: parametros.columns
    });
};

cuentaporcobrar.prototype.ponDatosCliente = function(record) {
    pasaValoresForma("#form-master", record);

    $("#form-master [name=saldo]").val(formatMoney(record.saldo));
    $("#form-master [name=limitecredito]").val(formatMoney(record.limitecredito));
};

cuentaporcobrar.prototype.datosCliente = function(record) {
    var _this = this;

    _this.ponDatosCliente(record);
    _this.limpiaPagos();
    _this.buscaCuentasPorCobrar(record);
};

cuentaporcobrar.prototype.actualizaCliente = function() {
    var _this = this;

    var cliente = _this.$cliente.val();

    var onComplete = function(record) {
        _this.ponDatosCliente(record);
    };
    var onAceptar = function() {
    };
    buscarCliente(cliente, onComplete, onAceptar);
};

cuentaporcobrar.prototype.limpiaCuentasPorCobrar = function() {
    var _this = this;

    _this.sourceMaster.localdata = [];

    var $grid = $("#grid-master");
    $grid.jqxGrid("clear");
    $grid.jqxGrid("clearselection");
};

cuentaporcobrar.prototype.limpiaPagos = function() {
    var _this = this;

    _this.sourceDetail.localdata = [];

    var $grid = $("#grid-detail");
    $grid.jqxGrid("clear");
    $grid.jqxGrid("clearselection");
};

cuentaporcobrar.prototype.buscaCuentasPorCobrar = function(record) {
    var _this = this;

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
        _this.limpiaCuentasPorCobrar();
    };
    var onComplete = function(response) {
        _this.sourceMaster.localdata = response;

        var dataAdapter = new $.jqx.dataAdapter(_this.sourceMaster);

        var $grid = $("#grid-master");
        $grid.jqxGrid("source", dataAdapter);
        $grid.jqxGrid("clearselection");

        notify_info("Listo.");
    };

    var hoy = getISODateTime().substring(0,10);
    var where = "compania = '"+usuario.compania+"' AND cliente = '"+record.cliente+"' AND (saldo > 0.0 OR fecha >= '"+hoy+"')";

    notify_secondary("Buscando Cuentas por Cobrar ...");
    lista("mx.com.quezada.web.dao.entity.CuentaPorCobrarDAO", where, "fecha",
        onComplete, onError, onFail);
};

cuentaporcobrar.prototype.buscaPagos = function(rowdata) {
    var _this = this;

    var onAceptar = function() {
    };
    var onFail = function(err) {
        var msg = "Error al buscar los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(msg);
    };
    var onError = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            //precaucion(response.mensaje, onAceptar);
            notify_warning(response.mensaje);
        } else {
            error(response.exception, onAceptar);
            notify_error(response.exception);
        }
        _this.limpiaPagos();
    };
    var onComplete = function(response) {
        _this.sourceDetail.localdata = response;

        var $grid = $("#grid-detail");
        $grid.jqxGrid("updatebounddata", "cells");
        $grid.jqxGrid("clearselection");

        notify_info("Listo.");
    };
    notify_info("Buscando los registros ...");
    lista(_this.registroMaestro, "compania = '"+usuario.compania+"' AND cliente = '"+rowdata.cliente
        +"' AND documento = '"+rowdata.documento+"'", "idpago DESC",
        onComplete, onError, onFail);
};

cuentaporcobrar.prototype.actualizaSaldoDocumento = function(rowdata) {
    var _this = this;

    var onAceptar = function() {
    };
    var onFail = function(err) {
        var mensaje = "Error al buscar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(mensaje);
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
        var $grid = $("#grid-master");

        var _rowdata = $grid.jqxGrid("getrowdatabyid", response.documento);
        if (_rowdata) {
            var commit = $grid.jqxGrid("updaterow", _rowdata.documento, response);
            $grid.jqxGrid("ensurerowvisible", _rowdata.boundindex);
        }
    };
    notify_secondary("Buscando el registro ...");
    registro("com.atcloud.erp.dao.entity.CuentaPorCobrarDAO", rowdata.compania+"|"+rowdata.cliente+"|"+rowdata.documento,
        onComplete, onError, onFail);
};

cuentaporcobrar.prototype.borrarDetalle = function() {
    var _this = this;

    var $grid = $("#grid-detail");
    var selectedrowindex = $grid.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        notify_warning("Debe de seleccionar un rengl&oacute;n.");
        return;
    }

    var valores = $grid.jqxGrid("getrowdata", selectedrowindex);

    var onAceptar = function() {
        _this.borrarDetalleConfirmado(selectedrowindex, valores);
    };
    pregunta("&iquest;Esta seguro de borrar este pago <b>"+valores.idpago+" ["
            +formatMoney(valores.pago)+"]</b>?", onAceptar);
};

cuentaporcobrar.prototype.borrarDetalleConfirmado = function(selectedrowindex, valores) {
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
        var $grid = $("#grid-detail");

        var rowid = $grid.jqxGrid("getrowid", selectedrowindex);
        var commit = $grid.jqxGrid("deleterow", rowid);
        $grid.jqxGrid("ensurerowvisible", 0);
        $grid.jqxGrid("clearselection");

        _this.actualizaCliente();
    };
    notify_secondary("Borrando el registro de detalle ...");
    accion(_this.registroMaestro, "borra", JSON.stringify(valores),
        onComplete, onError, onFail);
};

cuentaporcobrar.prototype.pagoDialogo = function() {
    var _this = this;

    var $cliente = $("#form-master [name=cliente]");
    var cliente = $cliente.val();
    if (cliente==="") {
        $cliente.focus();
        notify_warning("Debe de seleccionar el Cliente primero.");
        return;
    }

    var rowdata = getValoresForma("#form-master");

    var onComplete = function(response) {
        var $content = $(response);

        var valores;

        var aceptar = function() {
            var $form = $("#form-pago");
            var pass = validaDatosForma($form);
            if (!pass) {
                notify_error("Hay errores con los datos, favor de corregirlos.", $notify);
                return;
            }

            //myModal.hide();
            $modalDialog3.modal("hide");

            valores = getValoresForma("#form-pago");
        };

        var $buttonAceptar = $("<button type=\"button\" class=\"btn btn-outline-success\">Aceptar</button>");
        $buttonAceptar.click(function() {
            aceptar();
        });
        var $buttonCancelar = $("<button type=\"button\" class=\"btn btn-outline-secondary\">Cancelar</button>");
        $buttonCancelar.click(function() {
            //myModal.hide();
            $modalDialog3.modal("hide");

            valores = undefined;
        });

        $("#modalDialog3Label").html("Pagar");
        $("#modalDialog3Document").addClass("modal-lg");
        $("#modalDialog3Header").removeClass();
        $("#modalDialog3Header").addClass("modal-header bg-info text-white");
        $("#modalDialog3Body").empty();
        $("#modalDialog3Body").append($content);
        $("#modalDialog3Footer").empty();
        $("#modalDialog3Footer").append($buttonCancelar);
        $("#modalDialog3Footer").append($buttonAceptar);

        _this.initGridPagos();

        var $cliente = $("#form-pago [name=cliente]");
        $cliente.val(rowdata.cliente);
        var $razonsocial = $("#form-pago [name=nombre]");
        $razonsocial.val(rowdata.nombre);
        var $numoperacion = $("#form-pago [name=numoperacion]");

        var $documento = $("#form-pago [name=documento]");
        $documento.keypress(function(e) {
            if (e.keyCode===13) {
                var aceptar = function (record) {
                    $documento.select();
                    $documento.focus();
                };
                var complete = function (record) {
                    console.log(record);
                };
                _this.buscarDocumentoPago(rowdata, $documento, complete, aceptar);
            }
        });
        var $documento = $("#form-pago [name=documento]");
        $documento.keypress(function(e) {
            if (e.keyCode===13) {
                _this.buscarDocumentoPago(rowdata, $documento);
            }
        });
        var $pagod = $("#form-pago [name=pagod]");
        $pagod.keypress(function(e) {
            if (e.keyCode===13) {
                _this.aceptaPagoDocumento(rowdata, $pagod);
            }
        });

        $("#form-pago [name=formapago]").change(function(e) {
            var formapago = $("#form-pago [name=formapago]:checked").val();
            var $capturadatos = $("#captura-datos");
            $capturadatos.addClass("invisible");
            if (formapago==="TB"||formapago==="NC") {
                $capturadatos.removeClass("invisible");
                $numoperacion.focus();
            }
        });

        var $notify = $("#pago-notificacion");
        notify_info("Listo.", $notify);

        $modalDialog3.unbind("shown.bs.modal");
        $modalDialog3.on("shown.bs.modal", function () {
            //_this.pagarDetalleDialogoInit();
        });
        $modalDialog3.unbind("hidden.bs.modal");
        $modalDialog3.on("hidden.bs.modal", function() {
            if (valores)
                _this.pagarGuardar(valores);
        });
        var options = {
            keyboard: false,
            backdrop: "static"
        };
        //var myModal = new bootstrap.Modal($modalDialog3, options);
        //myModal.show();
        $modalDialog3.modal({
            backdrop: "static"
        });
        
    };

    loadPage("/view/ventas/cuentaporpagar-pago.html", onComplete);
};

cuentaporcobrar.prototype.initGridPagos = function() {
    var _this = this;

    var parametros = {
        datafields: [
            {name: "compania", type: "string"},
            {name: "cliente", type: "string"},
            {name: "documento", type: "string"},
            {name: "fedocumento", type: "string"},
            {name: "fevencimiento", type: "string"},
            {name: "total", type: "number"},
            {name: "pagado", type: "number"},
            {name: "saldo", type: "number"},
            {name: "pagod", type: "number"}
        ],
        columns: [
            {text: "Documento", datafield: "documento", width: "20%"},
            {text: "Vencimiento", datafield: "fevencimiento", width: "20%"},
            {text: "Total", datafield: "total", cellsalign: "right", cellsformat: "c2", width: "15%"},
            {text: "Pagado", datafield: "pagado", cellsalign: "right", cellsformat: "c2", width: "15%"},
            {text: "Saldo", datafield: "saldo", cellsalign: "right", cellsformat: "c2", width: "15%"},
            {text: "Pago", datafield: "pagod", cellsalign: "right", cellsformat: "c2", width: "15%",
                aggregates: [
                    {"T":
                        function (aggregatedValue, currentValue) {
                            return aggregatedValue+currentValue;
                        }
                    }
                ],
                aggregatesrenderer: function (aggregates, column, element, summaryData) {
                    var renderstring = "<div class='jqx-widget-content style='float: left; width: 100%; height: 100%;'>";
                    $.each(aggregates, function (key, value) {
                        var name = key==="T" ? "" : key+":";
                        var margin = key==="T" ? "margin-top" : "margin-bottom";
                        renderstring += '<div style="position: relative; '+margin+': 6px; margin-left: 6px; margin-right: 6px; text-align: right; overflow: hidden;"><b>'
                                +name+'&nbsp;'+value+'</b></div>';
                    });
                    renderstring += "</div>";
                    return renderstring;
                }
            }
        ]
    };

    _this.sourceMaster = {
        localdata: [],
        id: "documento",
        datafields: parametros.datafields,
        datatype: "array"
    };
    var dataAdapter = new $.jqx.dataAdapter(_this.sourceMaster);
    var $grid = $("#grid-pagos");
    $grid.jqxGrid({
        width: "100%",
        height: 150,
        altrows: true,
        sortable: true,
        source: dataAdapter,
        columns: parametros.columns,
        columnsresize: true,
        showstatusbar: true,
        statusbarheight: 30,
        showaggregates: true
    });
};

cuentaporcobrar.prototype.buscarDocumentoPago = function(rowdata, $documento) {
    var _this = this;

    var $notify = $("#pago-notificacion");

    var $pago = $("#form-pago [name=pago]");
    if ($pago.val()==="") {
        $pago.select();
        $pago.focus();
        return;
    }

    var pago = parseFloat(redondea(parseFloat($pago.val())));

    var onAceptar = function() {
        $documento.select();
        $documento.focus();
    };
    var onFail = function(err) {
        var msg = "Error al buscar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(msg);
    };
    var onError = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            notify_warning(response.mensaje, $notify);
            onAceptar();
        } else {
            notify_error(response.exception, $notify);
            onAceptar();
        }
    };
    var onComplete = function(response) {
        if (redondea(response.saldo)<=0.0) {
            notify_warning("Este Documento ya se termino de Pagar.", $notify);
            onAceptar();
            return;
        }

        var $total = $("#form-pago [name=total]");
        $total.val(formatMoney(response.total));
        var $saldo = $("#form-pago [name=saldo]");
        $saldo.val(formatMoney(response.saldo));

        var tpagado = _this.totalPagos();

        var paplicar = parseFloat(redondea(pago - tpagado));
        if (paplicar<0.0)
            paplicar = 0.0;
        if (paplicar>redondea(response.saldo))
            paplicar = response.saldo;

        var $pagod = $("#form-pago [name=pagod]");
        $pagod.val(paplicar);
        $pagod.select();
        $pagod.focus();

        notify_info("Listo.", $notify);
    };

    notify_secondary("Buscando Cuenta por Cobrar ...", $notify);
    registro("mx.com.quezada.web.dao.entity.CuentaPorCobrarDAO", usuario.compania+"|"+rowdata.cliente+"|"+$documento.val(),
        onComplete, onError, onFail);
};

cuentaporcobrar.prototype.aceptaPagoDocumento = function(rowdata, $pagod) {
    var _this = this;

    var $notify = $("#pago-notificacion");

    var $documento = $("#form-pago [name=documento]");
    if ($documento.val()==="") {
        $documento.select();
        $documento.focus();
        return;
    }

    var $pago = $("#form-pago [name=pago]");
    var pago = parseFloat(redondea(parseFloat($pago.val())));

    if (pago<=0-0) {
        notify_warning("Debe de especifica el Total de los Pagos.", $notify);
        $pago.select();
        $pago.focus();
        return;
    }

    var onAceptar = function() {
        $pagod.select();
        $pagod.focus();
    };

    var pagod = parseFloat(redondea(parseFloat($pagod.val())));
    if (isNaN(pagod)||pagod===0.0) {
        onAceptar();
        return;
    }

    var tpagado = _this.totalPagos() + pagod;
    var paplicar = parseFloat(redondea(pago - tpagado));

    if (paplicar<0.0) {
        notify_warning("El Total de los Pagos ["+formatMoney(tpagado)+"] supera la cantidad del Pago ["+formatMoney(pago)+"].", $notify);
        onAceptar();
        return;
    }

    var $paplicar = $("#form-pago [name=paplicar]");
    $paplicar.val(formatMoney(paplicar));

    var onFail = function(err) {
        var msg = "Error al buscar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(msg);
    };
    var onError = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            notify_warning(response.mensaje, $notify);
            onAceptar();
        } else {
            notify_error(response.exception, $notify);
            onAceptar();
        }
    };
    var onComplete = function(response) {
        if (redondea(response.saldo)<=0.0) {
            notify_warning("Este Documento ya se termino de Pagar.", $notify);
            onAceptar();
            return;
        }
        if (pagod>redondea(response.saldo)) {
            notify_warning("El Pago es mayor al Saldo del Documento.", $notify);
            onAceptar();
            return;
        }

        var $total = $("#form-pago [name=total]");
        $total.val(formatMoney(response.total));
        var $saldo = $("#form-pago [name=saldo]");
        $saldo.val(formatMoney(response.saldo));

        var rowdatap = {
            cliente: rowdata.cliente,
            documento: response.documento,
            fedocumento: response.fedocumento,
            fevencimiento: response.fevencimiento,
            total: response.total,
            pagado: response.pagado,
            saldo: response.saldo,
            pagod: pagod
        };

        var $grid = $("#grid-pagos");

        var commit = $grid.jqxGrid("addrow", null, rowdatap, "first");
        $grid.jqxGrid("ensurerowvisible", 0);

        $total.val("0");
        $saldo.val("0");
        $pagod.val("0");

        $documento.val("");
        $documento.select();
        $documento.focus();

        notify_info("Listo.", $notify);
    };

    notify_secondary("Buscando Cuenta por Cobrar ...", $notify);
    registro("mx.com.quezada.web.dao.entity.CuentaPorCobrarDAO", usuario.compania+"|"+rowdata.cliente+"|"+$documento.val(),
        onComplete, onError, onFail);
};

cuentaporcobrar.prototype.totalPagos = function() {
    var tpagado = 0.0;

    var $grid = $("#grid-pagos");

    var rows = $grid.jqxGrid("getrows");
    for (var i=0; i<rows.length; i++)
        tpagado += rows[i].pagod;

    return tpagado;
};

cuentaporcobrar.prototype.pagarGuardar = function(valores) {
    var _this = this;

    var onAceptar = function() {
        _this.pagarGuardarConfirmado(valores);
    };
    pregunta("&iquest;Esta seguro de aplicar los Pagos capturados?", onAceptar);
};

cuentaporcobrar.prototype.pagarGuardarConfirmado = function(valores) {
    var _this = this;

    valores["compania"] = usuario.compania;
    valores["usuario"] = usuario.usuario;
    
    var $formapago = $("#form-pago [name=formapago]:checked");
    var formapago = $formapago.val();
    
    valores["formapago"] = formapago;

    var $grid = $("#grid-pagos");

    var rows = $grid.jqxGrid("getrows");
    var pagod = "";
    for (var i=0; i<rows.length; i++)
        pagod += rows[i].documento+","+rows[i].pagod+";";

    valores["pagod"] = pagod;

    var onAceptar = function() {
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
        _this.actualizaCliente();

        _this.limpiaCuentasPorCobrar();
        _this.buscaCuentasPorCobrar(response);

        notify_info("Listo.");
    };
    notify_secondary("Guardando Pagos ...");
    accion("mx.com.quezada.web.dao.entity.CuentaPorCobrarPagosDAO", "guarda", JSON.stringify(valores),
        onComplete, onError, onFail);
};

cuentaporcobrar.prototype.cfdiPagos = function() {
    var _this = this;

    var cliente = _this.$cliente.val();
    if (cliente==="") {
        _this.$cliente.focus();
        return;
    }

    var complete = function(record) {
        var onAceptar = function() {
            _this.cfdiPagosConfirmado(record);
        };
        pregunta("&iquest;Esta seguro de generar el CFDI de este pago <b>"+record.fepago+" ["
                +formatMoney(record.pago)+"]</b>?", onAceptar);
    };
    buscarCuentaPorPagarPagos(cliente, complete);
};

cuentaporcobrar.prototype.cfdiPagosConfirmado = function(record) {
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
        //var params = "compania="+usuario.compania+"&uuid="+response.uuid+"&tipo="+"P";
        //top.location = "/Reporteador?reporte=Cfdi&"+params;
        //mensaje("<b>Timbrado de Pago Terminado Correctamente.</b>");
        //notify_success("<b>Timbrado de Pago Terminado Correctamente.</b>");

        notify_info("<b>Timbrado de Pago Terminado Correctamente.</b>");
    };
    notify_secondary("Facturando el registro de detalle ...");
    accion("mx.com.quezada.web.dao.entity.CfdiDAO", "generaPagosCFDI", JSON.stringify(record),
        onComplete, onError, onFail);
};