
function initCatalogo() {
    var _catalogo;
    var catalogo = new catalogoABC();
    catalogo.registroCatalogo = "mx.com.quezada.web.dao.entity.VerificadorDAO";

    catalogo.initialize = function() {
        var $compania = $("#datos [name=compania]");
        $compania.val(usuario.compania);
        var onComplete = function(response) {
            var $razonsocial = $("#datos [name=compania_razonsocial]");
            $razonsocial.val(response.razonsocial);
        };
        buscarCompania(usuario.compania, onComplete);

        var $verificador = $("#datos [name=verificador]");
        $verificador.keypress(function(e) {
            if (e.keyCode===13) {
                _catalogo.buscarRegistros();
            }
        });
        $verificador.focus();
        notify_info("Listo.");
    };

    catalogo.buscarRegistrosValores = function() {
        var $verificador = $("#datos [name=verificador]");
        var verificador = $verificador.val();

        return usuario.compania+"|"+verificador;
    };

    catalogo.buscarRegistrosBusqueda = function(complete, error) {
        var $verificador = $("#datos [name=verificador]");

        busquedaVerificadores(usuario.compania, $verificador.val(), complete, error);
    };

    catalogo.buscarRegistrosOnAceptar = function() {
        var $verificador = $("#datos [name=verificador]");
        $verificador.select();
        $verificador.focus();
    };

    catalogo.guardarRegistroOnComplete = function(response) {
        notify_success("Registro guardado correctamente.");
    };

    catalogo.borrarRegistroConfirmadoOnComplete = function(response) {
        notify_success("Registro borrado correctamente.");

        _catalogo.limpiarRegistro();
    };

    catalogo.limpiarRegistroInit = function() {
        var $verificador = $("#datos [name=verificador]");
        $verificador.focus();
    };

    catalogo.initCaptura();

    _catalogo = catalogo;
}
