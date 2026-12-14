
function initCaptura() {
    var _cuentaporpagar = new cuentaporpagar();

    _cuentaporpagar.$proveedor = $("#form-master [name=proveedor]");
    _cuentaporpagar.registroMaestro = "mx.com.quezada.web.dao.entity.CuentaPorPagarPagoDAO";
    _cuentaporpagar.sourceMaster = [];
    _cuentaporpagar.sourceDetail = [];

    _cuentaporpagar.initialize();
}

function cuentaporpagar() {
}

cuentaporpagar.prototype.initialize = function() {
    var _this = this;

    $("#btn-detail-limpiar").click(function() {
        _this.limpiarDetalle();
    });
    $("#btn-detail-guardar").click(function() {
        _this.guardarDetalle();
    });
    $("#btn-detail-borrar").click(function() {
        _this.borrarDetalle();
    });

    var complete = function(record) {
        _this.datosProveedor(record);
    };
    autoBusquedaProveedor(_this.$proveedor, complete);

    _this.initGrid();

    var $pago = $("#form-detail [name=pago]");
    $pago.keypress(function(e) {
        if (e.keyCode===13) {
            _this.guardarDetalle();
            return false;
        }
    });

    notify_info("Listo.");
};

cuentaporpagar.prototype.initGrid = function() {
    var _this = this;

    _this.initGridMaestro();
    _this.initGridDetalle();
};

cuentaporpagar.prototype.initGridMaestro = function() {
    var _this = this;

    var parametros = {
        datafields: [
            {name: "compania", type: "string"},
            {name: "proveedor", type: "string"},
            {name: "documento", type: "string"},
            {name: "fedocumento", type: "string"},
            {name: "fevencimiento", type: "string"},
            {name: "total", type: "number"},
            {name: "pagado", type: "number"},
            {name: "saldo", type: "number"}
        ],
        columns: [
            {text: "Documento", datafield: "documento", width: "15%"},
            {text: "Fecha", datafield: "fedocumento", width: "20%"},
            {text: "Vencimiento", datafield: "fevencimiento", width: "20%"},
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

        $("#form-detail [name=proveedor]").val(rowdata.proveedor);
        $("#form-detail [name=documento]").val(rowdata.documento);

        _this.buscaPagos(rowdata);
    });
};

cuentaporpagar.prototype.initGridDetalle = function() {
    var _this = this;

    var parametros = {
        datafields: [
            {name: "compania", type: "string"},
            {name: "proveedor", type: "string"},
            {name: "documento", type: "string"},
            {name: "idpago", type: "nomber"},
            {name: "fepago", type: "string"},
            {name: "saldoinicial", type: "number"},
            {name: "pago", type: "number"},
            {name: "saldo", type: "number"}
        ],
        columns: [
            {text: "Documento", datafield: "documento", width: "15%"},
            {text: "#Pago", datafield: "idpago", width: "20%"},
            {text: "F.Pago", datafield: "fepago", width: "20%"},
            {text: "S.Inicial", datafield: "saldoinicial", cellsalign: "right", cellsformat: "c2", width: "15%"},
            {text: "Pagado", datafield: "pago", cellsalign: "right", cellsformat: "c2", width: "15%"},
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

cuentaporpagar.prototype.datosProveedor = function(record) {
    var _this = this;

    pasaValoresForma("#form-master", record);

    _this.limpiaPagos();
    _this.buscaCuentasPorPagar(record);
};

cuentaporpagar.prototype.limpiaCuentasPorPagar = function() {
    var _this = this;

    _this.sourceMaster.localdata = [];

    var $grid = $("#grid-master");
    $grid.jqxGrid("clear");
    $grid.jqxGrid("clearselection");
};

cuentaporpagar.prototype.limpiaPagos = function() {
    var _this = this;

    _this.sourceDetail.localdata = [];

    var $grid = $("#grid-detail");
    $grid.jqxGrid("clear");
    $grid.jqxGrid("clearselection");
};

cuentaporpagar.prototype.buscaCuentasPorPagar = function(record) {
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
        _this.limpiaCuentasPorPagar();
    };
    var onComplete = function(response) {
        _this.sourceMaster.localdata = response;

        var $grid = $("#grid-master");
        $grid.jqxGrid("updatebounddata", "cells");
        $grid.jqxGrid("clearselection");

        _this.limpiarDetalle();

        notify_info("Listo.");
    };

    var where = "compania = '"+usuario.compania+"' AND proveedor = '"+record.proveedor+"' AND saldo > 0.0";

    notify_secondary("Buscando Cuentas por Pagar ...");
    lista("mx.com.quezada.web.dao.entity.CuentaPorPagarDAO", where, "fedocumento",
        onComplete, onError, onFail);
};

cuentaporpagar.prototype.buscaPagos = function(rowdata) {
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
        _this.limpiaPagos();
    };
    var onComplete = function(response) {
        _this.sourceDetail.localdata = response;

        var $grid = $("#grid-detail");
        $grid.jqxGrid("updatebounddata", "cells");
        $grid.jqxGrid("clearselection");

        _this.limpiarDetalle();

        notify_info("Listo.");
    };
    notify_info("Buscando los registros ...");
    lista(_this.registroMaestro, "compania = '"+usuario.compania+"' AND proveedor = '"+rowdata.proveedor
        +"' AND documento = '"+rowdata.documento+"'", "idpago DESC",
        onComplete, onError, onFail);
};

cuentaporpagar.prototype.limpiarDetalle = function() {
    var _this = this;

    var $forma =$("#form-detail");
    limpiaValoresForma($forma);

    notify_info("Listo.");
};

cuentaporpagar.prototype.validaDatosDetalle = function() {
    var $form = $("#form-detail");
    var pass = validaDatosForma($form);
    if (!pass)
        notify_error("Hay errores con los datos, favor de corregirlos.");
    return pass;
};

cuentaporpagar.prototype.actualizaSaldoDocumento = function(rowdata) {
    var $grid = $("#grid-master");

    var _rowdata = $grid.jqxGrid("getrowdatabyid", rowdata.documento);
    if (_rowdata) {
        _rowdata.saldo = rowdata.saldo;
        var commit = $grid.jqxGrid("updaterow", _rowdata.documento, _rowdata);
        $grid.jqxGrid("ensurerowvisible", _rowdata.boundindex);
    }
};

cuentaporpagar.prototype.guardarDetalle = function() {
    var _this = this;

    if (!_this.validaDatosDetalle())
        return;
    
    var $metodopago = $("#form-detail [name=metodopago]");
    var $referencia = $("#form-detail [name=referencia]");
    var metodopago = $metodopago.val();
    var referencia = $referencia.val();

    var valores = getValoresForma("#form-detail");

    valores["compania"] = usuario.compania;
    valores["usuario"] = usuario.usuario;
    valores["metodopago"] = metodopago;
    valores["referencia"] = referencia;
    console.log("Metodo pago: " + metodopago);
    console.log("Referencia: " + referencia);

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
        var $grid = $("#grid-detail");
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

        _this.actualizaSaldoDocumento(rowdata)
        _this.limpiarDetalle();
    };
    notify_secondary("Agregando el registro de detalle ...");
    accion(_this.registroMaestro, "guarda", JSON.stringify(valores),
        onComplete, onError, onFail);
};

cuentaporpagar.prototype.borrarDetalle = function() {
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

cuentaporpagar.prototype.borrarDetalleConfirmado = function(selectedrowindex, valores) {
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

        _this.limpiarDetalle();
    };
    notify_secondary("Borrando el registro de detalle ...");
    accion(_this.registroMaestro, "borra", JSON.stringify(valores),
        onComplete, onError, onFail);
};
