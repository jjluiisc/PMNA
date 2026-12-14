function initCatalogo() {
    var _catalogo;
    var catalogo = new catalogoABC();
    catalogo.registroCatalogo = "mx.com.quezada.web.dao.entity.VendedorDAO";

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

        var $vendedor = $("#datos [name=vendedor]");
        $vendedor.keypress(function(e) {
            if (e.keyCode===13) {
                _catalogo.buscarRegistros();
            }
        });
        
        $vendedor.focus();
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
        var $idvendedor = $("#datos [name=idvendedor]");
        var $vendedor = $("#datos [name=vendedor]");
        $idvendedor.val(response.idvendedor);
        $vendedor.val(response.vendedor);
        
        deshabilitaVendedor();
        
        notify_info("Listo.");
    };

    catalogo.buscarRegistrosValores = function() {
        var $vendedor = $("#datos [name=vendedor]");
        var vendedor = $vendedor.val();
        
        deshabilitaVendedor();

        return usuario.compania+"|"+vendedor;
    };

    catalogo.buscarRegistrosBusqueda = function(complete, error) {
        var $vendedor = $("#datos [name=vendedor]");
        
        deshabilitaVendedor();

        busquedaVendedores(usuario.compania, $vendedor.val(), complete, error);
    };

    catalogo.buscarRegistrosOnAceptar = function() {
        var $vendedor = $("#datos [name=vendedor]");
        $vendedor.select();
        $vendedor.focus();
        
        deshabilitaVendedor();
    };

    catalogo.guardarRegistroOnComplete = function(response) {
        notify_success("Registro guardado correctamente.");
    };

    catalogo.borrarRegistroConfirmadoOnComplete = function(response) {
        notify_success("Registro borrado correctamente.");

        _catalogo.limpiarRegistro();
    };

    catalogo.limpiarRegistroInit = function() {
        var $vendedor = $("#datos [name=vendedor]");
        $vendedor.val("");
        habilitaVendedor();
        $vendedor.focus();
    };

    catalogo.initCaptura();

    _catalogo = catalogo;
}

function deshabilitaVendedor(){
    $("#datos [name=vendedor]").attr("disabled", true);
}

function habilitaVendedor(){
    $("#datos [name=vendedor]").attr("disabled", false);
}

