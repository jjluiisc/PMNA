function initCatalogo() {
    var _catalogo;
    var catalogo = new catalogoABC();
    catalogo.registroCatalogo = "mx.com.quezada.web.dao.entity.MotivoAjusteDAO";

    catalogo.initialize = function() {
        var $compania = $("#datos [name=compania]");
        $compania.val(usuario.compania);
        var onComplete = function(response) {
            var $razonsocial = $("#datos [name=compania_razonsocial]");
            $razonsocial.val(response.razonsocial);
        };
        buscarCompania(usuario.compania, onComplete);
        
        $("#nuevo-span").click(function() {
            _catalogo.nuevoRegistro();
        });

        var $motivo = $("#datos [name=motivo]");
        $motivo.keypress(function(e) {
            if (e.keyCode===13) {
                _catalogo.buscarRegistros();
            }
        });
        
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
        var $idmotivo = $("#datos [name=idmotivo]");
        var $motivo = $("#datos [name=motivo]");
        $idmotivo.val(response.idmotivo);
        $motivo.val(response.motivo);
        
        deshabilitaMotivo();
        notify_info("Listo.");
    };

    catalogo.buscarRegistrosValores = function() {
        var $motivo = $("#datos [name=motivo]");
        var motivo = $motivo.val();
        
        deshabilitaMotivo();

        return usuario.compania+"|"+motivo;
    };

    catalogo.buscarRegistrosBusqueda = function(complete, error) {
        var $motivo = $("#datos [name=motivo]");
        
        deshabilitaMotivo();

        busquedaMotivos(usuario.compania, $motivo.val(), complete, error);
    };

    catalogo.buscarRegistrosOnAceptar = function() {
        var $motivo = $("#datos [name=motivo]");
        $motivo.select();
        $motivo.focus();
        
        deshabilitaMotivo();
    };

    catalogo.guardarRegistroOnComplete = function(response) {
        notify_success("Registro guardado correctamente.");
    };

    catalogo.borrarRegistroConfirmadoOnComplete = function(response) {
        notify_success("Registro borrado correctamente.");

        _catalogo.limpiarRegistro();
    };

    catalogo.limpiarRegistroInit = function() {
        var $motivo = $("#datos [name=motivo]");
        $motivo.val("");
        
        habilitaMotivo();
        $motivo.focus();
    };

    catalogo.initCaptura();

    _catalogo = catalogo;
}

function deshabilitaMotivo(){
    $("#datos [name=motivo]").attr("disabled", true);
}

function habilitaMotivo(){
    $("#datos [name=motivo]").attr("disabled", false);
}

