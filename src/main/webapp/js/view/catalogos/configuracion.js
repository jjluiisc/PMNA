
function initCatalogo() {
    
    var $compania = $("#datos-form [name=compania]");
    $compania.val(usuario.compania);
    var onComplete = function(response) {
        var $razonsocial = $("#datos-form [name=razonsocial]");
        $razonsocial.val(response.razonsocial);
    };
    buscarCompania(usuario.compania, onComplete);
    
    $("#configuracion-form [name=1ra_activa]").change(function() {
        var checked = $(this).is(":checked");
        if (!checked) {
            $("#div-1ra-impresoraactiva").addClass("invisible");
        } else {
            $("#div-1ra-impresoraactiva").removeClass("invisible");
        }
    });

    $("#configuracion-form [name=1ra_etiquetapaquete]").change(function() {
        var certificacionsurtidoticket = $(this).val();
        if (certificacionsurtidoticket==="ZPL") {
            $("#div-1ra-etiquetapaquete-zpl").removeClass("invisible");
            $("#div-1ra-etiquetapaquete-pdf").addClass("invisible");
        }
        else if (certificacionsurtidoticket==="PDF") {
            $("#div-1ra-etiquetapaquete-zpl").addClass("invisible");
            $("#div-1ra-etiquetapaquete-pdf").removeClass("invisible");
        }
    });

    $("#configuracion-form [name=2da_activa]").change(function() {
        var checked = $(this).is(":checked");
        if (!checked) {
            $("#div-2da-impresoraactiva").addClass("invisible");
        } else {
            $("#div-2da-impresoraactiva").removeClass("invisible");
        }
    });

    $("#configuracion-form [name=2da_etiquetapaquete]").change(function() {
        var certificacionsurtidoticket = $(this).val();
        if (certificacionsurtidoticket==="ZPL") {
            $("#div-2da-etiquetapaquete-zpl").removeClass("invisible");
            $("#div-2da-etiquetapaquete-pdf").addClass("invisible");
        }
        else if (certificacionsurtidoticket==="PDF") {
            $("#div-2da-etiquetapaquete-zpl").addClass("invisible");
            $("#div-2da-etiquetapaquete-pdf").removeClass("invisible");
        }
    });

    $("#btn-guardar").click(function() {
        guardarConfiguracion();
    });

    
    var $compania = $("#datos-form [name=compania]");
    var compania = $compania.val();
    if (compania==="") {
        $compania.focus();
        return;
    }
    
    var complete = function(response) {
        var $notify = $("#notify-div");

        var $form = $("#configuracion-form");
        setFormValues($form, response);

        $("#configuracion-form input:checkbox").trigger("change");

        notify("Listo.", $notify);
    };
    buscarConfiguracion(compania, complete);
}

function guardarConfiguracion() {
    var $compania = $("#datos-form [name=compania]");
    var compania = $compania.val();
    if (compania==="") {
        $compania.focus();
        return;
    }

    var $form = $("#configuracion-form");
    var valores = getFormValues($form);

    var data = {
        id: "GuardaConfiguracion",
        compania: compania,
        usuario: usuario.usuario,
        configuracion: JSON.stringify(valores)
    };

    var $notify = $("#notify-div");

    var $btn = $("#btn-guardar");
    $btn.attr("disable", true);

    var onAceptar = function() {
        $btn.removeAttr("disable");
        $btn.focus();
    };
    var onFail = function(err) {
        var mensaje = "Error al guardar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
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
        notify("Configuraci&oacute;n Guardada Correctamente.", $notify);
    };
    notify("Guardando la Configuraci&oacute;n ...", $notify);
    mvc(data, onComplete, onFail, onError);
}
