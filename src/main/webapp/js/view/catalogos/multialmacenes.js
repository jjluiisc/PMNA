function initCatalogo() {
    var _catalogo;
    var catalogo = new catalogoABC();
    catalogo.registroCatalogo = "mx.com.quezada.web.dao.entity.MultialmacenDAO";

    catalogo.initialize = function() {
        var $compania = $("#datos [name=compania]");
        $compania.val(usuario.compania);
        var onComplete = function(response) {
            var $razonsocial = $("#datos [name=compania_razonsocial]");
            $razonsocial.val(response.razonsocial);
        };
        buscarCompania(usuario.compania, onComplete);

        var $codigo = $("#datos [name=codigo]");
        $codigo.keypress(function(e) {
            if (e.keyCode===13) {
                _catalogo.buscarRegistros();
            }
        });
        $codigo.focus();
        notify_info("Listo.");
    };

    catalogo.buscarRegistrosValores = function() {
        var $codigo = $("#datos [name=codigo]");
        var codigo = $codigo.val();

        return usuario.compania+"|"+codigo;
    };

    catalogo.buscarRegistrosBusqueda = function(complete, error) {
        var $codigo = $("#datos [name=codigo]");

        busquedaMultialmacenes(usuario.compania, $codigo.val(), complete, error);
    };

    catalogo.buscarRegistrosOnAceptar = function() {
        var $codigo = $("#datos [name=codigo]");
        $codigo.select();
        $codigo.focus();
    };

    catalogo.guardarRegistroOnComplete = function(response) {
        notify_success("Registro guardado correctamente.");
    };

    catalogo.borrarRegistroConfirmadoOnComplete = function(response) {
        notify_success("Registro borrado correctamente.");

        _catalogo.limpiarRegistro();
    };

    catalogo.limpiarRegistroInit = function() {
        var $codigo = $("#datos [name=codigo]");
        $codigo.focus();
    };

    catalogo.initCaptura();

    _catalogo = catalogo;
}



