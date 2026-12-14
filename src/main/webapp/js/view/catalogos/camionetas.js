
function initCatalogo() {
    var _catalogo;
    var catalogo = new catalogoABC();
    catalogo.registroCatalogo = "mx.com.quezada.web.dao.entity.CamionetaDAO";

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

        var $camioneta = $("#datos [name=camioneta]");
        $camioneta.keypress(function(e) {
            if (e.keyCode===13) {
                _catalogo.buscarRegistros();
            }
        });
        $camioneta.focus();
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
        var $idcamioneta = $("#datos [name=idcamioneta]");
        var $camioneta = $("#datos [name=camioneta]");
        $idcamioneta.val(response.idcamioneta);
        $camioneta.val(response.camioneta);
        
        deshabilitaCamioneta();

        notify_info("Listo.");
    };

    catalogo.buscarRegistrosValores = function() {
        var $camioneta = $("#datos [name=camioneta]");
        var camioneta = $camioneta.val();
        
        deshabilitaCamioneta();

        return usuario.compania+"|"+camioneta;
    };

    catalogo.buscarRegistrosBusqueda = function(complete, error) {
        var $camioneta = $("#datos [name=camioneta]");
        
        deshabilitaCamioneta();

        busquedaCamionetas(usuario.compania, $camioneta.val(), complete, error);
    };

    catalogo.buscarRegistrosOnAceptar = function() {
        var $camioneta = $("#datos [name=camioneta]");
        $camioneta.select();
        $camioneta.focus();
        deshabilitaCamioneta();
    };

    catalogo.guardarRegistroOnComplete = function(response) {
        notify_success("Registro guardado correctamente.");
    };

    catalogo.borrarRegistroConfirmadoOnComplete = function(response) {
        notify_success("Registro borrado correctamente.");

        _catalogo.limpiarRegistro();
    };

    catalogo.limpiarRegistroInit = function() {
        var $camioneta = $("#datos [name=camioneta]");
        $camioneta.val("");
        $camioneta.focus();
        
        habilitaCamioneta();
    };

    catalogo.initCaptura();

    _catalogo = catalogo;
}

function deshabilitaCamioneta(){
    $("#datos [name=camioneta]").attr("disabled", true);
}

function habilitaCamioneta(){
    $("#datos [name=camioneta]").attr("disabled", false);
}
