
function initCaptura() {
    var _detalles;
    var detalles = new maestroDetalleABC();
    detalles.registroMaestro = "mx.com.quezada.web.dao.entity.RecepcionDAO";
    detalles.agregarMaestroHTML = "view/compras/recepcion-agregar.html";
    detalles.registroDetalle = "mx.com.quezada.web.dao.entity.RecepcionDetalleDAO";
    detalles.sourceDetalle = [];
    detalles.sourceGridGastos = [];

    detalles.initGrid = function() {
        var _this = this;
        _this.initGridDetalles();
        _this.initGridGastos();
    };

    detalles.initGridDetalles = function() {
        var _this = this;

        var parametros = {
            datafields: [
                {name: "compania", type: "string"},
                {name: "flrecepcion", type: "int"},
                {name: "codigo", type: "string"},
                {name: "descripcion", type: "string"},
                {name: "cantidad", type: "number"},
                {name: "costo", type: "number"},
                {name: "importe", type: "number"},
                {name: "prdescuento", type: "number"},
                {name: "descuento", type: "number"},
                {name: "prieps", type: "number"},
                {name: "ieps", type: "number"},
                {name: "priva", type: "number"},
                {name: "iva", type: "number"},
                {name: "total", type: "number"},
                {name: "femodificacion", type: "string"}
            ],
            columns: [
                {text: "Codigo", datafield: "codigo", width: "12%",
                    aggregates: [
                        {"C":
                            function (aggregatedValue, currentValue) {
                                return aggregatedValue+1;
                            }
                        }
                    ],
                    aggregatesrenderer: function (aggregates, column, element, summaryData) {
                        var renderstring = "<div class='jqx-widget-content style='float: left; width: 100%; height: 100%;'>";
                        $.each(aggregates, function (key, value) {
                            var name = key==="C" ? "Cuenta:" : key+":";
                            var margin = key==="C" ? "margin-top" : "margin-bottom";
                            renderstring += '<div style="position: relative; '+margin+': 6px; margin-left: 6px; margin-right: 6px; text-align: right; overflow: hidden;"><b>'
                                    +name+'&nbsp;'+formatNumber(value)+'</b></div>';
                        });
                        renderstring += "</div>";
                        return renderstring;
                    }
                },
                {text: "Descripci&oacute;n", datafield: "descripcion", width: "23%"},
                {text: "Cantidad", datafield: "cantidad", cellsalign: "right", width: "7%",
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
                                    +name+'&nbsp;'+formatNumber(value)+'</b></div>';
                        });
                        renderstring += "</div>";
                        return renderstring;
                    }
                },
                {text: "Costo", datafield: "costo", cellsalign: "right", cellsformat: "c2", width: "10%"},
                {text: "Importe", datafield: "importe", cellsalign: "right", cellsformat: "c2", width: "12%",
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
                },
                {text: "%Desc.", datafield: "prdescuento", cellsalign: "right", width: "8%",
                    cellsrenderer: function (row, columnfield, value, defaulthtml, columnproperties) {
                        return _detalles.percentageformatter(value, columnproperties);
                    }
                },
                {text: "%IESP", datafield: "prieps", cellsalign: "right", width: "8%",
                    cellsrenderer: function (row, columnfield, value, defaulthtml, columnproperties) {
                        return _detalles.percentageformatter(value, columnproperties);
                    }
                },
                {text: "%IVA", datafield: "priva", cellsalign: "right", width: "8%",
                    cellsrenderer: function (row, columnfield, value, defaulthtml, columnproperties) {
                        return _detalles.percentageformatter(value, columnproperties);
                    }
                },
                {text: "Total", datafield: "total", cellsalign: "right", cellsformat: "c2", width: "12%",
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
            columns: parametros.columns,
            columnsresize: true,
            showstatusbar: true,
            statusbarheight: 30,
            showaggregates: true
        });
        $grid.on("rowselect", function (event) {
            var selectedrowindex = event.args.rowindex;
            var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

            pasaValoresForma("#form-detail", rowdata);

            $("#form-detail [name=prdescuento]").val(redondea(rowdata.prdescuento * 100));
        });
    };

    detalles.initGridGastos = function() {
        var _this = this;

        _this.sourceGridGastos = {
            localdata: [],
            datafields: [
                {name: "compania", type: "string"},
                {name: "flrecepcion", type: "number"},
                {name: "flgasto", type: "number"},
                {name: "descripcion", type: "string"},
                {name: "importe", type: "number"},
                {name: "usuario", type: "string"}
            ],
            datatype: "array"
        };
        var dataAdapter = new $.jqx.dataAdapter(_this.sourceGridGastos);
        var $grid = $("<div id=\"grid_gastos\"></div>");
        $grid.jqxGrid({
            width: "100%",
            height: "180px",
            altrows: true,
            sortable: true,
            columnsresize: true,
            showstatusbar: true,
            statusbarheight: 30,
            showaggregates: true,
            source: dataAdapter,
            columns: [
                {text: "Descripcion", datafield: "descripcion", width: "80%"},
                {text: "Importe", datafield: "importe", cellsalign: "right", cellsformat: "c2", width: "20%",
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
            ],
            ready: function() {
                //$grid.jqxGrid("selectrow", 0);
                //$grid.jqxGrid("focus");
            }
        });

        $("#grid-gastos").append($grid);
    };

    detalles.permiteCaptura = function(response) {
        if (response.status==="PE") {
            $("#form-master :input").removeAttr("disabled");
            $("#form-detail :input").removeAttr("disabled");
            $("#master-comandos :input").removeAttr("disabled");
            $("#detail-comandos :input").removeAttr("disabled");
            $("#form-detail").removeClass("was-validated");
            $("#form-gasto :input").removeAttr("disabled");
            $("#form-carga-gastos :input").removeAttr("disabled");
            $("#detail-comandos-gastos :input").removeAttr("disabled");
        } else {
            $("#form-master :input").attr("disabled", true);
            $("#form-detail :input").attr("disabled", true);
            $("#detail-comandos :input").attr("disabled", true);
            $("#btn-borrar").attr("disabled", true);
            $("#btn-guardar").attr("disabled", true);
            $("#btn-finalizar").attr("disabled", true);
            $("#form-gasto :input").attr("disabled", true);
            $("#form-carga-gastos :input").attr("disabled", true);
            $("#detail-comandos-gastos :input").attr("disabled", true);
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
        
        var $btn = $("#btn-detail-gastos");
        if ($btn.hasClass("active")) {
            $btn.removeClass("active");
            var $div = $("#div-gastos");
            $div.addClass("invisible");
        }
    };

    detalles.primeroMaestroValores = function() {
        return usuario.compania+"|0";
    };

    detalles.anteriorMaestroValores = function() {
        var $flrecepcion = $("#form-master [name=flrecepcion]");
        var flrecepcion = $flrecepcion.val();

        return usuario.compania+"|"+flrecepcion;
    };

    detalles.siguienteMaestroValores = function() {
        var $flrecepcion = $("#form-master [name=flrecepcion]");
        var flrecepcion = $flrecepcion.val();

        return usuario.compania+"|"+flrecepcion;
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

        var complete = function(record) {
            _detalles.tengoProducto(record);
        };
        autoBusquedaCodigo($codigo, complete);

        var $cantidad = $("#form-detail [name=cantidad]");
        $cantidad.keydown(function(e) {
            var key = e.keyCode;
            switch(key) {
                case 13:
                    $costo.select();
                    $costo.focus();
                    return false;
                case 27:
                    _detalles.limpiarDetalle();
                    return false;
            }
        });

        var $costo = $("#form-detail [name=costo]");
        $costo.keydown(function(e) {
            var key = e.keyCode;
            switch(key) {
                case 13:
                    $prdescuento.select();
                    $prdescuento.focus();
                    return false;
                case 27:
                    _detalles.limpiarDetalle();
                    return false;
            }
        });

        var $prdescuento = $("#form-detail [name=prdescuento]");
        $prdescuento.keydown(function(e) {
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

        var $importe = $("#form-gasto [name=importe]");
        $importe.keydown(function(e) {
            var key = e.keyCode;
            switch(key) {
                case 13:
                    _detalles.agregaGasto();
                    return false;
            }
        });

        $("#btn-detail-gastos").click(function() {
            _detalles.gastosRecepcion();
        });
        $("#btn-quita-gasto").click(function() {
            _detalles.quitaGasto();
        });
        $("#btn-agrega-gasto").click(function() {
            _detalles.agregaGasto();
        });
        $("#btn-ejecuta-carga-gastos").click(function() {
            _detalles.cargaGastos();
        });

        notify_info("Listo.");
    };

    detalles.agregarMaestroInit = function() {
        var $proveedor = $("#form-agregar [name=proveedor]");
        var $proveedor_razonsocial = $("#form-agregar [name=proveedor_razonsocial]");

        var $flcompra = $("#form-agregar [name=flcompra]");
        var $compra_fecha = $("#form-agregar [name=compra_fecha]");

        var $notify = $("#agregar-notificacion");

        $flcompra.keypress(function(e) {
            if (e.keyCode===13) {
                var onComplete = function(record) {
                    $flcompra.val(record.flcompra);
                    $compra_fecha.val(record.femodificacion);

                    $proveedor.val(record.proveedor);
                    var onCompleteII = function(record) {
                        $proveedor_razonsocial.val(record.razonsocial);
                    };
                    buscarProveedor(record.proveedor, onCompleteII);
                };
                var onError = function(error) {
                    notify_error(error.mensaje, $notify);
                };
                busquedaCompras("status = 'E' OR status = 'PR' ", onComplete, onError);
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

        $flcompra.focus();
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
        return "compania = '"+rowdata.compania+"' AND flrecepcion = "+rowdata.flrecepcion;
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

        valores["descripcion"] = "Recepcion: "+valores.flrecepcion+" ["+valores.referencia+"]";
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

        mensaje("<b>Recepci&oacute;n de Mercanc&iacute;a finalizada correctamente.</b>");
    };

    detalles.imprimirMaestro = function() {
        var $flcompra = $("#form-master [name=flcompra]");
        var flcompra = $flcompra.val();

        var $flrecepcion = $("#form-master [name=flrecepcion]");
        var flrecepcion = $flrecepcion.val();

        var opciones = [
            {nombre: "Recepcion", funcion: "ejecutaReporte('Recepcion','compania="+usuario.compania+"&flrecepcion="+flrecepcion+"'); return false;"},
            {nombre: "Recepcion Faltantes", funcion: "ejecutaReporte('CompraFaltante','compania="+usuario.compania+"&flcompra="+flcompra+"'); return false;"}
        ];
        abreOpciones("Reportes de Recepci&oacute;n de Mercanc&iacute;a", opciones);
    };

    detalles.tengoProducto = function(record) {
        $("#form-detail [name=codigo]").val(record.codigo);
        $("#form-detail [name=descripcion]").val(record.descripcion);

        var $flrecepcion = $("#form-master [name=flrecepcion]");
        var flrecepcion = $flrecepcion.val();

        var $cantidad = $("#form-detail [name=cantidad]");
        $cantidad.val("1");
        
        var $costo = $("#form-detail [name=costo]");
        var completeOCD = function(recordOCD) {
            $costo.val(redondea(recordOCD.costo));
        };
        
        var flcompra = $("#form-master [name=flcompra]").val();        
        buscarOrdenCompraDetalle(record.codigo, flcompra, completeOCD);

        var $prdescuento = $("#form-detail [name=prdescuento]");
        $prdescuento.val("0.0");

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
            $costo.val(redondea(response.costo));
            $prdescuento.val(redondea(response.prdescuento * 100.0));

            onAceptar();
        };
        notify_secondary("Buscando el registro de detalle ...");
        registro(_detalles.registroDetalle, usuario.compania+"|"+flrecepcion+"|"+record.codigo,
            onComplete, onError, onFail);
    };

    detalles.guardarDetalleValores = function(valores) {
        var $flrecepcion = $("#form-master [name=flrecepcion]");
        var flrecepcion = $flrecepcion.val();

        valores["compania"] = usuario.compania;
        valores["flrecepcion"] = flrecepcion;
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

    detalles.gastosRecepcion = function() {
        var _this = this;

        var $div = $("#div-gastos");
        var $btn = $("#btn-detail-gastos");

        if ($btn.hasClass("active")) {
            $btn.removeClass("active");
            $div.addClass("invisible");
        } else {
            $btn.addClass("active");
            $div.removeClass("invisible");

            $(window).scrollTop($div.position().top);

            _this.consultaGastos();
        }
    };

    detalles.consultaGastos = function() {
        var _this = this;

        var $flrecepcion = $("#form-master [name=flrecepcion]");
        var flrecepcion = $flrecepcion.val();

        var onFail = function(err) {
            var msg = "Error al buscar los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
            notify_error(msg);
        };
        var onError = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje);
            } else {
                notify_error(response.exception);
            }
            _this.limpiaGastos();
        };
        var onComplete = function(response) {
            _this.muestraGastos(response);
            notify_info("Listo.");
        };

        var where = "compania = '"+usuario.compania+"' AND flrecepcion = '"+flrecepcion+"'";

        notify_secondary("Buscando los Gastos de la Recepcion ...");
        lista("mx.com.quezada.web.dao.entity.RecepcionGastoDAO", where, "flgasto",
            onComplete, onError, onFail);
    };

    detalles.limpiaGastos = function() {
        var _this = this;

        _this.sourceGridGastos.localdata = [];

        var $grid = $("#grid_gastos");
        $grid.jqxGrid("clear");
    };

    detalles.muestraGastos = function(response) {
        var _this = this;

        _this.sourceGridGastos.localdata = response;

        var $grid = $("#grid_gastos");
        $grid.jqxGrid("updatebounddata", "cells");

        if (response.length>0)
            $grid.jqxGrid("clearselection");
    };

    detalles.quitaGasto = function() {
        var _this = this;
        
        var $grid = $("#grid_gastos");
        var selectedrowindex = $grid.jqxGrid("selectedrowindex");
        if (selectedrowindex===-1) {
            return;
        }

        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

        var onFail = function(err) {
            var mensaje = "Error al guardar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
            notify_error(mensaje);
        };
        var onError = function(response) {
            error(response.mensaje);
            notify_error(response.mensaje);
        };
        var onComplete = function(response) {
            var rowid = $grid.jqxGrid("getrowid", selectedrowindex);
            var commit = $grid.jqxGrid("deleterow", rowid);
            $grid.jqxGrid("ensurerowvisible", 0);
            $grid.jqxGrid("clearselection");

            notify_info("Listo.");
        };
        notify_secondary("Guardando el registro ...");
        accion("mx.com.quezada.web.dao.entity.RecepcionGastoDAO", "borra", JSON.stringify(rowdata),
            onComplete, onError, onFail);
    };

    detalles.agregaGasto = function() {
        var _this = this;
        
        var $form = $("#form-gasto");
        var pass = validaDatosForma($form);
        if (!pass) {
            notify_error("Hay errores con los datos, favor de corregirlos.");
            return;
        }

        var $flrecepcion = $("#form-master [name=flrecepcion]");
        var flrecepcion = $flrecepcion.val();

        var valores = getValoresForma("#form-gasto");

        valores["compania"] = usuario.compania;
        valores["usuario"] = usuario.usuario;
        valores["flrecepcion"] = flrecepcion;
        valores["flgasto"] = 0;

        var onFail = function(err) {
            var mensaje = "Error al guardar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
            notify_error(mensaje);
        };
        var onError = function(response) {
            error(response.mensaje);
            notify_error(response.mensaje);
        };
        var onComplete = function(response) {
            var $grid = $("#grid_gastos");
            var commit = $grid.jqxGrid("addrow", null, response, "first");
            $grid.jqxGrid("ensurerowvisible", 0);
            $grid.jqxGrid("clearselection");

            limpiaValoresForma($form);

            notify_info("Listo.");
        };
        notify_secondary("Guardando el registro ...");
        accion("mx.com.quezada.web.dao.entity.RecepcionGastoDAO", "nuevo", JSON.stringify(valores),
            onComplete, onError, onFail);
    };
    
    detalles.cargaGastos = function() {
        var _this = this;
    
        var $form = $("#form-carga-gastos");
        var pass = validaDatosForma($form);
        if (!pass) {
            notify_error("Hay errores con los datos, favor de corregirlos.");
            return;
        }

        wm();

        var $flrecepcion = $("#form-master [name=flrecepcion]");
        var flrecepcion = $flrecepcion.val();

        $("#form-carga-gastos [name=compania]").val(usuario.compania);
        $("#form-carga-gastos [name=usuario]").val(usuario.usuario);
        $("#form-carga-gastos [name=flrecepcion]").val(flrecepcion);

        $("#form-carga-gastos").submit(function (e) {
            e.preventDefault();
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
                        limpiaValoresForma($form);
                        _this.consultaGastos();
                        mensaje("<b>Carga de Gastos terminada correctamente.</b><br>"
                            +"Registros: "+response.registros+" Erroneos: "+response.registrosErroneos+"<br>"
                            +"Actualizados: "+response.registrosActualizados+" Nuevos: "+response.registrosNuevos+"<br>");
                        download("/erp/Descarga?archivo="+response.archivoLog);
                        notify_info("Listo.");
                    }
                },
                fail: function(err) {
                    cwm();
                    notify_error("Error al ejecutar la carga de gastos.<br><b>("+err.status+") "+err.statusText+"</b>");
                },
                error: function (jqXHR, textStatus, errorThrown) {
                    cwm();
                    notify_error("Error al ejecutar la carga de gastos.<br><b>("+jqXHR.status+") "+jqXHR.statusText+"</b>");
                }
            });
        });
        $("#form-carga-gastos").submit();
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