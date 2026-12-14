
function initCaptura(rowdata) {
    var _detalles;
    var detalles = new maestroDetalleABC();
    detalles.registroMaestro = "mx.com.quezada.web.dao.entity.TraspasoDAO";
    detalles.agregarMaestroHTML = "view/almacen/traspaso-agregar.html";
    detalles.registroDetalle = "mx.com.quezada.web.dao.entity.TraspasoDetalleDAO";
    detalles.sourceDetalle = [];
    detalles.infoPedidos = false;

    detalles.initGrid = function() {
        var _this = this;

        var parametros = {
            datafields: [
                {name: "compania", type: "string"},
                {name: "fltraspaso", type: "int"},
                {name: "codigo", type: "string"},
                {name: "clave", type: "string"},
                {name: "descripcion", type: "string"},
                {name: "cantidad", type: "number"},
                {name: "surtido", type: "number"},
                {name: "recibido", type: "number"},
            ],
            columns: [
                {text: "Codigo", datafield: "codigo", width: "15%",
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
                {text: "Clave", datafield: "clave", width: "15%"},
                {text: "Descripci&oacute;n", datafield: "descripcion", width: "35%"},
                {text: "Cantidad", datafield: "cantidad", cellsalign: "right", width: "10%",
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
                {text: "Can. Salida", datafield: "surtido", width: "10%"},
                {text: "Can. Entrada", datafield: "recibido", width: "10%"}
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
        });
    };

    detalles.permiteCaptura = function(response) {
        if (response.status==="PE") {
            $("#form-master :input").removeAttr("disabled");
            $("#form-detail :input").removeAttr("disabled");
            $("#master-comandos :input").removeAttr("disabled");
            $("#detail-comandos :input").removeAttr("disabled");
            $("#form-detail").removeClass("was-validated");
            $("#btn-cancelar").attr("disabled", true);
        } else {
            $("#form-master :input").attr("disabled", true);
            $("#form-detail :input").attr("disabled", true);
            $("#detail-comandos :input").attr("disabled", true);
            $("#btn-borrar").attr("disabled", true);
            $("#btn-guardar").attr("disabled", true);
            $("#btn-cancelar").attr("disabled", true);
            $("#btn-finalizar").attr("disabled", true);
            $("#btn-agregar").attr("disabled", true);
        }
    };

    detalles.pasaValoresMaestro = function(response) {
        pasaValoresForma("#form-master", response);

        var completeV = function(record) {
            $("#form-master [name=numalmacendestino]").attr("data-record", JSON.stringify(record));
            $("#form-master [name=almacendestino]").val(record.descripcion);
        };
        buscarAlmacenDestino(response.numalmacendestino, completeV);

        var completeC = function(record) {
            
            $("#form-master [name=numalmacenorigen]").attr("data-record", JSON.stringify(record));
            $("#form-master [name=almacenorigen]").val(record.descripcion);
        };
        buscarAlmacenOrigen(response.numalmacenorigen, completeC);
        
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

    detalles.buscaMaestroValores = function() {
        return rowdata.compania+"|"+rowdata.fltraspaso;
    };

    detalles.initialize = function() {
        var _this = this;
        
        $("#btn-validar").click(function() {
            _this.validarTraspaso();
        });

        _this.$codigo = $("#form-detail [name=codigo]");

        var complete = function(record) {
            _detalles.tengoProducto(record);
        };
        autoBusquedaCodigo(_this.$codigo, complete);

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

        var $grid = $("#grid-detail");

        var $div = $("<div class=\"border border-info rounded\" id=\"pedidos-info\"></div>");
        $div.css("opacity", "1");
        $div.css("background-color", "white");
        $div.css("position", "absolute");
        $div.css("overflow-y", "scroll");
        $div.css("top", ($grid.position().top + ($grid.height() / 3) + 100)+"px");
        $div.css("left", ($grid.position().left + (($grid.width() / 3) * 2) - 18)+"px");
        $div.css("width", ($grid.width() / 3)+"px");
        $div.css("height", ($grid.height() / 3)+"px");

        $grid.parent().append($div);

        _this.$pedidoinfo = $("#pedidos-info");
        //_this.$pedidoinfo.addClass("invisible");

        $("#btn-info-pedidos").click(function() {
            var $div = $("#pedidos-info");
            var $button = $(this);
            _detalles.infoPedidos = !$button.hasClass("active");
            if (_detalles.infoPedidos) {
                $div.removeClass("invisible");
                $button.addClass("active");
            } else {
                $div.addClass("invisible");
                $div.empty();
                $button.removeClass("active");
            }
        });

        if (rowdata) {
            _this.buscaMaestro();
        }

        notify_info("Listo.");
    };

    detalles.agregarMaestroInit = function() {
        var $numalmacenorigen = $("#form-agregar [name=numalmacenorigen]");
        var $almacenorigen = $("#form-agregar [name=almacenorigen]");
        var $numalmacendestino = $("#form-agregar [name=numalmacendestino]");
        var $almacendestino = $("#form-agregar [name=almacendestino]");

        var $notify = $("#agregar-notificacion");
        
        var completeV = function(record) {
            $numalmacendestino.val(record.almacen);
            $almacendestino.val(record.descripcion);
        };
        var errorV = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje, $notify);
            } else {
                notify_error(response.exception, $notify);
            }
        };
        autoBusquedaAlmacenDestino($numalmacendestino, completeV, errorV);
        
        var completeC = function(record) {
            $numalmacenorigen.val(record.almacen);
            $almacenorigen.val(record.descripcion);
            /*
            $numalmacendestino.val(record.almacen);
            buscarAlmacenDestino(record.almacen, completeV);
            */
        };
        var errorC = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje, $notify);
            } else {
                notify_error(response.exception, $notify);
            }
        };
        autoBusquedaAlmacenOrigen($numalmacenorigen, completeC, errorC);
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
        var _this = this;

        _this.$pedidoinfo.empty();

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
        var $flpedido = $("#form-master [name=fltraspaso]");
        var flpedido = $flpedido.val();

        //var opciones = [
        //    {nombre: "Pedido", funcion: "ejecutaReporte('Pedido','compania="+usuario.compania+"&flpedido="+flpedido+"'); return false;"}
        //];
        //abreOpciones("Reportes de Pedido", opciones);

        var aceptar = function() {
            var impresionticketcomando = usuario.configuracion["impresionticketcomando"];
            if (impresionticketcomando && impresionticketcomando!=="") {
                var onFailII = function(err) {
                    var mensaje = "Error al imprimir el Pedido.<br><br><b>("+err.status+") "+err.statusText+"</b>";
                    notify_error(mensaje);
                };
                var onErrorII = function(response) {
                    if (response.exception.indexOf("WebException")!==-1) {
                        notify_warning(response.mensaje);
                    } else {
                        notify_error(response.exception);
                    }
                };
                var onCompleteII = function(response) {
                };
                var data = {
                    id: "ImpresionPedido",
                    compania: usuario.compania,
                    flpedido: flpedido,
                    impresiontxt: usuario.configuracion["impresionventatxt"],
                    comando: impresionticketcomando
                };
                mvc(data, onCompleteII, onFailII, onErrorII);

            } else {
                var params = "compania="+usuario.compania+"&flpedido="+flpedido;
                if (usuario.configuracion["impresionventatxt"]==="1")
                    top.location = "/erp/TextoPlano?texto=PedidoTicket&"+params;
                else
                    top.location = "/erp/Reporteador?reporte=PedidoTicket&"+params;
            }
        };
        if (usuario.configuracion["impresionventasiempre"]==="1") {
            aceptar();
        } else {
            pregunta("&iquest;Desea imprimir el Ticket de Pedido?", aceptar);
        }
    };

    detalles.tengoProducto = function(record) {
        var _this = this;

        var onContinuar = function() {
            _this.$codigo.val(record.codigo);
            _this.$codigo.attr("data-record", JSON.stringify(record));

            $("#form-detail [name=clave]").val(record.clave);
            $("#form-detail [name=descripcion]").val(record.descripcion);

            var $fltraspaso = $("#form-master [name=fltraspaso]");
            var fltraspaso = $fltraspaso.val();

            var $cantidad = $("#form-detail [name=cantidad]");
            $cantidad.val("1");

            var onAceptar = function(response) {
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
                        $cantidad.val(response.cantidad);
                        $cantidad.select();
                        $cantidad.focus();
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
            };
            notify_secondary("Buscando el registro de detalle ...");
            registro(_detalles.registroDetalle, usuario.compania+"|"+fltraspaso+"|"+record.codigo,
                onComplete, onError, onFail);
        };

        var onAceptarII = function() {
            _this.$codigo.select();
            _this.$codigo.focus();
        };

        var warning = false;
        if (record.status==="B") {
            error("Este producto <b>"+record.descripcion+"</b> esta con estado Baja.", onAceptarII);
            return;
        }
        if (record.clasificacion!=="V") {
            error("Este producto <b>"+record.descripcion+"</b> no tiene la clasificaci&oacute;n de Venta.", onAceptarII);
            return;
        }

        if (!warning)
            onContinuar();
    };

    detalles.guardarDetalleValores = function(valores) {
        var $fltraspaso = $("#form-master [name=fltraspaso]");

        valores["compania"] = usuario.compania;
        valores["fltraspaso"] = $fltraspaso.val();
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

    detalles.validarTraspaso = function() {
        var _this = this;

        if (!_this.validaDatosMaestro())
            return;

        var valores = getValoresForma("#form-master");
        valores["compania"] = usuario.compania;
        valores["usuario"] = usuario.usuario;
        valores["id"] = "ValidarTraspaso";

        var $btnvalidar = $("#btn-validar");

        var onAceptar = function() {
            $btnvalidar.focus();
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
            pasaValoresForma("#form-master", response.pedido);
            notify_info("Listo.");

            var msgs = "";
            for (var indx=0; indx<response.mensajes.length; indx++)
                msgs += response.mensajes[indx].msg+"<br>";
            if (msgs.length>0)
                msgs = "<font color=red>"+msgs+"</font><br>";

            var msg = "";
            if (response.traspaso.status==="DP")
                msg = "Pedido Detenido por Precios.";
            if (response.traspaso.status==="DC")
                msg = "Pedido Detenido por Crédito.";
            if (response.traspaso.status==="AS")
                msg = "Traspaso Asignado correctamente.";

            mensaje(msgs+"<b>"+msg+"</b>");
        };
        notify_info("Validando el registro ...");
        mvc(valores, onComplete, onFail, onError);
    };

    detalles.cancelarPedido = function() {
        var _this = this;

        if (!_this.validaDatosMaestro())
            return;

        var valores = getValoresForma("#form-master");

        if (valores.status!=="FI") {
            var msg = "Este Pedido ["+rowdata.flpedido+"] no esta con estado FI.";
            precaucion(msg);
            notify_warning(msg);
            return;
        }

        var registros = valores.compania+";"+valores.flpedido+"|";

        var cancelar = function() {
        };
        var aceptar = function() {
            _detalles.cancelarPedidoConfirmado(valores, registros);
        };
        pregunta("&iquest;Realmente desea Cancelar el Pedido <b>["+valores.flpedido+"]</b>", aceptar, cancelar);
    };

    detalles.cancelarPedidoConfirmado = function(valores, registros) {
        var _this = this;

        valores["compania"] = usuario.compania;
        valores["usuario"] = usuario.usuario;
        valores["id"] = "CancelarPedidos";
        valores["registros"] = registros;

        var $btncancelar = $("#btn-cancelar");

        var onAceptar = function() {
            $btncancelar.focus();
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
            valores.status = "CA";

            _detalles.permiteCaptura(valores);

            pasaValoresForma("#form-master", valores);

            mensaje("<b>Cancelacion de Pedidos terminada correctamente.</b>");
            notify_info("Listo.");
        };
        notify_info("Cancelando el registro ...");
        mvc(valores, onComplete, onFail, onError);
    };

    detalles.initCaptura();

    _detalles = detalles;
}


