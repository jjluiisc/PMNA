
function initCatalogo() {
    var _catalogo;
    var catalogo = new catalogoABC();
    catalogo.registroCatalogo = "mx.com.quezada.web.dao.entity.UbicacionDAO";

    catalogo.initialize = function() {
        var $compania = $("#datos [name=compania]");
        $compania.val(usuario.compania);
        var onComplete = function(response) {
            var $razonsocial = $("#datos [name=compania_razonsocial]");
            $razonsocial.val(response.razonsocial);
        };
        buscarCompania(usuario.compania, onComplete);

        $("#btn-carga-ubicaciones").click(function() {
            _catalogo.cargaUbicaciones();
        });
        $("#btn-ejecuta-carga-ubicaciones").click(function() {
            _catalogo.ejecutaCargaUbicaciones();
        });

        var $ubicacion = $("#datos [name=ubicacion]");
        $ubicacion.keypress(function(e) {
            if (e.keyCode===13) {
                _catalogo.buscarRegistros();
            }
        });
        $ubicacion.focus();
        notify_info("Listo.");
    };

    catalogo.buscarRegistrosValores = function() {
        var $ubicacion = $("#datos [name=ubicacion]");
        var ubicacion = $ubicacion.val();

        return usuario.compania+"|"+ubicacion;
    };

    catalogo.buscarRegistrosBusqueda = function(complete, error) {
        var $ubicacion = $("#datos [name=ubicacion]");

        busquedaUbicaciones(usuario.compania, $ubicacion.val(), complete, error);
    };

    catalogo.buscarRegistrosOnAceptar = function() {
        var $ubicacion = $("#datos [name=ubicacion]");
        $ubicacion.select();
        $ubicacion.focus();
    };

    catalogo.guardarRegistroOnComplete = function(response) {
        notify_success("Registro guardado correctamente.");
    };

    catalogo.borrarRegistroConfirmadoOnComplete = function(response) {
        notify_success("Registro borrado correctamente.");

        _catalogo.limpiarRegistro();
    };

    catalogo.limpiarRegistroInit = function() {
        var $ubicacion = $("#datos [name=ubicacion]");
        $ubicacion.focus();
    };

    catalogo.cargaUbicaciones = function() {
        var $div = $("#div-carga-ubicaciones");
        if ($div.hasClass("invisible")) {
            $div.removeClass("invisible");
            $("#form-carga-ubicaciones [name=compania]").val(usuario.compania);
            $("#form-carga-ubicaciones [name=usuario]").val(usuario.usuario);
        } else {
            $div.addClass("invisible");
        }
    };

    catalogo.ejecutaCargaUbicaciones = function() {
        var $form = $("#form-carga-ubicaciones");
        var pass = validaDatosForma($form);
        if (!pass) {
            notify_error("Hay errores con los datos, favor de corregirlos.");
            return;
        }

        wm();

        $("#form-carga-ubicaciones").submit(function (e) {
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
                        _catalogo.terminaCargaUbicaciones(response);
                        mensaje("<b>Carga de Ubicaciones terminada correctamente.</b><br>"
                            +"Registros: "+response.registros+" Erroneos: "+response.registrosErroneos+"<br>"
                            +"Actualizados: "+response.registrosActualizados+" Nuevos: "+response.registrosNuevos+"<br>");
                        download("Descarga?archivo="+response.archivoLog);
                        notify_info("Listo.");
                    }
                },
                fail: function(err) {
                    cwm();
                    notify_error("Error al ejecutar la carga de ubicaciones.<br><b>("+err.status+") "+err.statusText+"</b>");
                },
                error: function (jqXHR, textStatus, errorThrown) {
                    cwm();
                    notify_error("Error al ejecutar la carga de ubicaciones.<br><b>("+jqXHR.status+") "+jqXHR.statusText+"</b>");
                }
            });
            e.preventDefault();
            //e.unbind();
        });
        $("#form-carga-ubicaciones").submit();
    };

    catalogo.terminaCargaUbicaciones = function() {
        var $form = $("#form-carga-ubicaciones");
        limpiaValoresForma($form);

        var $div = $("#div-carga-ubicaciones");
        $div.fadeOut();
    };

    catalogo.initCaptura();

    _catalogo = catalogo;
}
