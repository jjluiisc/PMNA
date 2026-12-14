function initCatalogo() {
    var _catalogo;
    var catalogo = new catalogoABC();
    catalogo.registroCatalogo = "mx.com.quezada.web.dao.entity.AlmacenDAO";

    catalogo.initialize = function() {
        var $compania = $("#datos [name=compania]");
        $compania.val(usuario.compania);
        var onComplete = function(response) {
            var $razonsocial = $("#datos [name=compania_razonsocial]");
            $razonsocial.val(response.razonsocial);
        };
        buscarCompania(usuario.compania, onComplete);
        
        var $notify = $("#notificacion");
        
        var $encargado = $("#datos [name=encargado]");
        var $nombreencargado = $("#datos [name=nombreencargado]");
        
        var completeM = function(record) {
            $encargado.val(record.surtidor);
            $nombreencargado.val(record.nombre);
        };
        var errorM = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje, $notify);
            } else {
                notify_error(response.exception, $notify);
            }
        };
        autoBusquedaSurtidor($encargado, completeM, errorM);

        $encargado.focus();
        ////////////////////////////////////////////////////////////////////////
        
        $("#nuevo-span").click(function() {
            _catalogo.nuevoRegistro();
        });

        var $almacen = $("#datos [name=almacen]");
        $almacen.keypress(function(e) {
            if (e.keyCode===13) {
                _catalogo.buscarRegistros();
            }
        });
        $almacen.focus();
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
        var $almacen = $("#datos [name=almacen]");
        $almacen.val(response.almacen);
        
        deshabilitaAlmacen();

        notify_info("Listo.");
    };

    catalogo.buscarRegistrosValores = function() {
        var $almacen = $("#datos [name=almacen]");
        var almacen = $almacen.val();
        
        deshabilitaAlmacen();

        return usuario.compania+"|"+almacen;
    };
    
    catalogo.buscarRegistrosOnComplete = function(response) {
        pasaValoresForma("#datos", response);
        notify_info("Listo.");
        
        ///////////////////////////////////////////////////////////
        var $encargado = $("#datos [name=encargado]");
        var $nombreencargado = $("#datos [name=nombreencargado]");
        busquedaReferencias("SurtidorDAO", $encargado, $nombreencargado);
        ///////////////////////////////////////////////////////////
        
        deshabilitaAlmacen();
        
    };

    catalogo.buscarRegistrosBusqueda = function(complete, error) {
        var $almacen = $("#datos [name=almacen]");
        
        deshabilitaAlmacen();

        busquedaAlmacenes(usuario.compania, $almacen.val(), complete, error);
    };

    catalogo.buscarRegistrosOnAceptar = function() {
        var $almacen = $("#datos [name=almacen]");
        $almacen.select();
        $almacen.focus();
        
        deshabilitaAlmacen();
    };

    catalogo.guardarRegistroOnComplete = function(response) {
        notify_success("Registro guardado correctamente.");
    };

    catalogo.borrarRegistroConfirmadoOnComplete = function(response) {
        notify_success("Registro borrado correctamente.");

        _catalogo.limpiarRegistro();
    };

    catalogo.limpiarRegistroInit = function() {
        var $almacen = $("#datos [name=almacen]");
        $almacen.val("");
        
        habilitaAlmacen();
        
        $almacen.focus();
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
        if(entity == "SurtidorDAO"){
            $clave.val(response[0].surtidor);
            $claveDescripcion.val(response[0].nombre);
        }
    };
    var where = "", orden = "";        
    if(entity == "SurtidorDAO"){
        where = "compania = '"+usuario.compania+"' AND surtidor = '"+$clave.val()+"'";
        orden = "surtidor"
    }
    
    lista("mx.com.quezada.web.dao.entity."+entity, where, orden,
        onCompleteII, onErrorII, onFailII);
};

function deshabilitaAlmacen(){
    $("#datos [name=almacen]").attr("disabled", true);
}

function habilitaAlmacen(){
    $("#datos [name=almacen]").attr("disabled", false);
}

