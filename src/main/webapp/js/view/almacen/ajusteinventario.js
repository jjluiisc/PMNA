
function initCatalogo() {
    var _catalogo;
    var catalogo = new catalogoABC();
    catalogo.registroCatalogo = "mx.com.quezada.web.dao.entity.AjusteInventarioDAO";

    catalogo.initialize = function() {
        var $compania = $("#datos [name=compania]");
        $compania.val(usuario.compania);
        var onComplete = function(response) {
            var $razonsocial = $("#datos [name=compania_razonsocial]");
            $razonsocial.val(response.razonsocial);
        };
        buscarCompania(usuario.compania, onComplete);

        $("#btn-carga-ajustes").click(function() {
            _catalogo.cargaAjustes();
        });
        $("#btn-ejecuta-carga-ajustes").click(function() {
            _catalogo.ejecutaCargaAjustes();
        });

        var $almacen = $("#datos [name=almacen]");
        var $nombrealmacen = $("#datos [name=nombrealmacen]");
        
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

        $almacen.focus();
        
        var $codigo = $("#datos [name=codigo]");
        var $descripcion = $("#datos [name=descripcion]");

        var completeC = function(record) {
            $codigo.val(record.codigo);
            $descripcion.val(record.descripcion);
        };
        var errorC = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje, $notify);
            } else {
                notify_error(response.exception, $notify);
            }
        };
        autoBusquedaCodigos($codigo, completeC, errorC);
        
        $codigo.focus();
        
        var $motivo = $("#datos [name=motivo]");
        var $descripcionmotivo = $("#datos [name=descripcionmotivo]");

        var completeM = function(record) {
            $motivo.val(record.motivo);
            $descripcionmotivo.val(record.descripcion);
        };
        var errorM = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje, $notify);
            } else {
                notify_error(response.exception, $notify);
            }
        };
        autoBusquedaMotivos($motivo, completeM, errorM);
        
        $motivo.focus();
        
        notify_info("Listo.");
    };
    
    catalogo.nuevoRegistroValores = function() {
        var $compania = $("#datos [name=compania]");
        var compania = $compania.val();
        if (compania==="") {
            $compania.focus();
            return;
        }

        var valores = {
            compania: compania
        };
        return JSON.stringify(valores);
    };

    catalogo.nuevoRegistroOnComplete = function(response) {
        var $idajuste = $("#datos [name=idajuste]");
        $idajuste.val(response.idajuste);

        notify_info("Listo.");
    };
    
    catalogo.buscarRegistrosOnComplete = function(response) {
        pasaValoresForma("#datos", response);
        notify_info("Listo.");
        
        ///////////////////////////////////////////////////////////
        var $almacen = $("#datos [name=almacen]");
        var $nombrealmacen = $("#datos [name=nombrealmacen]");
        busquedaReferencias("AlmacenDAO", $almacen, $nombrealmacen);
        ///////////////////////////////////////////////////////////
        var $codigo = $("#datos [name=codigo]");
        var $descripcion = $("#datos [name=descripcion]");
        busquedaReferencias("ProductoDAO", $codigo, $descripcion);
        ///////////////////////////////////////////////////////////
        var $motivo = $("#datos [name=motivo]");
        var $descripcionmotivo = $("#datos [name=descripcionmotivo]");
        busquedaReferencias("MotivoAjusteDAO", $motivo, $descripcionmotivo);
        ///////////////////////////////////////////////////////////
    };

    catalogo.buscarRegistrosValores = function() {
        var $idajuste = $("#datos [name=idajuste]");
        var idajuste = $idajuste.val();

        return usuario.compania+"|"+idajuste;
    };

    catalogo.buscarRegistrosBusqueda = function(complete, error) {
        var $idajuste = $("#datos [name=idajuste]");

        busquedaAjustes(usuario.compania, $idajuste.val(), complete, error);
    };

    catalogo.buscarRegistrosOnAceptar = function() {
        var $idajuste = $("#datos [name=idajuste]");
        $idajuste.select();
        $idajuste.focus();
    };

    catalogo.guardarRegistroOnComplete = function(response) {
        notify_success("Registro guardado correctamente.");
    };

    catalogo.borrarRegistroConfirmadoOnComplete = function(response) {
        notify_success("Registro borrado correctamente.");

        _catalogo.limpiarRegistro();
    };

    catalogo.limpiarRegistroInit = function() {
        var $idajuste = $("#datos [name=idajuste]");
        $idajuste.focus();
    };

    catalogo.cargaAjustes = function() {
        var $div = $("#div-carga-ajustes");
        if ($div.hasClass("invisible")) {
            $div.removeClass("invisible");
            $("#form-carga-ajustes [name=compania]").val(usuario.compania);
            $("#form-carga-ajustes [name=usuario]").val(usuario.usuario);
        } else {
            $div.addClass("invisible");
        }
    };

    catalogo.ejecutaCargaAjustes = function() {
        var $form = $("#form-carga-ajustes");
        var pass = validaDatosForma($form);
        if (!pass) {
            notify_error("Hay errores con los datos, favor de corregirlos.");
            return;
        }

        wm();

        $("#form-carga-ajustes").submit(function (e) {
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
                        _catalogo.terminaCargaAjustes(response);
                        mensaje("<b>Carga de Ajustes de Inventario terminada correctamente.</b><br>"
                            +"Registros: "+response.registros+" Actualizados: "+response.registrosActualizados+"<br>");
                        download("Descarga?archivo="+response.archivoLog);
                        notify_info("Listo.");
                    }
                },
                fail: function(err) {
                    cwm();
                    notify_error("Error al ejecutar la carga de ajustes.<br><b>("+err.status+") "+err.statusText+"</b>");
                },
                error: function (jqXHR, textStatus, errorThrown) {
                    cwm();
                    notify_error("Error al ejecutar la carga de ajustes.<br><b>("+jqXHR.status+") "+jqXHR.statusText+"</b>");
                }
            });
            e.preventDefault();
            //e.unbind();
        });
        $("#form-carga-ajustes").submit();
    };

    catalogo.terminaCargaAjustes = function() {
        var $form = $("#form-carga-ajustes");
        limpiaValoresForma($form);

        var $div = $("#div-carga-ajustes");
        $div.fadeOut();
    };

    catalogo.initCaptura();

    _catalogo = catalogo;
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
        } else if(entity == "ProductoDAO"){
            $codigo.val(response[0].codigo);
            $descripcion.val(response[0].descripcion);
        } else if(entity == "MotivoAjusteDAO"){
            $motivo.val(response[0].motivo);
            $descripcionmotivo.val(response[0].descripcion);
        }
    };
    var where = "", orden = "";        
    if(entity == "AlmacenDAO"){
        where = "compania = '"+usuario.compania+"' AND almacen = '"+$clave.val()+"'";
        orden = "almacen"
    }else if(entity == "ProductoDAO"){
        where = "compania = '"+usuario.compania+"' and codigo = '"+$clave.val()+"'";
        orden = "codigo";
    }else if(entity == "MotivoAjusteDAO"){
        where = "compania = '"+usuario.compania+"' and motivo = '"+$clave.val()+"'";
        orden = "motivo";
    }
    
    lista("mx.com.quezada.web.dao.entity."+entity, where, orden,
        onCompleteII, onErrorII, onFailII);
};

function generaAjuste(){
    var $idajuste = $("#datos [name=idajuste]");
    var idajuste = $idajuste.val();
    
    var $motivo = $("#datos [name=descripcionmotivo]");
    var motivo = $motivo.val();
    
    var $cantidad = $("#datos [name=cantidad]");
    var cantidad = $cantidad.val();
    
    var $codigo = $("#datos [name=codigo]");
    var codigo = $codigo.val();
    
    var $almacen = $("#datos [name=almacen]");
    var almacen = $almacen.val();
    
    var onAceptar = function() {
        generaAjusteConfirmado(idajuste, motivo, cantidad, codigo, almacen);
    };
    pregunta("&iquest;Esta seguro <b>DE Generar el Ajuste</b> de este producto <b>["+codigo+"]</b> en este almacen <b>["+almacen+"]</b>?", onAceptar);
}

function generaAjusteConfirmado(idajuste, motivo, cantidad, codigo, almacen){ 
    var data = {
        id: "GeneraAjuste",
        compania: usuario.compania,
        usuario: usuario.usuario,
        idajuste: idajuste,
        motivo: motivo,
        cantidad: cantidad,
        codigo: codigo,
        almacen: almacen
    };
    
    var onAceptar = function(err) {
        $idajuste.focus();
    };
    var onFail = function(err) {
        var mensaje = "Error al Generar el Ajuste.<br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(mensaje);
        error(err.responseText, onAceptar);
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
        var aceptar = function() {
            onAceptar();
        };
        notify_info("Generaci&oacute;n de Ajuste terminado Correctamente.");
        if (response.wrn!=="") {
            precaucion("<b>Generaci&oacute;n de Ajuste Terminado con errores.</b><br>"
                +response.wrn, aceptar);
        } else {
            mensaje("<b>Generaci&oacute;n de Ajuste Terminado Correctamente.</b>", aceptar);
        }
    };
    notify_secondary("Generando Ajuste ...");
    mvc(data, onComplete, onFail, onError);
}