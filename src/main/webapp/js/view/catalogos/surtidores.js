
function initCatalogo() {
    var _catalogo;
    var catalogo = new catalogoABC();
    catalogo.registroCatalogo = "mx.com.quezada.web.dao.entity.SurtidorDAO";

    catalogo.initialize = function() {
        var $compania = $("#datos [name=compania]");
        $compania.val(usuario.compania);
        var onComplete = function(response) {
            var $razonsocial = $("#datos [name=compania_razonsocial]");
            $razonsocial.val(response.razonsocial);
        };
        buscarCompania(usuario.compania, onComplete);
        
        var $notify = $("#notificacion");
        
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
        ////////////////////////////////////////////////////////////////////////

        var $surtidor = $("#datos [name=surtidor]");
        $surtidor.keypress(function(e) {
            if (e.keyCode===13) {
                _catalogo.buscarRegistros();
            }
        });
        $surtidor.focus();
        notify_info("Listo.");
    };

    catalogo.buscarRegistrosValores = function() {
        var $surtidor = $("#datos [name=surtidor]");
        var surtidor = $surtidor.val();

        return usuario.compania+"|"+surtidor;
    };
    
    catalogo.buscarRegistrosOnComplete = function(response) {
        pasaValoresForma("#datos", response);
        notify_info("Listo.");
        
        ///////////////////////////////////////////////////////////
        var $almacen = $("#datos [name=almacen]");
        var $nombrealmacen = $("#datos [name=nombrealmacen]");
        busquedaReferencias("AlmacenDAO", $almacen, $nombrealmacen);
        ///////////////////////////////////////////////////////////
        
    };

    catalogo.buscarRegistrosBusqueda = function(complete, error) {
        var $surtidor = $("#datos [name=surtidor]");

        busquedaSurtidores(usuario.compania, $surtidor.val(), complete, error);
    };

    catalogo.buscarRegistrosOnAceptar = function() {
        var $surtidor = $("#datos [name=surtidor]");
        $surtidor.select();
        $surtidor.focus();
    };

    catalogo.guardarRegistroOnComplete = function(response) {
        notify_success("Registro guardado correctamente.");
    };

    catalogo.borrarRegistroConfirmadoOnComplete = function(response) {
        notify_success("Registro borrado correctamente.");

        _catalogo.limpiarRegistro();
    };

    catalogo.limpiarRegistroInit = function() {
        var $surtidor = $("#datos [name=surtidor]");
        $surtidor.focus();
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