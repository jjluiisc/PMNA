function initCatalogo() {
    var _catalogo;
    var catalogo = new catalogoABC();
    catalogo.registroCatalogo = "mx.com.quezada.web.dao.entity.LineaDAO";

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

        var $linea = $("#datos [name=linea]");
        $linea.keypress(function(e) {
        if (e.keyCode===13) {
            _catalogo.buscarRegistros();
        }
        });
        
        $linea.focus();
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
        var $idlinea = $("#datos [name=idlinea]");
        var $linea = $("#datos [name=linea]");
        $idlinea.val(response.idlinea);
        $linea.val(response.linea);
        
        deshabilitaLineas();

        notify_info("Listo.");
    };

    catalogo.buscarRegistrosValores = function() {
        var $linea = $("#datos [name=linea]");
        var linea = $linea.val();
        
        deshabilitaLineas();

        return usuario.compania+"|"+linea;
    };

    catalogo.buscarRegistrosBusqueda = function(complete, error) {
        var $linea = $("#datos [name=linea]");
        
        deshabilitaLineas();

        busquedaLineas(usuario.compania, $linea.val(), complete, error);
    };

    catalogo.buscarRegistrosOnAceptar = function() {
        var $linea = $("#datos [name=linea]");
        $linea.select();
        $linea.focus();
        
        deshabilitaLineas();
    };

    catalogo.guardarRegistroOnComplete = function(response) {
        notify_success("Registro guardado correctamente.");
    };

    catalogo.borrarRegistroConfirmadoOnComplete = function(response) {
        notify_success("Registro borrado correctamente.");

        _catalogo.limpiarRegistro();
    };

    catalogo.limpiarRegistroInit = function() {
        var $linea = $("#datos [name=linea]");
        $linea.val("");
        habilitaLineas();
        $linea.focus();
    };

    catalogo.initCaptura();

    _catalogo = catalogo;
}

function deshabilitaLineas(){
    $("#datos [name=linea]").attr("disabled", true);
}

function habilitaLineas(){
    $("#datos [name=linea]").attr("disabled", false);
}

