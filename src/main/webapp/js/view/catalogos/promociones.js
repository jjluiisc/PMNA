
function initCatalogo() {
    var _promociones = new promociones();

    _promociones.$codigo = $("#form-master [name=codigo]");
    _promociones.$cliente = $("#form-detail [name=cliente]");
    _promociones.registroMaestro = "mx.com.quezada.web.dao.entity.PromocionDAO";
    _promociones.sourceMaster = [];
    _promociones.sourceDetail = [];

    _promociones.initialize();
}

function promociones() {
}

promociones.prototype.initialize = function() {
    var _this = this;

    $("#btn-carga-promociones").click(function() {
        _this.cargaPromociones();
    });
    $("#btn-reporte-promociones").click(function() {
        _this.reportePromociones();
    });
    $("#btn-ejecuta-carga-promociones").click(function() {
        _this.ejecutaCargaPromociones();
    });
    $("#btn-promociones").click(function() {
        _this.buscaPromociones();
    });
    $("#btn-detail-limpiar").click(function() {
        _this.limpiarDetalle();
    });
    $("#btn-detail-guardar").click(function() {
        _this.guardarDetalle();
    });
    $("#btn-detail-borrar").click(function() {
        _this.borrarDetalle();
    });

    var completeCII = function(record) {
        _this.datosCliente(record);
    };
    autoBusquedaCliente(_this.$cliente, completeCII);

    var completeC = function(record) {
        _this.datosCodigo(record);
    };
    autoBusquedaCodigo(_this.$codigo, completeC);

    _this.initGrid();

    var $tipo = $("#form-detail [name=tipo]");
    $tipo.change(function() {
        var tipo = $tipo.val();
        if (tipo==="D") {
            $precio.val("0");
            if ($prdescuento.val()==="")
                $prdescuento.val("0");
            $prdescuento.select();
            $prdescuento.focus();
        } else if (tipo==="P") {
            $prdescuento.val("0");
            if ($precio.val()==="")
                $precio.val($("#form-detail [name=preciolista]").val());
            $precio.select();
            $precio.focus();
        }
        if ($escala.val()==="")
            $escala.val("1");
        /*$escala.select();
        $escala.focus();*/
    });

    var $escala = $("#form-detail [name=escala]");
    /*$escala.keypress(function(e) {
        if (e.keyCode===13) {
            var tipo = $tipo.val();
            if (tipo==="D") {
                $prdescuento.select();
                $prdescuento.focus();
            } else if (tipo==="P") {
                $precio.select();
                $precio.focus();
            }
        }
    });*/

    var $precio = $("#form-detail [name=precio]");
    $precio.keypress(function(e) {
        if (e.keyCode===13) {
            _this.guardarDetalle();
        }
    });

    var $prdescuento = $("#form-detail [name=prdescuento]");
    $prdescuento.keypress(function(e) {
        if (e.keyCode===13) {
            _this.guardarDetalle();
        }
    });

    notify_info("Listo.");
};

promociones.prototype.initGrid = function() {
    var _this = this;

    _this.initGridMaestro();
    _this.initGridDetalle();
};

promociones.prototype.initGridMaestro = function() {
    var _this = this;

    var parametros = {
        datafields: [
            {name: "compania", type: "string"},
            {name: "codigo", type: "string"},
            {name: "descripcion", type: "string"},
            {name: "listaprecio", type: "int"},
            {name: "precio", type: "number"},
            {name: "modificacion", type: "string"}
        ],
        columns: [
            {text: "Lista", datafield: "listaprecio", width: "10%"},
            {text: "Descripci&oacute;n", datafield: "descripcion", width: "70%"},
            {text: "Precio", datafield: "precio", cellsalign: "right", cellsformat: "c2", width: "20%"}
        ]
    };

    _this.sourceMaster = {
        localdata: [],
        id: "fllista",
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
};

promociones.prototype.initGridDetalle = function() {
    var _this = this;

    var parametros = {
        datafields: [
            {name: "compania", type: "string"},
            {name: "flpromocion", type: "int"},
            {name: "fecreacion", type: "string"},
            {name: "status", type: "string"},
            {name: "femodificacion", type: "string"},
            {name: "codigo", type: "string"},
            {name: "descripcion", type: "string"},
            {name: "usuario", type: "string"},
            {name: "feiniciovigencia", type: "string"},
            {name: "fefinvigencia", type: "string"},
            {name: "cliente", type: "string"},
            {name: "nombre", type: "string"},
            {name: "tipo", type: "string"},
            {name: "escala", type: "number"},
            {name: "precio", type: "number"},
            {name: "prdescuento", type: "number"}
        ],
        columns: [
            {text: "Cliente", datafield: "cliente", width: "10%"},
            {text: "Nombre", datafield: "nombre", width: "20%"},
            {text: "F.Inicio", datafield: "feiniciovigencia", width: "15%"},
            {text: "F.Fin", datafield: "fefinvigencia", width: "15%"},
            {text: "Tipo", datafield: "tipo", width: "10%"},
            {text: "Escala", datafield: "escala", cellsalign: "right", width: "10%"},
            {text: "Precio", datafield: "precio", cellsalign: "right", cellsformat: "c2", width: "10%"},
            {text: "%Desc.", datafield: "prdescuento", cellsalign: "right", width: "10%",
                cellsrenderer: function (row, columnfield, value, defaulthtml, columnproperties) {
                    return _this.percentageformatter(value, columnproperties);
                }
            }
        ]
    };

    _this.sourceDetail = {
        localdata: [],
        id: "flpromocion",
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
    $grid.on("rowselect", function (event) {
        var selectedrowindex = event.args.rowindex;
        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

        pasaValoresForma("#form-detail", rowdata);

        $("#form-detail [name=feiniciovigencia]").val(rowdata.feiniciovigencia.substr(0,10));
        $("#form-detail [name=fefinvigencia]").val(rowdata.fefinvigencia ? rowdata.fefinvigencia.substr(0,10) : "");
        $("#form-detail [name=prdescuento]").val(redondea(rowdata.prdescuento * 100.0, 6));        
    });
};

promociones.prototype.percentageformatter = function (value, columnproperties) {
    return "<span style=\"margin: 4px; margin-top: 8px; float: "+columnproperties.cellsalign + ";\">"+formatPercentage2(value, 6)+"</span>";
};

promociones.prototype.datosCodigo = function(record) {
    var _this = this;

    pasaValoresForma("#form-master", record);

    _this.limpiaPromociones();
    _this.buscaListasPrecio(record);
    _this.buscaPromociones();
    
    $("#form-detail [name=codigo]").val(record.codigo);
    $("#form-detail [name=descripcion]").val(record.descripcion);    
};

promociones.prototype.datosCliente = function(record) {
    var _this = this;

    $("#form-detail [name=cliente]").val(record.cliente);
    $("#form-detail [name=nombre]").val(record.nombre);    
    $("#form-detail [name=tipo]").focus();
};

promociones.prototype.limpiaListasPrecio = function() {
    var _this = this;

    _this.sourceMaster.localdata = [];

    var $grid = $("#grid-master");
    $grid.jqxGrid("clear");
    $grid.jqxGrid("clearselection");
};

promociones.prototype.limpiaPromociones = function() {
    var _this = this;

    _this.sourceDetail.localdata = [];

    var $grid = $("#grid-detail");
    $grid.jqxGrid("clear");
    $grid.jqxGrid("clearselection");
};

promociones.prototype.buscaListasPrecio = function(record) {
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
        _this.limpiaListasPrecio();
    };
    var onComplete = function(response) {
        _this.sourceMaster.localdata = response;

        var $grid = $("#grid-master");
        $grid.jqxGrid("updatebounddata", "cells");
        $grid.jqxGrid("clearselection");

        _this.limpiarDetalle();

        notify_info("Listo.");
    };

    var where = "l.compania = '"+usuario.compania+"' AND l.codigo = '"+record.codigo+"'";

    notify_secondary("Buscando Listas de Precio ...");
    coleccion("mx.com.quezada.web.collection.ListaPreciosDetalleCollection", where,
        onComplete, onError, onFail);
};

promociones.prototype.buscaPromociones = function() {
    var _this = this;

    var $codigo = $("#form-master [name=codigo]");
    var codigo = $codigo.val();
    if (codigo==="") {
        $codigo.focus();
        return;
    }
    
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
            //error(response.exception, onAceptar);
            notify_error(response.exception);
        }
        _this.limpiaPromociones();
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
    lista(_this.registroMaestro, "compania = '"+usuario.compania+"' AND codigo = '"+codigo+"' AND status = 'PE'", 
        "flpromocion DESC", onComplete, onError, onFail);
};

promociones.prototype.limpiarDetalle = function() {
    var _this = this;

    var $forma =$("#form-detail");
    limpiaValoresForma($forma);

    notify_info("Listo.");
};

promociones.prototype.validaDatosDetalle = function() {
    var $form = $("#form-detail");
    var pass = validaDatosForma($form);
    if (!pass)
        notify_error("Hay errores con los datos, favor de corregirlos.");
    return pass;
};

promociones.prototype.guardarDetalle = function() {
    var _this = this;

    if (!_this.validaDatosDetalle())
        return;

    var valores = getValoresForma("#form-detail");

    valores["compania"] = usuario.compania;
    valores["usuario"] = usuario.usuario;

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

        _this.limpiarDetalle();
    };
    notify_secondary("Agregando el registro de detalle ...");
    accion(_this.registroMaestro, "guarda", JSON.stringify(valores),
        onComplete, onError, onFail);
};

promociones.prototype.borrarDetalle = function() {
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
    pregunta("&iquest;Esta seguro de borrar esta Promocion <b>"+valores.tipo+" ["
            +formatMoney(valores.precio)+";"+formatPercentage(valores.prdescuento)+"]</b>?", onAceptar);
};

promociones.prototype.borrarDetalleConfirmado = function(selectedrowindex, valores) {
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

promociones.prototype.cargaPromociones = function() {
    var $div = $("#div-carga-promociones");
    if ($div.hasClass("invisible")) {
        $div.removeClass("invisible");
        $("#form-carga-promociones [name=compania]").val(usuario.compania);
        $("#form-carga-promociones [name=usuario]").val(usuario.usuario);
    } else {
        $div.addClass("invisible");
    }
};

promociones.prototype.reportePromociones = function() {
    download("ExportadorExcel?export=Promociones&compania="+usuario.compania);
};

promociones.prototype.ejecutaCargaPromociones = function() {
    var _this = this;

    var $form = $("#form-carga-promociones");
    var pass = validaDatosForma($form);
    if (!pass) {
        notify_error("Hay errores con los datos, favor de corregirlos.");
        return;
    }

    wm();

    $("#form-carga-promociones").submit(function (e) {
        var formObj = $(this);
        var formURL = formObj.attr("action");
        var formData = new FormData(this);
        $.ajax({
            url: formURL,
            type: "post",
            data: formData,
            mimeType: "multipart/form-data",
            contentType: false,
            cache: false,
            processData: false,
            success: function (data, textStatus, jqXHR) {
                cwm();

                var response = JSON.parse(data);
                if (response.error) {
                    notify_error(response.mensaje);
                } else {
                    _this.terminaCargaPromociones(response);
                    mensaje("<b>Carga de Promociones terminada correctamente.</b><br>"
                        +"Registros: "+response.registros+" Erroneos: "+response.registrosErroneos+"<br>"
                        +"Actualizados: "+response.registrosActualizados+" Nuevos: "+response.registrosNuevos+"<br>");
                    download("Descarga?archivo="+response.archivoLog);
                    notify_info("Listo.");
                }
            },
            fail: function(err) {
                cwm();
                notify_error("Error al ejecutar la carga de promociones.<br><b>("+err.status+") "+err.statusText+"</b>");
            },
            error: function (jqXHR, textStatus, errorThrown) {
                cwm();
                notify_error("Error al ejecutar la carga de promociones.<br><b>("+jqXHR.status+") "+jqXHR.statusText+"</b>");
            }
        });
        e.preventDefault();
        //e.unbind();
    });
    $("#form-carga-promociones").submit();
};

promociones.prototype.terminaCargaPromociones = function() {
    var $form = $("#form-carga-promociones");
    limpiaValoresForma($form);

    var $div = $("#div-carga-promociones");
    $div.fadeOut();
};
