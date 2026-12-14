function initCaptura(rowdata) {
    var _detalles;
    var detalles = new maestroDetalleABC();
    detalles.registroMaestro = "mx.com.quezada.web.dao.entity.PedidoDAO";
    detalles.agregarMaestroHTML = "view/ventas/pedido-agregar.html";
    detalles.registroDetalle = "mx.com.quezada.web.dao.entity.PedidoDetalleDAO";
    detalles.sourceDetalle = [];
    detalles.infoPedidos = true;

    detalles.initGrid = function() {
        var _this = this;

        var parametros = {
            datafields: [
                {name: "compania", type: "string"},
                {name: "flpedido", type: "int"},
                {name: "codigo", type: "string"},
                {name: "clave", type: "string"},
                {name: "descripcion", type: "string"},
                {name: "costo", type: "number"},
                {name: "cantidad", type: "number"},
                {name: "preciolista", type: "number"},
                {name: "flpromocion", type: "int"},
                {name: "tipopromocion", type: "string"},
                {name: "valorpromocion", type: "number"},
                {name: "precio", type: "number"},
                {name: "preciocliente", type: "number"},
                {name: "importe", type: "number"},
                {name: "prdescuentocomercial", type: "number"},
                {name: "prdescuento", type: "number"},
                {name: "descuento", type: "number"},
                {name: "prieps", type: "number"},
                {name: "ieps", type: "number"},
                {name: "priva", type: "number"},
                {name: "iva", type: "number"},
                {name: "total", type: "number"},
                {name: "femodificacion", type: "string"},
                {name: "precioespecial", type: "string"},
                {name: "documento", type: "string"}
            ],
            columns: [
                {text: "Codigo", datafield: "codigo", width: "8%",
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
                {text: "Clave", datafield: "clave", width: "8%"},
                {text: "Descripci&oacute;n", datafield: "descripcion", width: "17%"},
                {text: "P.Cliente", datafield: "preciocliente", cellsalign: "right", cellsformat: "c2", width: "8%"},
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
                {text: "Promocion", datafield: "valorpromocion", cellsalign: "right", cellsformat: "f2", width: "8%"},
                {text: "Precio", datafield: "precio", cellsalign: "right", cellsformat: "c2", width: "8%"},
                {text: "Importe", datafield: "importe", cellsalign: "right", cellsformat: "c2", width: "10%",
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
                {text: "%IVA", datafield: "priva", cellsalign: "right", width: "8%",
                    cellsrenderer: function (row, columnfield, value, defaulthtml, columnproperties) {
                        return _detalles.percentageformatter(value, columnproperties);
                    }
                },
                {text: "Total", datafield: "total", cellsalign: "right", cellsformat: "c2", width: "10%",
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
            id: "clave",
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

    detalles.permiteCaptura = function(response) {
        if (response.status==="PE") {
            $("#form-master :input").removeAttr("disabled");
            $("#form-master [name=validacion]").attr("disabled", true);
            $("#form-detail :input").removeAttr("disabled");
            $("#master-comandos :input").removeAttr("disabled");
            $("#detail-comandos :input").removeAttr("disabled");
            $("#form-detail").removeClass("was-validated");
            $("#btn-validar").attr("disabled", true);
            $("#btn-cancelar").attr("disabled", true);
        } else {
            $("#form-master :input").attr("disabled", true);
            $("#form-detail :input").attr("disabled", true);
            $("#detail-comandos :input").attr("disabled", true);
            $("#btn-borrar").attr("disabled", true);
            $("#btn-guardar").attr("disabled", true);
            $("#btn-finalizar").attr("disabled", true);
            $("#btn-observaciones").attr("disabled", true);
            $("#btn-validar").attr("disabled", true);
            $("#btn-cancelar").attr("disabled", true);
            if (response.validacion!=="VA")
                $("#btn-validar").removeAttr("disabled");
            if (response.status==="FI"){
                $("#btn-cancelar").removeAttr("disabled");
                $("#btn-validar").removeAttr("disabled");
            }
        }
    };

    detalles.pasaValoresMaestro = function(response) {
        pasaValoresForma("#form-master", response);

        $("#form-master [name=prcomision]").val(redondea(response.prcomision * 100.0));

        var completeC = function(record) {
            $("#form-master [name=cliente]").attr("data-record", JSON.stringify(record));
            var $nombrecliente = $("#form-master [name=nombrecliente]");

            // Se permite editar el nombre en Cliente MOSTRADOR
            if (record.cliente==="MOSTR") {
                $nombrecliente.removeAttr("readonly");
            } else {
                $nombrecliente.attr("readonly", true);
                $nombrecliente.val(record.nombre);
            }
        };
        buscarCliente(response.cliente, completeC);

        var completeV = function(record) {
            $("#form-master [name=vendedor]").attr("data-record", JSON.stringify(record));
            $("#form-master [name=nombrevendedor]").val(record.nombre);
        };
        buscarVendedor(response.vendedor, completeV);

        var $descripcion_direccion = $("#form-master [name=descripcion_direccion]");
        $descripcion_direccion.val("");

        if (response.direccion) {
            if (response.direccion!=="") {
                var completeD = function(response) {
                    var $direccion = $("#form-master [name=direccion]");
                    $direccion.val(response.direccion);

                    _detalles.pintaDireccion(response);
                };
                var where = "d.direccion = '"+response.direccion+"'";
                busquedaDirecciones(where, completeD);
            }
        }
    };

    detalles.primeroMaestroValores = function() {
        return usuario.compania+"|0";
    };

    detalles.anteriorMaestroValores = function() {
        var $flpedido = $("#form-master [name=flpedido]");
        var flpedido = $flpedido.val();

        return usuario.compania+"|"+flpedido;
    };

    detalles.siguienteMaestroValores = function() {
        var $flpedido = $("#form-master [name=flpedido]");
        var flpedido = $flpedido.val();

        return usuario.compania+"|"+flpedido;
    };

    detalles.ultimoMaestroValores = function() {
        return usuario.compania+"|0";
    };

    detalles.buscaMaestroValores = function() {
        return rowdata.compania+"|"+rowdata.flpedido;
    };

    detalles.initialize = function() {
        var _this = this;

        _this.headerPromocion = "<div class=\"border-bottom w-100 pb-1 pt-1\" style=\"background-color: #e2ffde;\">"
            +"<div>"
            +"<span class=\"f_size_medium\">@descripcion@</span>"
            +"</div>"
            +"</div>";

        _this.detallePromocion = "<div class=\"border-bottom w-100 pb-1 pt-1\" style=\"background-color: #e2ffde;\" id=\"pedido-promocion-@flpromocion@\" data-record='@registro@'>"
            +"<div>"
            +"<span class=\"f_size_medium f_weight_bold\">@dspromocion@</b></span>"
            +"</div>"
            +"</div>";

        $("#btn-observaciones").click(function() {
            _this.observacionesPedido();
        });
        $("#btn-validar").click(function() {
            _this.validarPedido();
        });
        $("#btn-cancelar").click(function() {
            _this.cancelarPedido();
        });
        
        var $chofer = $("#form-master [name=surtidor]");
        var $almacen = $("#form-master [name=almacen]");
        
        var completeII = function(record){
            //_detalles.pasaChofer(record);
            $chofer.val(record.surtidor);
            $almacen.val(record.almacen);
            
        };
        
        autoBusquedaSurtidor($chofer, completeII);
        $almacen.focus();

        _this.$codigo = $("#form-detail [name=codigo]");

        var complete = function(record) {
            _detalles.tengoProducto(record);
        };
        autoBusquedaCodigo(_this.$codigo, complete);

        var $preciocliente = $("#form-detail [name=preciocliente]");

        var $cantidad = $("#form-detail [name=cantidad]");
        $cantidad.keydown(function(e) {
            var key = e.keyCode;
            switch(key) {
                case 13:
                    var complete = function(response) {
                        var preciosimp = redondea(response.detalle.precio);
                        var precioscliente = redondea(response.detalle.preciocliente);

                        $preciocliente.val(precioscliente);
                        $preciolista.val(preciosimp);
                        $precio.val(preciosimp);
                        $precio.select();
                        $precio.focus();
                    };
                    _detalles.calculaPrecio($cantidad, complete);
                    return false;
                case 27:
                    _detalles.limpiarDetalle();
                    return false;
            }
        });

        var $preciolista = $("#form-detail [name=preciolista]");

        var $valorpromocion = $("#form-detail [name=valorpromocion]");
        $valorpromocion.keydown(function(e) {
            var key = e.keyCode;
            switch(key) {
                case 13:
                    _detalles.validaPromocion($valorpromocion, $preciolista, $precio, $prdescuento);
                    return false;
                case 27:
                    _detalles.limpiarDetalle();
                    return false;
            }
        });

        var $precio = $("#form-detail [name=precio]");
        $precio.keydown(function(e) {
            var key = e.keyCode;
            switch(key) {
                case 13:
                    _detalles.validaPrecio($valorpromocion, $preciolista, $precio, $prdescuento);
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

        $("#btn-direccion").click(function() {
            // Necesarios para que el foco este presente en el grid de busqueda
            $("#titulo").focus();
            $(window).scrollTop(0);
            _this.buscaDireccion();
        });
        
        $("#btn-direccion-manual").click(function() {
            // Necesarios para que el foco este presente en el grid de busqueda
            $("#titulo").focus();
            $(window).scrollTop(0);
            $("#form-master [name=descripcion_direccion]").removeAttr("readonly");
        });

        if (rowdata) {
            _this.buscaMaestro();
        }

        notify_info("Listo.");
    };
    
    detalles.pasaChofer = function(response){
        var $chofer = $("#form-master [name=surtidor]");
        var $almacen = $("#form-master [name=almacen]");
        
        var almacen = response.almacen;
        var chofer = response.surtidor;
        
        $almacen.val(almacen);
        $chofer.val(chofer);
    };

    detalles.buscaDireccion = function() {
        var _this = this;

        var valores = getValoresForma("#form-master");

        var completeD = function(response) {
            var $direccion = $("#form-master [name=direccion]");
            $direccion.val(response.direccion);

            _this.pintaDireccion(response);
        };
        var where = "d.direccion IN (SELECT direccion FROM ClienteDireccion WHERE compania = '"+valores.compania+"' AND cliente = '"+valores.cliente+"')";
        busquedaDirecciones(where, completeD);
    };

    detalles.pintaDireccion = function(response) {
        var $descripcion_direccion = $("#form-master [name=descripcion_direccion]");

        var direccion_descripcion = response.calle
            +(response.noexterior==="" ? "" : " No. Ext. "+response.noexterior)
            +(response.nointerior==="" ? "" : " No. Int. "+response.nointerior);
        if (response.colonia) {
            direccion_descripcion = direccion_descripcion
                +"\n"+response.dscolonia+", "+response.dspoblacion
                +"\n"+response.dsentidadfederativa+", "+response.dspais;
        }
        direccion_descripcion = direccion_descripcion+" C.P.: "+response.codigopostal;

        $descripcion_direccion.val(direccion_descripcion);
    };

    detalles.muestraPromociones = function(promociones, detalle) {
        var _this = this;

        _this.$pedidoinfo.empty();

        if (promociones.length > 0) {
            var headerHTML = replaceAll(_this.headerPromocion, "@descripcion@", promociones[0].descripcion);

            var $divRow = $(headerHTML);
            _this.$pedidoinfo.append($divRow);
        }

        for(var indx=0; indx<promociones.length; indx++) {
            //var dspromocion = "En la compra de "+promociones[indx].escala+" "+detalle.unidadmedida+", obtenga el ";
            var dspromocion = "Obtenga el ";
            if (promociones[indx].tipo==="D")
                dspromocion += formatPercentage(promociones[indx].prdescuento)+" de descuento.";
            else if (promociones[indx].tipo==="P")
                dspromocion += "precio de "+formatMoney(promociones[indx].precio);

            var promocionHtml = replaceAll(_this.detallePromocion, "@flpromocion@", promociones[indx].flpromocion);
            promocionHtml = replaceAll(promocionHtml, "@dspromocion@", dspromocion);
            promocionHtml = replaceAll(promocionHtml, "@registro@", JSON.stringify(promociones[indx]));

            var $divRow = $(promocionHtml);
            $divRow.click(function() {
                _this.eligePromocion($(this));
            });

            _this.$pedidoinfo.append($divRow);
        }
    };

    detalles.agregarMaestroInit = function() {
        var $vendedor = $("#form-agregar [name=vendedor]");
        var $nombrevendedor = $("#form-agregar [name=nombrevendedor]");
        var $cliente = $("#form-agregar [name=cliente]");
        var $nombrecliente = $("#form-agregar [name=nombrecliente]");

        var $notify = $("#agregar-notificacion");

        var completeV = function(record) {
            $vendedor.val(record.vendedor);
            $nombrevendedor.val(record.nombre);
        };
        var errorV = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje, $notify);
            } else {
                notify_error(response.exception, $notify);
            }
        };
        autoBusquedaVendedor($vendedor, completeV, errorV);

        var completeC = function(record) {
            $cliente.val(record.cliente);
            $nombrecliente.val(record.nombre);

            $vendedor.val(record.vendedor);
            buscarVendedor(record.vendedor, completeV);
        };
        var errorC = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje, $notify);
            } else {
                notify_error(response.exception, $notify);
            }
        };
        autoBusquedaCliente($cliente, completeC, errorC);

        $cliente.focus();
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
        return "compania = '"+rowdata.compania+"' AND flpedido = "+rowdata.flpedido;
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

        if (valores["clavepais"]==="")
            delete valores["clavepais"];
        if (valores["validarprecios"]==="")
            delete valores["validarprecios"];
        if (valores["observaciones"]==="")
            delete valores["observaciones"];

        valores["descripcion"] = "Pedido: "+valores.flpedido+" ["+valores.referencia+"]";
    };

    detalles.guardarMaestroConfirmadoOnComplete = function(response) {
        pasaValoresForma("#form-master", response);

        $("#form-master [name=prcomision]").val(redondea(response.prcomision * 100.0));
        $("#form-master [name=almacen]").val(response.almacen);
        $("#form-master [name=surtidor]").val(response.surtidor);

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

        $("#form-master [name=prcomision]").val(redondea(response.prcomision * 100.0));

        notify_info("Listo.");

        mensaje("<b>Pedido finalizado correctamente.</b>");
    };

    detalles.imprimirMaestro = function() {
        var $flpedido = $("#form-master [name=flpedido]");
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

            var $flpedido = $("#form-master [name=flpedido]");
            var flpedido = $flpedido.val();

            var $cantidad = $("#form-detail [name=cantidad]");
            $cantidad.val("1");

            var $preciolista = $("#form-detail [name=preciolista]");
            $preciolista.val("0");
            var $flpromocion = $("#form-detail [name=flpromocion]");
            $flpromocion.val("0");
            var $tipopromocion = $("#form-detail [name=tipopromocion]");
            $tipopromocion.val("");
            var $valorpromocion = $("#form-detail [name=valorpromocion]");
            $valorpromocion.val("0");
            var $precio = $("#form-detail [name=precio]");
            $precio.val("0");

            var $prdescuentocomercial = $("#form-detail [name=prdescuentocomercial]");
            $prdescuentocomercial.val("0.0");
            var $prdescuento = $("#form-detail [name=prdescuento]");
            $prdescuento.val("0.0");

            var $preciocliente = $("#form-detail [name=preciocliente]");
            $preciocliente.val("0");

            var onAceptar = function(response) {
                $cantidad.select();
                $cantidad.focus();

                if (response) {
                    var precio = redondea(response.detalle.precio);
                    $precio.val(precio);
                    var precioscliente = redondea(response.detalle.preciocliente);
                    $preciocliente.val(precioscliente);
                }

                notify_info("Listo.");
            };
            var onFail = function(err) {
                var msg = "Error al ejecutar la accion en el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
                notify_error(msg);
            };
            var onError = function(response) {
                if (response.exception.indexOf("WebException")!==-1) {
                    if (response.mensaje.indexOf("No existe este registro")!==-1) {
                        _this.calculaPrecio($cantidad, onAceptar);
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
                $preciocliente.val(redondea(response.preciocliente));
                $preciolista.val(redondea(response.preciolista));
                $flpromocion.val(response.flpromocion);
                $tipopromocion.val(response.tipopromocion);
                $valorpromocion.val(redondea(response.valorpromocion));
                $precio.val(redondea(response.precio));
                $prdescuentocomercial.val(redondea(response.prdescuentocomercial * 100.0));
                $prdescuento.val(redondea(response.prdescuento * 100.0));

                _this.calculaPrecio($cantidad, onAceptar);
            };
            notify_secondary("Buscando el registro de detalle ...");
            registro(_detalles.registroDetalle, usuario.compania+"|"+flpedido+"|"+record.codigo+"|"+record.clave,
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
        if (record.existencia<=0.0) {
            if (_this.faltaexistenciadetener) {
                error("Este producto <b>"+record.descripcion+"</b> no tiene existencia, <b>no se puede Pedir</b>.", onAceptarII);
                return;
            } else if (_this.faltaexistencia) {
                warning = true;
                precaucion("Este producto <b>"+record.descripcion+"</b> no tiene existencia.", onContinuar);
            }
        }

        if (!warning)
            onContinuar();
    };

    detalles.calculaPrecio = function($cantidad, complete) {
        var _this = this;

        var onAceptar = function() {
            $cantidad.select();
            $cantidad.focus();
        };

        var cliente = $("#form-master [name=cliente]").attr("data-record");
        cliente = JSON.parse(cliente);

        var $prdescuentocomercial = $("#form-detail [name=prdescuentocomercial]");
        $prdescuentocomercial.val(redondea(!cliente.prdescuento ? 0 : cliente.prdescuento));
        var $prdescuento = $("#form-detail [name=prdescuento]");
        $prdescuento.val(redondea(!cliente.prdescuento ? 0 : cliente.prdescuento));

        var $listaprecio = $("#form-detail [name=listaprecio]");
        $listaprecio.val(cliente.listaprecio);

        var onFail = function(err) {
            error("Error al ejecutar al agregar el detalle.<br><br><b>("+
                err.status+") "+err.statusText+"</b>", onAceptar);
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
            _this.$pedidoinfo.empty();
            if (response.promociones)
                $cantidad.val(response.cantidad);

            complete(response);
        };
        var data = {
            id: "CalculaPrecioVenta",
            compania: cliente.compania,
            cliente: cliente.cliente,
            codigo: _this.$codigo.val(),
            listaprecio: $listaprecio.val(),
            cantidad: $cantidad.val()
        };
        mvc(data, onComplete, onFail, onError);
    };

    detalles.eligePromocion = function($div) {
        var _this = this;

        var _promocion = $div.attr("data-record");
        var record = JSON.parse(_promocion);

        var $flpromocion = $("#form-detail [name=flpromocion]");
        $flpromocion.val(record.flpromocion);
        var $tipopromocion = $("#form-detail [name=tipopromocion]");
        $tipopromocion.val(record.tipo);
        var $valorpromocion = $("#form-detail [name=valorpromocion]");
        if (record.tipo==="P")
            $valorpromocion.val(record.precio);
        else if (record.tipo==="D")
            $valorpromocion.val(redondea(record.prdescuento*100.0));
        $valorpromocion.attr("data-record", JSON.stringify(record));

        $valorpromocion.select();
        $valorpromocion.focus();
    };

    detalles.validaPromocion = function($valorpromocion, $preciolista, $precio, $prdescuento) {
        var _this = this;

        var _promocion = $valorpromocion.attr("data-record");
        var record = JSON.parse(_promocion);
        var valorpromocion = redondea($valorpromocion.val());

        if (record.tipo==="P"
            && valorpromocion!==redondea(record.precio)) {
            // Quita la Promocion
            var $flpromocion = $("#form-detail [name=flpromocion]");
            $flpromocion.val("0");
            var $tipopromocion = $("#form-detail [name=tipopromocion]");
            $tipopromocion.val("");
            $valorpromocion.val("0");

            $precio.select();
            $precio.focus();

            return;
        }
        if (record.tipo==="D"
            && valorpromocion!==redondea(record.prdescuento*100.0)) {
            // Quita la Promocion
            var $flpromocion = $("#form-detail [name=flpromocion]");
            $flpromocion.val("0");
            var $tipopromocion = $("#form-detail [name=tipopromocion]");
            $tipopromocion.val("");
            $valorpromocion.val("0");

            $precio.select();
            $precio.focus();

            return;
        }

        // Iguala el precio al precio de lista
        $precio.val($preciolista.val());

        // Se agrega sin descuento
        $prdescuento.val("0");

        _this.guardarDetalle();
    };

    detalles.validaPrecio = function($valorpromocion, $preciolista, $precio, $prdescuento) {
        var _this = this;

        var preciolista = redondea($preciolista.val());
        var precio = redondea($precio.val());

        if (precio!==preciolista) {
            // Quita la Promocion
            var $flpromocion = $("#form-detail [name=flpromocion]");
            $flpromocion.val("0");
            var $tipopromocion = $("#form-detail [name=tipopromocion]");
            $tipopromocion.val("");
            $valorpromocion.val("0");

            // Se agrega sin descuento
            $prdescuento.val("0");

            _this.guardarDetalle();
            return;
        }

        $prdescuento.select();
        $prdescuento.focus();
    };

    detalles.guardarDetalleValores = function(valores) {
        var $flpedido = $("#form-master [name=flpedido]");
        var $clavepais = $("#form-master [name=clavepais]");

        valores["compania"] = usuario.compania;
        valores["flpedido"] = $flpedido.val();
        valores["clavepais"] = $clavepais.val();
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

    detalles.observacionesPedido = function() {
        var _this = this;

        if (!_this.validaDatosMaestro())
            return;

        var valores = getValoresForma("#form-master");
        valores["compania"] = usuario.compania;

        if (valores["flpedido"]==="")
            return;

        var complete = function(response) {
            $("#form-master [name=observaciones]").val(response.flobservaciones);
        };
        dialogoObservacionesPedido(valores, "observaciones", true, complete);
    };

    detalles.validarPedido = function() {
        var _this = this;

        if (!_this.validaDatosMaestro())
            return;

        var valores = getValoresForma("#form-master");
        valores["compania"] = usuario.compania;
        valores["usuario"] = usuario.usuario;
        valores["id"] = "ValidarPedido";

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
            if (response.pedido.status==="DP")
                msg = "Pedido Detenido por Precios.";
            if (response.pedido.status==="DC")
                msg = "Pedido Detenido por Crédito.";
            if (response.pedido.status==="AS")
                msg = "Pedido Asignado correctamente.";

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
    _detallesAux = _detalles;
    
    $("#btn-detail-upload").removeAttr("disabled");
    $("#btn-detail-picture").removeAttr("disabled");
}

function subeImagen() {
    var $grid = $("#grid-detail");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ningun registro.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    for(var indx=0; indx<rowindexes.length; indx++) {
        var selectedrowindex = rowindexes[indx];
        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata) {
            var complete = function(response) {
                $modalDialog3.modal("hide");
            };
            dialogoImagePedido(rowdata, true, complete);
        }
        break;
    }
}

function verImagen() {
    var $grid = $("#grid-detail");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ningun registro.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    for(var indx=0; indx<rowindexes.length; indx++) {
        var selectedrowindex = rowindexes[indx];
        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata) {
            var myWindow = window.open("", "Img", "width=400,height=400");
            myWindow.document.write('<img src="/pmna-static/'+rowdata.compania+'_'+rowdata.flpedido+'_'+rowdata.codigo+'.jpg" width="100%" />');
        }
        break;
    }
}

function cargaProductosRFID() {
    var fl =  $("#form-master [name=flpedido]").val();
    if(fl == "" || fl == undefined || fl == null){
        var msg = "Agregar datos de la venta";
        precaucion(msg);
        notify_warning(msg);
    }else{
        var onComplete = function(response) {
            var $content = $(response);

            var cargar;

            var aceptar = function() {
                var productos = $("#form-seleccion-productos-rfid [name=lista-productos]").val();
                cargar = {
                    productos: productos
                };

                $modalDialog3.modal("hide");
            };

            var $buttonAceptar = $("<button type=\"button\" class=\"btn btn-outline-success\">Aceptar</button>");
            $buttonAceptar.click(function() {
                aceptar();
            });
            var $buttonCancelar = $("<button type=\"button\" class=\"btn btn-outline-secondary\">Cancelar</button>");
            $buttonCancelar.click(function() {
                cargar = undefined;
                $modalDialog3.modal("hide");
            });

            $("#modalDialog3Label").html("Selecci&oacute;n");
            $("#modalDialog3Document").addClass("modal-lg");
            $("#modalDialog3Header").removeClass();
            $("#modalDialog3Header").addClass("modal-header bg-info text-white");
            $("#modalDialog3Body").empty();
            $("#modalDialog3Body").append($content);
            $("#modalDialog3Footer").empty();
            $("#modalDialog3Footer").append($buttonCancelar);
            $("#modalDialog3Footer").append($buttonAceptar);


            $modalDialog3.unbind("shown.bs.modal");
            $modalDialog3.on("shown.bs.modal", function () {
                $buttonCancelar.focus();
            });
            $modalDialog3.unbind("hidden.bs.modal");
            $modalDialog3.on("hidden.bs.modal", function() {
                if (cargar) {
                    cargaProductosRFIDValidado(cargar);
                }
            });

            $modalDialog3.modal({
                keyboard: false,
                backdrop: "static"
            });
        };

        loadPage("view/catalogos/productos-seleccion-rfid.html", onComplete);
    }
}

function cargaProductosRFIDValidado(cargar) {
    var $btncargaproductos = $("#btn-carga-productos-rfid");
    var $flpedido = $("#form-master [name=flpedido]");
    var valores = {
        compania: usuario.compania,
        flpedido: parseInt($flpedido.val()),
        productos: cargar.productos
    };

    var onAceptar = function() {
        $btncargaproductos.select();
        $btncargaproductos.focus();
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
        verificaPedido(response);
        mensaje("Carga de Productos terminada correctamente.");
    };
    notify_info("Cargando Productos al Pedido ...");
    accion("mx.com.quezada.web.dao.entity.PedidoDetalleDAO", "carga", JSON.stringify(valores),
        onComplete, onError, onFail);
}

function verificaPedido(response) {
    var valores = getValoresForma("#form-master");
    initCaptura(valores);
    notify_success("Listo.");
}
