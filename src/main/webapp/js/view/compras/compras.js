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

function buscaMultialmacenes(codigo, referencia) {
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
    coleccion("mx.com.quezada.web.collection.PaquetesComprasCollection", "pk. movimiento = 'CO' AND pk.referencia = "+ referencia+ " AND p.codigo = '"+codigo+"' ",
        onComplete, onError, onFail);
};

function limpiaMultialmacenes() {
    m_sourceDetail.localdata = [];

    var $grid = $("#grid-multialmacen");
    $grid.jqxGrid("clear");
    $grid.jqxGrid("clearselection");
};


function initCaptura() {
    var _detalles;
    var detalles = new maestroDetalleABC();
    detalles.registroMaestro = "mx.com.quezada.web.dao.entity.CompraDAO";
    detalles.agregarMaestroHTML = "/view/compras/compras-agregar.html";
    detalles.registroDetalle = "mx.com.quezada.web.dao.entity.CompraDetalleDAO";
    detalles.sourceDetalle = [];
    detalles.infoCompras = true;

    detalles.initGrid = function() {
        var _this = this;

        var parametros = {
            datafields: [
                {name: "compania", type: "string"},
                {name: "flcompra", type: "int"},
                {name: "codigo", type: "string"},
                {name: "descripcion", type: "string"},
                {name: "existencia", type: "number"},
                {name: "maximo", type: "number"},
                {name: "minimo", type: "number"},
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

            if (_detalles.infoCompras)
                _detalles.obtenInfoCompras(rowdata);
        });
    };

    detalles.permiteCaptura = function(response) {
        if (response.status==="E") {
            $("#form-master :input").removeAttr("disabled");
            $("#form-detail :input").removeAttr("disabled");
            $("#master-comandos :input").removeAttr("disabled");
            $("#detail-comandos :input").removeAttr("disabled");
            $("#btn-detail-imprimir").removeAttr("disabled");
            $("#form-detail").removeClass("was-validated");
        } else {
            $("#form-master :input").attr("disabled", true);
            $("#form-detail :input").attr("disabled", true);
            $("#detail-comandos :input").attr("disabled", true);
            $("#btn-borrar").attr("disabled", true);
            $("#btn-guardar").attr("disabled", true);
            $("#btn-finalizar").attr("disabled", true);
            $("#btn-detail-imprimir").removeAttr("disabled");
            $("#btn-detail-paquetes").removeAttr("disabled");
        }
    };

    detalles.pasaValoresMaestro = function(response) {
        pasaValoresForma("#form-master", response);

        var complete = function(record) {
            $("#form-master [name=proveedor_razonsocial]").val(record.razonsocial);
        };
        buscarProveedor(response.proveedor, complete);
    };

    detalles.primeroMaestroValores = function() {
        return usuario.compania+"|0";
    };

    detalles.anteriorMaestroValores = function() {
        var $flcompra = $("#form-master [name=flcompra]");
        var flcompra = $flcompra.val();

        return usuario.compania+"|"+flcompra;
    };

    detalles.siguienteMaestroValores = function() {
        var $flcompra = $("#form-master [name=flcompra]");
        var flcompra = $flcompra.val();

        return usuario.compania+"|"+flcompra;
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

        var $codigo = $("#form-detail [name=codigo]");
        
        var complete = function(record) {
            _detalles.tengoProducto(record);
            if (_detalles.infoCompras)
                _detalles.obtenInfoCompras(record);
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

        var $grid = $("#grid-detail");

        var $div = $("<div class=\"border border-info rounded\" id=\"compras-info\"></div>");
        $div.css("opacity", "1");
        $div.css("background-color", "white");
        $div.css("position", "absolute");
        $div.css("overflow-y", "scroll");
        $div.css("top", ($grid.position().top + ($grid.height() / 2) - 30)+"px");
        $div.css("left", ($grid.position().left + ($grid.width() / 2) - 18)+"px");
        $div.css("width", ($grid.width() / 2)+"px");
        $div.css("height", ($grid.height() / 2)+"px");

        $grid.parent().append($div);

        $("#btn-info-compras").click(function() {
            var $div = $("#compras-info");
            var $button = $(this);
            _detalles.infoCompras = !$button.hasClass("active");
            if (_detalles.infoCompras) {
                $div.removeClass("invisible");
                $button.addClass("active");
            } else {
                $div.addClass("invisible");
                $div.empty();
                $button.removeClass("active");
            }
        });
                
        notify_info("Listo.");
    };

    detalles.agregarMaestroInit = function() {
        var $proveedor = $("#form-agregar [name=proveedor]");
        var $proveedor_razonsocial = $("#form-agregar [name=proveedor_razonsocial]");

        var $notify = $("#agregar-notificacion");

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

        $("#form-agregar [name=productos]").change(function(e) {
            var productos = $("#form-agregar [name=productos]:checked").val();
            var $capturalinea = $("#captura-linea");
            var $capturamarca = $("#captura-marca");
            $capturalinea.addClass("invisible");
            $capturamarca.addClass("invisible");
            if (productos==="L") {
                $capturalinea.removeClass("invisible");
                $linea.focus();
            }
            else if (productos==="M") {
                $capturamarca.removeClass("invisible");
                $marca.focus();
            }
        });

        var $linea = $("#form-agregar [name=linea]");
        var $linea_descripcion = $("#form-agregar [name=linea_descripcion]");
        var $lineas = $("#form-agregar [name=lineas]");

        var completeII = function(record) {
            $linea.val(record.linea);
            $linea_descripcion.val(record.descripcion);
            $lineas.val(record.linea+";"+$lineas.val());
        };
        autoBusquedaLinea($linea, completeII, error);

        var $marca = $("#form-agregar [name=marca]");
        var $marca_descripcion = $("#form-agregar [name=marca_descripcion]");
        var $marcas = $("#form-agregar [name=marcas]");

        var completeIII = function(record) {
            $marca.val(record.marca);
            $marca_descripcion.val(record.descripcion);
            $marcas.val(record.marca+";"+$marcas.val());
        };
        autoBusquedaMarca($marca, completeIII, error);

        $proveedor.focus();
    };

    detalles.agregarMaestroValidar = function($notify) {
        var calculo = $("#form-agregar [name=calculo]:checked").val();
        if (!calculo) {
            notify_error("Debe de seleccionar un m&eacute;todo de c&aacute;lculo.", $notify);
            return false;
        }

        var productos = $("#form-agregar [name=productos]:checked").val();
        if (!productos) {
            notify_error("Debe de seleccionar un grupo de productos.", $notify);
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

        valores["calculo"] = $("#form-agregar [name=calculo]:checked").val();
        valores["productos"] = $("#form-agregar [name=productos]:checked").val();
    };

    detalles.obtenRegistroMaestro = function() {
        var valores = getValoresForma("#form-master");
        return valores;
    };

    detalles.capturarDetallesWhere = function(rowdata) {
        return "compania = '"+rowdata.compania+"' AND flcompra = "+rowdata.flcompra;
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
        var $div = $("#compras-info");
        $div.empty();

        $("#form-detail [name=codigo]").focus();
    };

    detalles.guardarMaestroValores = function(valores) {
        valores["compania"] = usuario.compania;
        valores["usuario"] = usuario.usuario;

        valores["descripcion"] = "Compra: "+valores.flcompra;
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

        mensaje("<b>Compra finalizada correctamente.</b>");
    };

    detalles.imprimirMaestro = function() {
        var $flcompra = $("#form-master [name=flcompra]");
        var flcompra = $flcompra.val();

        var opciones = [
            {nombre: "Compra", funcion: "ejecutaReporte('Compra','compania="+usuario.compania+"&flcompra="+flcompra+"'); return false;"},
            {nombre: "Compra Faltantes", funcion: "ejecutaReporte('CompraFaltante','compania="+usuario.compania+"&flcompra="+flcompra+"'); return false;"},
            {nombre: "RFID", funcion: "imprimirCompraConfirmado("+flcompra+"); return false;"}
        ];
        abreOpciones("Reportes de Compras", opciones);
    };

    detalles.tengoProducto = function(record) {
        $("#form-detail [name=codigo]").val(record.codigo);
        $("#form-detail [name=descripcion]").val(record.descripcion);

        var $flcompra = $("#form-master [name=flcompra]");
        var flcompra = $flcompra.val();

        var $cantidad = $("#form-detail [name=cantidad]");
        $cantidad.val("1");

        var $costo = $("#form-detail [name=costo]");
        $costo.val(redondea(record.ultimocosto));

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
        registro(_detalles.registroDetalle, usuario.compania+"|"+flcompra+"|"+record.codigo,
            onComplete, onError, onFail);
    };

    detalles.obtenInfoCompras = function(record) {
        var $div = $("#compras-info");
        $div.empty();

        var productoHTML = "<table class=\"full_width\"><tr>"
            +"<td class=\"half_width f_size_normal\">"+record.codigo+"</td>"
            +"<td class=\"half_width t_align_r f_size_normal\">Max. <b>"+record.maximo+"</b> Min. <b>"+record.minimo
            +"</b> Existencia: <b>"+formatNumber(record.existencia)+"</b></td></tr></table>"
            +"<span class=\"f_size_medium\">"+record.descripcion+"</span>";

        var $tableProducto = $(productoHTML);
        $div.append($tableProducto);

        var comprasHTML = "<table class=\"full_width\"><thead>"
            +"<tr class=\"row-header\"><td>Fecha</td><td>Proveedor</td><td>Cantidad</td><td>Costo</td><td>%Desc</td></tr>"
            +"</thead><tbody>";

        var onAceptar = function(err) {
        };
        var onFailII = function(err) {
            error("Error al obtener la lista de registros.<br><br><b>("+
                err.status+") "+err.statusText+"</b>");
        };
        var onErrorII = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                precaucion(response.mensaje, onAceptar);
                notify_warning(response.mensaje);
            } else {
                error(response.exception, onAceptar);
                notify_error(response.exception);
            }
        };
        var onCompleteII = function(response) {
            for(var i=0; i<response.length; i++) {
                var razonsocial = response[i].razonsocial;
                comprasHTML += "<tr class=\"f_size_medium divider\"><td>"+response[i].femodificacion.substr(0,10)
                        +"</td><td class=\"forty_whith f_size_small\"><div class=\"text_overflow_width\">"+razonsocial+"</div>"
                        +"</td><td class=\"t_align_r\">"+response[i].cantidad
                        +"</td><td class=\"t_align_r\">"+formatMoney(response[i].costo)
                        +"</td><td class=\"t_align_r\">"+formatPercentage(response[i].prdescuento)+"</td></tr>";
            }
            comprasHTML += "</tbody></table>";

            var $tableCompras = $(comprasHTML);
            $div.append($tableCompras);
        };
        var where = "r.compania = '"+usuario.compania+"' AND r.status = 'FI' AND rd.codigo = '"+record.codigo+"' "
            +"ORDER BY r.femodificacion DESC LIMIT 5";
        coleccion("mx.com.quezada.web.collection.RecepcionesDetalleCollection", where,
            onCompleteII, onErrorII, onFailII);
    };

    detalles.guardarDetalleValores = function(valores) {
        var $flcompra = $("#form-master [name=flcompra]");
        var flcompra = $flcompra.val();

        valores["compania"] = usuario.compania;
        valores["flcompra"] = flcompra;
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
    
    $("#btn-detail-paquetes").click(function() {
        var $grid = $("#grid-detail");
        var selectedrowindex = $grid.jqxGrid("selectedrowindex");
        if (selectedrowindex===-1) {
            notify_warning("Debe de seleccionar un rengl&oacute;n.");
            return;
        }
        var valores = $grid.jqxGrid("getrowdata", selectedrowindex);
        buscaMultialmacenes(valores.codigo,valores.flcompra);
        initGridDetalle();
    });
    
    $("#btn-detail-imprimir").click(function() {
        imprimirDetalle();
    });

    _detalles = detalles;
}

function imprimirDetalle() {

    var $grid = $("#grid-detail");
    var selectedrowindex = $grid.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        notify_warning("Debe de seleccionar un rengl&oacute;n.");
        return;
    }

    var valores = $grid.jqxGrid("getrowdata", selectedrowindex);

    var onAceptar = function() {
        imprimirDetalleConfirmado(selectedrowindex, valores);
    };
    pregunta("&iquest;Esta seguro imprimir este detalle <b>"+valores.descripcion+"</b>?", onAceptar);
}

function imprimirDetalleConfirmado (selectedrowindex, valores) {
    var onAceptar = function(err) {
        var $btn = $("#btn-detail-imprimir");
        $btn.focus();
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
        notify_success("Registro impreso correctamente.");
    };

    var data = {
        id: "ReimprimePaquete",
        flcompra: valores.flcompra,
        codigo: valores.codigo,
        compania:valores.compania,
        origen:'compradetalle'
    };
    mvc(data, onCompleteIII, onFailII, onErrorII);
}

/*function imprimirCompra() {

    var $flcompra = $("#form-master [name=flcompra]");
    var flcompra = $flcompra.val();

    var onAceptar = function() {
        imprimirCompraConfirmado(flcompra);
    };
    pregunta("&iquest;Esta seguro imprimir <b> todas las etiquetas </b>?", onAceptar);
}*/

function imprimirCompraConfirmado (flcompra) {
    var onAceptar = function(err) {
        var $btn = $("#btn-detail-imprimir");
        $btn.focus();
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
        notify_success("Registro impreso correctamente.");
    };

    var data = {
        id: "ReimprimePaquete",
        flcompra: flcompra,
        compania:usuario.compania,
        origen:'compra'
    };
    mvc(data, onCompleteIII, onFailII, onErrorII);
}
