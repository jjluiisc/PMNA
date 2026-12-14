
function login() {
    function onComplete() {
        function onCompleteII() {
            initLogin();
        };
        loadScript("js/view/login.js", onCompleteII);
    };

    loadMainPage("view/login.html", onComplete);
}

function main() {
    var state = {
        func: "_main"
    };
    pushState(state);

    _main();
}

function _main() {
    function onComplete() {
        function onCompleteII() {
            initMain();
        };
        loadScript("js/view/main.js", onCompleteII);
    };

    loadMainPage("view/main.html", onComplete);
}

function catalogoPermisos() {
    var state = {
        func: "_catalogoPermisos"
    };
    pushState(state);

    _catalogoPermisos();
}

function _catalogoPermisos() {
    if (!validaPermiso("catalogoPermisos"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/permisos.js", onCompleteII);
    };

    loadMainPage("view/catalogos/permisos.html", onComplete);
}

function catalogoPerfiles() {
    var state = {
        func: "_catalogoPerfiles"
    };
    pushState(state);

    _catalogoPerfiles();
}

function _catalogoPerfiles() {
    if (!validaPermiso("catalogoPerfiles"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/perfiles.js", onCompleteII);
    };

    loadMainPage("view/catalogos/perfiles.html", onComplete);
}

function catalogoUsuarios() {
    var state = {
        func: "_catalogoUsuarios"
    };
    pushState(state);

    _catalogoUsuarios();
}

function _catalogoUsuarios() {
    if (!validaPermiso("catalogoUsuarios"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/usuarios.js", onCompleteII);
    };

    loadMainPage("view/catalogos/usuarios.html", onComplete);
}

function capturaCompras() {
    var state = {
        func: "_capturaCompras"
    };
    pushState(state);

    _capturaCompras();
}

function _capturaCompras() {
    if (!validaPermiso("capturaCompras"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCaptura();
        };
        loadScript("js/view/compras/compras.js", onCompleteII);
    };

    loadMainPage("view/compras/compras.html", onComplete);
}

function capturaRecepcionMercancia() {
    var state = {
        func: "_capturaRecepcionMercancia"
    };
    pushState(state);

    _capturaRecepcionMercancia();
}

function _capturaRecepcionMercancia() {
    if (!validaPermiso("capturaRecepcionMercancia"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCaptura();
        };
        loadScript("js/view/compras/recepcion.js", onCompleteII);
    };

    loadMainPage("view/compras/recepcion.html", onComplete);
}

function capturaDevoluciones() {
    var state = {
        func: "_capturaDevoluciones"
    };
    pushState(state);

    _capturaDevoluciones();
}

function _capturaDevoluciones() {
    if (!validaPermiso("capturaDevoluciones"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCaptura();
        };
        loadScript("js/view/compras/devoluciones.js", onCompleteII);
    };

    loadMainPage("view/compras/devoluciones.html", onComplete);
}

function capturaDevolucionesVenta() {
    var state = {
        func: "_capturaDevolucionesVenta"
    };
    pushState(state);

    _capturaDevolucionesVenta();
}

function _capturaDevolucionesVenta() {
    if (!validaPermiso("capturaDevolucionesVenta"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCaptura();
        };
        loadScript("js/view/credito/devolucionventas.js", onCompleteII);
    };

    loadMainPage("view/credito/devolucionventas.html", onComplete);
}

function capturaCuentaPorPagar() {
    var state = {
        func: "_capturaCuentaPorPagar"
    };
    pushState(state);

    _capturaCuentaPorPagar();
}

function _capturaCuentaPorPagar() {
    if (!validaPermiso("capturaCuentaPorPagar"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCaptura();
        };
        loadScript("js/view/compras/cuentaporpagar.js", onCompleteII);
    };

    loadMainPage("view/compras/cuentaporpagar.html", onComplete);
}

function capturaCuentaPorCobrar() {
    var state = {
        func: "_capturaCuentaPorCobrar"
    };
    pushState(state);

    _capturaCuentaPorCobrar();
}

function _capturaCuentaPorCobrar() {
    if (!validaPermiso("capturaCuentaPorCobrar"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCaptura();
        };
        loadScript("js/view/ventas/cuentaporcobrar.js", onCompleteII);
    };

    loadMainPage("view/ventas/cuentaporcobrar.html", onComplete);
}

function catalogoEtiquetas() {
    var state = {
        func: "_catalogoEtiquetas"
    };
    pushState(state);

    _catalogoEtiquetas();
}

function _catalogoEtiquetas() {
    if (!validaPermiso("catalogoEtiquetas"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initReporte();
        };
        loadScript("js/view/catalogos/etiquetas.js", onCompleteII);
    };

    loadMainPage("view/catalogos/etiquetas.html", onComplete);
}

function catalogoEmpleados() {
    var state = {
        func: "_catalogoEmpleados"
    };
    pushState(state);

    _catalogoEmpleados();
}

function _catalogoEmpleados() {
    if (!validaPermiso("catalogoEmpleados"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/empleados.js", onCompleteII);
    };

    loadMainPage("view/catalogos/empleados.html", onComplete);
}
////////////////////////////////
function catalogoLineas() {
    var state = {
        func: "_catalogoLineas"
    };
    pushState(state);

    _catalogoLineas();
}

function _catalogoLineas() {
    if (!validaPermiso("catalogoLineas"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/lineas.js", onCompleteII);
    };

    loadMainPage("view/catalogos/lineas.html", onComplete);
}

function catalogoMotivosAjuste() {
    var state = {
        func: "_catalogoMotivosAjuste"
    };
    pushState(state);

    _catalogoMotivosAjuste();
}

function _catalogoMotivosAjuste() {
    if (!validaPermiso("catalogoMotivosAjuste"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/motivosajuste.js", onCompleteII);
    };

    loadMainPage("view/catalogos/motivosajuste.html", onComplete);
}

function catalogoPaquetes() {
    var state = {
        func: "_catalogoPaquetes"
    };
    pushState(state);

    _catalogoPaquetes();
}

function _catalogoPaquetes() {
    if (!validaPermiso("catalogoPaquetes"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/paquetes.js", onCompleteII);
    };

    loadMainPage("view/catalogos/paquetes.html", onComplete);
}

function catalogoConfiguracion() {
    var state = {
        func: "_catalogoConfiguracion"
    };
    pushState(state);

    _catalogoConfiguracion();
}

function _catalogoConfiguracion() {
    if (!validaPermiso("catalogoConfiguracion"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/configuracion.js", onCompleteII);
    };

    loadMainPage("view/catalogos/configuracion.html", onComplete);
}


function catalogoVendedores() {
    var state = {
        func: "_catalogoVendedores"
    };
    pushState(state);

    _catalogoVendedores();
}

function _catalogoVendedores() {
    if (!validaPermiso("catalogoVendedores"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/vendedores.js", onCompleteII);
    };

    loadMainPage("view/catalogos/vendedores.html", onComplete);
}

function catalogoListaPrecios() {
    var state = {
        func: "_catalogoListaPrecios"
    };
    pushState(state);

    _catalogoListaPrecios();
}

function _catalogoListaPrecios() {
    if (!validaPermiso("catalogoListaPrecios"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCaptura();
        };
        loadScript("js/view/catalogos/listaPrecios.js", onCompleteII);
    };

    loadMainPage("view/catalogos/listaPrecios.html", onComplete);
}

function catalogoProductos() {
    var state = {
        func: "_catalogoProductos"
    };
    pushState(state);

    _catalogoProductos();
}

function _catalogoProductos() {
    if (!validaPermiso("catalogoProductos"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/productos.js", onCompleteII);
    };

    loadMainPage("view/catalogos/productos.html", onComplete);
}

function catalogoAlmacenes() {
    var state = {
        func: "_catalogoAlmacenes"
    };
    pushState(state);

    _catalogoAlmacenes();
}

function _catalogoAlmacenes() {
    if (!validaPermiso("catalogoAlmacenes"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/almacenes.js", onCompleteII);
    };

    loadMainPage("view/catalogos/almacenes.html", onComplete);
}

function catalogoMultialmacenes() {
    var state = {
        func: "_catalogoMultialmacenes"
    };
    pushState(state);

    _catalogoMultialmacenes();
}

function _catalogoMultialmacenes() {
    if (!validaPermiso("catalogoMultialmacenes"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/multialmacenes.js", onCompleteII);
    };

    loadMainPage("view/catalogos/multialmacenes.html", onComplete);
}

function catalogoClientes() {
    var state = {
        func: "_catalogoClientes"
    };
    pushState(state);

    _catalogoClientes();
}

function _catalogoClientes() {
    if (!validaPermiso("catalogoClientes"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/clientes.js", onCompleteII);
    };

    loadMainPage("view/catalogos/clientes.html", onComplete);
}

function catalogoPromociones() {
    var state = {
        func: "_catalogoPromociones"
    };
    pushState(state);

    _catalogoPromociones();
}

function _catalogoPromociones() {
    if (!validaPermiso("catalogoPromociones"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/promociones.js", onCompleteII);
    };

    loadMainPage("view/catalogos/promociones.html", onComplete);
}

function catalogoUbicaciones() {
    var state = {
        func: "_catalogoUbicaciones"
    };
    pushState(state);

    _catalogoUbicaciones();
}

function _catalogoUbicaciones() {
    if (!validaPermiso("catalogoUbicaciones"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/ubicaciones.js", onCompleteII);
    };

    loadMainPage("view/catalogos/ubicaciones.html", onComplete);
}

function catalogoSurtidores() {
    var state = {
        func: "_catalogoSurtidores"
    };
    pushState(state);

    _catalogoSurtidores();
}

function _catalogoSurtidores() {
    if (!validaPermiso("catalogoSurtidores"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/surtidores.js", onCompleteII);
    };

    loadMainPage("view/catalogos/surtidores.html", onComplete);
}

function catalogoCamionetas() {
    var state = {
        func: "_catalogoCamionetas"
    };
    pushState(state);

    _catalogoCamionetas();
}

function _catalogoCamionetas() {
    if (!validaPermiso("catalogoCamionetas"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/camionetas.js", onCompleteII);
    };

    loadMainPage("view/catalogos/camionetas.html", onComplete);
}

function catalogoProveedores() {
    var state = {
        func: "_catalogoProveedores"
    };
    pushState(state);

    _catalogoProveedores();
}

function _catalogoProveedores() {
    if (!validaPermiso("catalogoProveedores"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("/js/view/catalogos/proveedores.js", onCompleteII);
    };

    loadMainPage("/view/catalogos/proveedores.html", onComplete);
}

function catalogoVerificadores() {
    var state = {
        func: "_catalogoVerificadores"
    };
    pushState(state);

    _catalogoVerificadores();
}

function _catalogoVerificadores() {
    if (!validaPermiso("catalogoVerificadores"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/verificadores.js", onCompleteII);
    };

    loadMainPage("view/catalogos/verificadores.html", onComplete);
}

function catalogoDireccionesCliente(rowdata) {
    var state = {
        func: "_catalogoDireccionesCliente"
    };
    if (rowdata) {
        state.data = {
            compania: rowdata.compania,
            cliente: rowdata.cliente
        };
    };
    pushState(state);

    _catalogoDireccionesCliente(rowdata);
}

function _catalogoDireccionesCliente(rowdata) {
    if (!validaPermiso("catalogoDireccionesCliente"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo(rowdata);
        };
        loadScript("js/view/catalogos/clientedirecciones.js", onCompleteII);
    };

    loadMainPage("view/catalogos/clientedirecciones.html", onComplete);
}

function catalogoDirecciones(direccion) {
    var state = {
        func: "_catalogoDirecciones",
        data: {
            direccion: direccion
        }
    };
    pushState(state);

    _catalogoDirecciones(direccion);
}

function _catalogoDirecciones(direccion) {
    if (!validaPermiso("catalogoDirecciones"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo(direccion);
        };
        loadScript("js/view/catalogos/direcciones.js", onCompleteII);
    };

    loadMainPage("view/catalogos/direcciones.html", onComplete);
}

function catalogoDireccionesFiscales(direccion) {
    var state = {
        func: "_catalogoDireccionesFiscales",
        data: {
            direccion: direccion
        }
    };
    pushState(state);

    _catalogoDireccionesFiscales(direccion);
}

function _catalogoDireccionesFiscales(direccion) {
    if (!validaPermiso("catalogoDireccionesFiscales"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo(direccion);
        };
        loadScript("js/view/catalogos/direccionesfiscales.js", onCompleteII);
    };

    loadMainPage("view/catalogos/direccionesfiscales.html", onComplete);
}

function catalogoCompania() {
    var state = {
        func: "_catalogoCompania"
    };
    pushState(state);

    _catalogoCompania();
}

function _catalogoCompania() {
    if (!validaPermiso("catalogoCompania"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("js/view/catalogos/companias.js", onCompleteII);
    };

    loadMainPage("view/catalogos/companias.html", onComplete);
}

function subePedidos() {
    var state = {
        func: "_subePedidos"
    };
    pushState(state);

    _subePedidos();
}

function _subePedidos() {
    if (!validaPermiso("subePedidos"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCaptura();
        };
        loadScript("js/view/ventas/subepedidos.js", onCompleteII);
    };

    loadMainPage("view/ventas/subepedidos.html", onComplete);
}

function reportePedidos() {
    var state = {
        func: "_reportePedidos"
    };
    pushState(state);

    _reportePedidos();
}

function _reportePedidos() {
    if (!validaPermiso("reportePedidos"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initReporte();
        };
        loadScript("js/view/ventas/reportepedidos.js", onCompleteII);
    };

    loadMainPage("view/ventas/reportepedidos.html", onComplete);
}

function reporteEmpleados() {
    var state = {
        func: "_reporteEmpleados"
    };
    pushState(state);

    _reporteEmpleados();
}

function _reporteEmpleados() {
    if (!validaPermiso("reporteEmpleados"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initReporte();
        };
        loadScript("js/view/ventas/reporteempleados.js", onCompleteII);
    };

    loadMainPage("view/ventas/reporteempleados.html", onComplete);
}

function pedidos() {
    var state = {
        func: "_pedidos"
    };
    pushState(state);

    _pedidos();
}

function _pedidos() {
    if (!validaPermiso("pedidos"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCaptura();
        };
        loadScript("js/view/ventas/pedidos.js", onCompleteII);
    };

    loadMainPage("view/ventas/pedidos.html", onComplete);
}

function verificador() {
    var state = {
        func: "_verificador"
    };
    pushState(state);

    _verificador();
}

function _verificador() {
    if (!validaPermiso("verificador"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCaptura();
        };
        loadScript("js/view/ventas/verificador.js", onCompleteII);
    };

    loadMainPage("view/ventas/verificador.html", onComplete);
}

function traspasos() {
    var state = {
        func: "_traspasos"
    };
    pushState(state);

    _traspasos();
}

function _traspasos() {
    if (!validaPermiso("traspasos"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCaptura();
        };
        loadScript("js/view/almacen/traspasos.js", onCompleteII);
    };

    loadMainPage("view/almacen/traspasos.html", onComplete);
}

function pedidosCaptura(rowdata) {
    var state = {
        func: "_pedidosCaptura"
    };
    if (rowdata) {
        state.data = {
            compania: rowdata.compania,
            flpedido: rowdata.flpedido
        };
    };
    pushState(state);

    _pedidosCaptura(rowdata);
}

function _pedidosCaptura(rowdata) {
    if (!validaPermiso("pedidosCaptura"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCaptura(rowdata);
        };
        loadScript("js/view/ventas/pedidosc.js", onCompleteII);
    };

    loadMainPage("view/ventas/pedidosc.html", onComplete);
}

function traspasosCaptura(rowdata) {
    var state = {
        func: "_traspasosCaptura"
    };
    if (rowdata) {
        state.data = {
            compania: rowdata.compania,
            flpedido: rowdata.flpedido
        };
    };
    pushState(state);

    _traspasosCaptura(rowdata);
}

function _traspasosCaptura(rowdata) {
    if (!validaPermiso("traspasosCaptura"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCaptura(rowdata);
        };
        loadScript("js/view/almacen/traspasosc.js", onCompleteII);
    };

    loadMainPage("view/almacen/traspasosc.html", onComplete);
}

function pedidosDP() {
    var state = {
        func: "_pedidosDP"
    };
    pushState(state);

    _pedidosDP();
}

function _pedidosDP() {
    if (!validaPermiso("pedidosDetenidosPrecio"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCaptura();
        };
        loadScript("js/view/ventas/pedidosdp.js", onCompleteII);
    };

    loadMainPage("view/ventas/pedidosdp.html", onComplete);
}

function pedidosDC() {
    var state = {
        func: "_pedidosDC"
    };
    pushState(state);

    _pedidosDC();
}

function _pedidosDC() {
    if (!validaPermiso("pedidosDetenidosCredito"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCaptura();
        };
        loadScript("js/view/ventas/pedidosdc.js", onCompleteII);
    };

    loadMainPage("view/ventas/pedidosdc.html", onComplete);
}

function contenedoresSurtidoTerminados() {
    var state = {
        func: "_contenedoresSurtidoTerminados"
    };
    pushState(state);

    _contenedoresSurtidoTerminados();
}

function _contenedoresSurtidoTerminados() {
    if (!validaPermiso("contenedoresSurtidoTerminados"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initContenedoresSurtido();
        };
        loadScript("js/view/surtido/contenedoressurtidoterminados.js", onCompleteII);
    };

    loadMainPage("view/surtido/contenedoressurtidoterminados.html", onComplete);
}

function verificaContenedorSurtido() {
    var state = {
        func: "_verificaContenedorSurtido"
    };
    pushState(state);

    _verificaContenedorSurtido();
}

function _verificaContenedorSurtido() {
    if (!validaPermiso("verificaContenedorSurtido"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initVerifica();
        };
        loadScript("js/view/surtido/verificacontenedorsurtido.js", onCompleteII);
    };

    loadMainPage("view/surtido/verificacontenedorsurtido.html", onComplete);
}

function contenedoresSurtido() {
    var state = {
        func: "_contenedoresSurtido"
    };
    pushState(state);

    _contenedoresSurtido();
}

function _contenedoresSurtido() {
    if (!validaPermiso("contenedoresSurtido"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initContenedoresSurtido();
        };
        loadScript("js/view/surtido/contenedoressurtido.js", onCompleteII);
    };

    loadMainPage("view/surtido/contenedoressurtido.html", onComplete);
}

function asignaVerificacion() {
    var state = {
        func: "_asignaVerificacion"
    };
    pushState(state);

    _asignaVerificacion();
}

function _asignaVerificacion() {
    if (!validaPermiso("asignaVerificacion"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initAsignaVerificacion();
        };
        loadScript("js/view/surtido/asignaverificacion.js", onCompleteII);
    };

    loadMainPage("view/surtido/asignaverificacion.html", onComplete);
}

function ordenesSurtido() {
    var state = {
        func: "_ordenesSurtido"
    };
    pushState(state);

    _ordenesSurtido();
}

function _ordenesSurtido() {
    if (!validaPermiso("ordenesSurtido"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initOrdenesSurtido();
        };
        loadScript("js/view/surtido/ordenessurtido.js", onCompleteII);
    };

    loadMainPage("view/surtido/ordenessurtido.html", onComplete);
}

function asignaSurtido() {
    var state = {
        func: "_asignaSurtido"
    };
    pushState(state);

    _asignaSurtido();
}

function _asignaSurtido() {
    if (!validaPermiso("asignaSurtido"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initAsignaSurtido();
        };
        loadScript("js/view/surtido/asignasurtido.js", onCompleteII);
    };

    loadMainPage("view/surtido/asignasurtido.html", onComplete);
}

function reportesAlmacen() {
    var state = {
        func: "_reportesAlmacen"
    };
    pushState(state);

    _reportesAlmacen();
}

function _reportesAlmacen() {
    if (!validaPermiso("reportesAlmacen"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initReporte();
        };
        loadScript("js/view/almacen/reportes.js", onCompleteII);
    };

    loadMainPage("view/almacen/reportes.html", onComplete);
}

function reporteProductividadSurtido() {
    var state = {
        func: "_reporteProductividadSurtido"
    };
    pushState(state);

    _reporteProductividadSurtido();
}

function _reporteProductividadSurtido() {
    if (!validaPermiso("reporteProductividadSurtido"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initReporteProductividadSurtido();
        };
        loadScript("js/view/almacen/reporteProductividadSurtido.js", onCompleteII);
    };

    loadMainPage("view/almacen/reporteProductividadSurtido.html", onComplete);
}

function generarFacturas() {
    var state = {
        func: "_generarFacturas"
    };
    pushState(state);

    _generarFacturas();
}

function _generarFacturas() {
    if (!validaPermiso("generarFacturas"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initGenera();
        };
        loadScript("js/view/credito/generafacturas.js", onCompleteII);
    };

    loadMainPage("view/credito/generafacturas.html", onComplete);
}

function contenedoresSurtidoFacturados() {
    var state = {
        func: "_contenedoresSurtidoFacturados"
    };
    pushState(state);

    _contenedoresSurtidoFacturados();
}

function _contenedoresSurtidoFacturados() {
    if (!validaPermiso("contenedoresSurtidoFacturados"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initContenedoresSurtido();
        };
        loadScript("js/view/credito/contenedoressurtidofacturados.js", onCompleteII);
    };

    loadMainPage("view/credito/contenedoressurtidofacturados.html", onComplete);
}

function contenedoresSurtidoPendinteTimbre() {
    var state = {
        func: "_contenedoresSurtidoPendinteTimbre"
    };
    pushState(state);

    _contenedoresSurtidoPendinteTimbre();
}

function _contenedoresSurtidoPendinteTimbre() {
    if (!validaPermiso("contenedoresSurtidoPendinteTimbre"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initContenedoresSurtidoPendienteTimbre();
        };
        loadScript("js/view/credito/contenedoressurtidopendientetimbre.js", onCompleteII);
    };

    loadMainPage("view/credito/contenedoressurtidopendientetimbre.html", onComplete);
}

function capturaCapturaInventario(flinventario) {
    var state = {
        func: "_capturaCapturaInventario",
        data: {
            flinventario: flinventario
        }
    };
    pushState(state);

    _capturaCapturaInventario(flinventario);
}

function _capturaCapturaInventario(flinventario) {
    if (!validaPermiso("capturaCapturaInventario"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCaptura(flinventario);
        };
        loadScript("js/view/almacen/inventarios-captura.js", onCompleteII);
    };

    loadMainPage("view/almacen/inventarios-captura.html", onComplete);
}

function capturaInventario() {
    var state = {
        func: "_capturaInventario"
    };
    pushState(state);

    _capturaInventario();
}

function _capturaInventario() {
    if (!validaPermiso("capturaInventario"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCaptura();
        };
        loadScript("js/view/almacen/inventarios.js", onCompleteII);
    };

    loadMainPage("view/almacen/inventarios.html", onComplete);
}

function reporteInventarios() {
    var state = {
        func: "_reporteInventarios"
    };
    pushState(state);

    _reporteInventarios();
}

function _reporteInventarios() {
    if (!validaPermiso("reporteInventarios"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initReporte();
        };
        loadScript("js/view/almacen/consultas.js", onCompleteII);
    };

    loadMainPage("view/almacen/consultas.html", onComplete);
}

function analisisInventarios() {
    var state = {
        func: "_analisisInventarios"
    };
    pushState(state);

    _analisisInventarios();
}

function _analisisInventarios() {
    if (!validaPermiso("analisisInventarios"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initAnalisisInventario();
        };
        loadScript("js/view/almacen/analisis.js", onCompleteII);
    };

    loadMainPage("view/almacen/analisis.html", onComplete);
}

function ajusteInventarios() {
    var state = {
        func: "_ajusteInventarios"
    };
    pushState(state);

    _ajusteInventarios();
}

function _ajusteInventarios() {
    if (!validaPermiso("ajusteInventarios"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initCatalogo();
        };
        loadScript("/js/view/almacen/ajusteinventario.js", onCompleteII);
    };

    loadMainPage("/view/almacen/ajusteinventario.html", onComplete);
}

function reporteCuentasporCobrar() {
    var state = {
        func: "_reporteCuentasporCobrar"
    };
    pushState(state);

    _reporteCuentasporCobrar();
}

function _reporteCuentasporCobrar() {
    if (!validaPermiso("reporteCuentasporCobrar"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initComprobantesPago();
        };
        loadScript("/js/view/ventas/reportecuentasporcobrar.js", onCompleteII);
    };

    loadMainPage("/view/ventas/reportecuentasporcobrar.html", onComplete);
}

function reporteAclaracionesSaldoDocumento() {
    var state = {
        func: "_reporteAclaracionesSaldoDocumento"
    };
    pushState(state);

    _reporteAclaracionesSaldoDocumento();
}

function _reporteAclaracionesSaldoDocumento() {
    if (!validaPermiso("reporteAclaracionesSaldoDocumento"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initReporte();
        };
        loadScript("/js/view/ventas/reporteaclaracionessaldodocumento.js", onCompleteII);
    };

    loadMainPage("/view/ventas/reporteaclaracionessaldodocumento.html", onComplete);
}

function reporteDevolucionesVenta() {
    var state = {
        func: "_reporteDevolucionesVenta"
    };
    pushState(state);

    _reporteDevolucionesVenta();
}

function _reporteDevolucionesVenta() {
    if (!validaPermiso("reporteDevolucionesVenta"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initDevolucionesCliente();
        };
        loadScript("/js/view/credito/reportedevolucionesventa.js", onCompleteII);
    };

    loadMainPage("/view/credito/reportedevolucionesventa.html", onComplete);
}

function reporteajusteInventarios() {
    var state = {
        func: "_reporteajusteInventarios"
    };
    pushState(state);

    _reporteajusteInventarios();
}

function _reporteajusteInventarios() {
    if (!validaPermiso("reporteajusteInventarios"))
        return false;

    function onComplete() {
        function onCompleteII() {
            initReporte();
        };
        loadScript("/js/view/almacen/reporteajusteinventarios.js", onCompleteII);
    };

    loadMainPage("/view/almacen/reporteajusteinventarios.html", onComplete);
}

//
//
//

function validaObservacionPedido(string){
    var out = '';
    //Se añaden las letras validas
    var filtro = 'abcdefghijklmnñopqrstuvwxyzABCDEFGHIJKLMNÑOPQRSTUVWXYZ1234567890 \n';//Caracteres validos
	
    for (var i=0; i<string.length; i++)
       if (filtro.indexOf(string.charAt(i)) != -1) 
	     out += string.charAt(i);
    return out;
}

function dialogoObservacionesPedido(rowdata, campo, editable, complete) {
    if (!validaPermiso("capturaObservacionesPedido"))
        return false;

    var onComplete = function(response) {
        var $content = $(response);

        var data;

        var aceptar = function() {
            data = getValoresForma("#form-observaciones");

            data["id"] = "GuardarObservaciones";
            data["usuario"] = usuario.usuario;

            var onFailG = function(err) {
                var msg = "Error al guardar las observaciones.<br><br><b>("+err.status+") "+err.statusText+"</b>";
                notify_error(msg, $notify);
            };
            var onErrorG = function(response) {
                if (response.exception.indexOf("WebException")!==-1) {
                    notify_warning(response.mensaje, $notify);
                } else {
                    notify_error(response.exception, $notify);
                }
            };
            var onCompleteG = function(response) {
                data["flobservaciones"] = parseInt(response.wrn);
                $observaciones.attr("readonly", true);
                $modalDialog3.modal("hide");
            };
            mvc(data, onCompleteG, onFailG, onErrorG);
        };

        var $buttonAceptar = $("<button type=\"button\" class=\"btn btn-outline-success\">Aceptar</button>");
        $buttonAceptar.click(function() {
            if (editable) {
                aceptar();
            } else {
                data = undefined;
                $modalDialog3.modal("hide");
            }
        });
        var $buttonCancelar = $("<button type=\"button\" class=\"btn btn-outline-secondary\">Cancelar</button>");
        $buttonCancelar.click(function() {
            data = undefined;
            $modalDialog3.modal("hide");
        });

        $("#modalDialog3Label").html("Pedido Observaciones");
        $("#modalDialog3Document").addClass("modal-lg");
        $("#modalDialog3Header").removeClass();
        $("#modalDialog3Header").addClass("modal-header bg-info text-white");
        $("#modalDialog3Body").empty();
        $("#modalDialog3Body").append($content);
        $("#modalDialog3Footer").empty();
        $("#modalDialog3Footer").append($buttonCancelar);
        $("#modalDialog3Footer").append($buttonAceptar);

        $("#form-observaciones [name=compania]").val(rowdata.compania);
        $("#form-observaciones [name=flpedido]").val(rowdata.flpedido);
        $("#form-observaciones [name=campo]").val(campo);

        var $observaciones = $("#form-observaciones [name=observaciones]");
        if (editable)
            $observaciones.removeAttr("readonly");

        var $notify = $("#observaciones-notificacion");
        notify_info("Listo.", $notify);

        var flobservaciones = rowdata[campo];
        var $campo = $("#titulo-campo");
        if (campo==="observaciones") {
            $campo.html("Pedido");
            $observaciones.attr("maxlength","250");
            $observaciones.attr("onkeyup","this.value=validaObservacionPedido(this.value)");
        }
        else if (campo==="observacionesprecios") {
            $campo.html("Precios");
        }
        else if (campo==="observacionescredito") {
            $campo.html("Cr&eacute;dito");
        }
        if (flobservaciones) {
            var onFailO = function(err) {
                var msg = "Error al buscar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
                notify_error(msg, $notify);
            };
            var onErrorO = function(response) {
                if (response.exception.indexOf("WebException")!==-1) {
                    notify_warning(response.mensaje, $notify);
                } else {
                    notify_error(response.exception, $notify);
                }
            };
            var onCompleteO = function(response) {
                $observaciones.val(response.observaciones);
                notify_info("Listo.", $notify);
            };
            notify_secondary("Buscando Observaciones ...", $notify);
            registro("mx.com.quezada.web.dao.entity.ObservacionesDAO", rowdata.compania+"|"+flobservaciones,
                onCompleteO, onErrorO, onFailO);
        }

        $modalDialog3.unbind("shown.bs.modal");
        $modalDialog3.on("shown.bs.modal", function () {
            $observaciones.focus();
        });
        $modalDialog3.unbind("hidden.bs.modal");
        $modalDialog3.on("hidden.bs.modal", function() {
            if (data) {
                var aceptarII = function() {
                    if (complete)
                        complete(data);
                };
                mensaje("Observaciones guardadas correctamente.", aceptarII);
            }
        });

        $modalDialog3.modal({
            keyboard: false,
            backdrop: "static"
        });
    };

    loadPage("view/ventas/pedido-observaciones.html", onComplete);
}

function dialogoImagePedido(rowdata, editable, complete) {

    var onComplete = function(response) {
        var $content = $(response);

        var data;

        var aceptar = function() {
            wm();
            var $notify = $("#imagen-notificacion");

            $("#form-imagen").submit(function (e) {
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
                            notify_error(response.mensaje, $notify);
                        } else {
                            notify_success("Archivo agregado correctamente.", $notify);
                        }
                    },
                    error: function (jqXHR, textStatus, errorThrown) {
                        cwm();
                        notify_error(errorThrown, $notify);
                    }
                });
                e.preventDefault();
                //e.unbind();
            });
            $("#form-imagen").submit();

        };

        var $buttonAceptar = $("<button type=\"button\" class=\"btn btn-outline-success\">Aceptar</button>");
        $buttonAceptar.click(function() {
            if (editable) {
                aceptar();
            } else {
                data = undefined;
                $modalDialog3.modal("hide");
            }
        });
        var $buttonCancelar = $("<button type=\"button\" class=\"btn btn-outline-secondary\">Cancelar</button>");
        $buttonCancelar.click(function() {
            data = undefined;
            $modalDialog3.modal("hide");
        });

        $("#modalDialog3Label").html("Imagen");
        $("#modalDialog3Document").addClass("modal-lg");
        $("#modalDialog3Header").removeClass();
        $("#modalDialog3Header").addClass("modal-header bg-info text-white");
        $("#modalDialog3Body").empty();
        $("#modalDialog3Body").append($content);
        $("#modalDialog3Footer").empty();
        $("#modalDialog3Footer").append($buttonCancelar);
        $("#modalDialog3Footer").append($buttonAceptar);

        $("#form-imagen [name=compania]").val(rowdata.compania);
        $("#form-imagen [name=flpedido]").val(rowdata.flpedido);
        $("#form-imagen [name=codigo]").val(rowdata.codigo);


        var $notify = $("#imagen-notificacion");
        notify_info("Listo.", $notify);

        $modalDialog3.unbind("shown.bs.modal");
        $modalDialog3.on("shown.bs.modal", function () {
            //$observaciones.focus();
        });
        $modalDialog3.unbind("hidden.bs.modal");
        $modalDialog3.on("hidden.bs.modal", function() {
            if (data) {
                var aceptarII = function() {
                    if (complete)
                        complete(data);
                };
                mensaje("Imagen guardada correctamente.", aceptarII);
            }
        });

        $modalDialog3.modal({
            keyboard: false,
            backdrop: "static"
        });
    };

    loadPage("view/ventas/pedidosc-uploadImage.html", onComplete);
}

function dialogoObservacionesContenedorSurtido(rowdata, campo, editable, complete) {
    //if (!validaPermiso("capturaObservacionesContenedorSurtido"))
    //    return false;

    var onComplete = function(response) {
        var $content = $(response);

        var data;

        var aceptar = function() {
            data = getValoresForma("#form-observaciones");

            data["id"] = "GuardarObservacionesCS";
            data["usuario"] = usuario.usuario;

            var onFailG = function(err) {
                var msg = "Error al guardar las observaciones.<br><br><b>("+err.status+") "+err.statusText+"</b>";
                notify_error(msg, $notify);
            };
            var onErrorG = function(response) {
                if (response.exception.indexOf("WebException")!==-1) {
                    notify_warning(response.mensaje, $notify);
                } else {
                    notify_error(response.exception, $notify);
                }
            };
            var onCompleteG = function(response) {
                data["flobservaciones"] = parseInt(response.wrn);
                $observaciones.attr("readonly", true);
                $modalDialog3.modal("hide");
            };
            mvc(data, onCompleteG, onFailG, onErrorG);
        };

        var $buttonAceptar = $("<button type=\"button\" class=\"btn btn-outline-success\">Aceptar</button>");
        $buttonAceptar.click(function() {
            if (editable) {
                aceptar();
            } else {
                data = undefined;
                $modalDialog3.modal("hide");
            }
        });
        var $buttonCancelar = $("<button type=\"button\" class=\"btn btn-outline-secondary\">Cancelar</button>");
        $buttonCancelar.click(function() {
            data = undefined;
            $modalDialog3.modal("hide");
        });

        $("#modalDialog3Label").html("Contenedor Surtido Observaciones");
        $("#modalDialog3Document").addClass("modal-lg");
        $("#modalDialog3Header").removeClass();
        $("#modalDialog3Header").addClass("modal-header bg-info text-white");
        $("#modalDialog3Body").empty();
        $("#modalDialog3Body").append($content);
        $("#modalDialog3Footer").empty();
        $("#modalDialog3Footer").append($buttonCancelar);
        $("#modalDialog3Footer").append($buttonAceptar);

        $("#form-observaciones [name=compania]").val(rowdata.compania);
        $("#form-observaciones [name=flcontenedor]").val(rowdata.flcontenedor);
        $("#form-observaciones [name=campo]").val(campo);

        var $observaciones = $("#form-observaciones [name=observaciones]");
        if (editable)
            $observaciones.removeAttr("readonly");

        var $notify = $("#observaciones-notificacion");
        notify_info("Listo.", $notify);

        var flobservaciones = rowdata[campo];
        var $campo = $("#titulo-campo");
        if (campo==="observaciones") {
            $campo.html("Contenedor Surtido");
        }
        if (flobservaciones) {
            var onFailO = function(err) {
                var msg = "Error al buscar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
                notify_error(msg, $notify);
            };
            var onErrorO = function(response) {
                if (response.exception.indexOf("WebException")!==-1) {
                    notify_warning(response.mensaje, $notify);
                } else {
                    notify_error(response.exception, $notify);
                }
            };
            var onCompleteO = function(response) {
                $observaciones.val(response.observaciones);
                notify_info("Listo.", $notify);
            };
            notify_secondary("Buscando Observaciones ...", $notify);
            registro("mx.com.quezada.web.dao.entity.ObservacionesDAO", rowdata.compania+"|"+flobservaciones,
                onCompleteO, onErrorO, onFailO);
        }

        $modalDialog3.unbind("shown.bs.modal");
        $modalDialog3.on("shown.bs.modal", function () {
            $observaciones.focus();
        });
        $modalDialog3.unbind("hidden.bs.modal");
        $modalDialog3.on("hidden.bs.modal", function() {
            if (data) {
                var aceptarII = function() {
                    if (complete)
                        complete(data);
                };
                mensaje("Observaciones guardadas correctamente.", aceptarII);
            }
        });

        $modalDialog3.modal({
            keyboard: false,
            backdrop: "static"
        });
    };

    loadPage("view/surtido/contenedorsurtido-observaciones.html", onComplete);
}

//
//
//

function validaPermiso(permiso) {
    $("#navbarTogglerHeader").collapse("hide");

    if (!usuario.permisos.includes(permiso)) {
        error("Usted no tiene permiso para esta opci&oacute;n \"<b>"+permiso+"</b>\".");
        return false;
    }

    return true;
}

function cerrarSesion() {
    var aceptar = function() {
        var data = {
            id: "IniciaSesion",
            cerrar: "OK"
        };
        var done = function(response) {
            top.location = "/pmna";
        };
        var fail = function(err) {
            error("Error al Cerrar la Sesi&oacute;n.<br><br><b>("+err.status+") "+err.statusText+"</b>");
        };
        mvc(data, done, fail);
    };

    pregunta("&iquest;Realmente desea cerrar la sesi&oacute;n?", aceptar);
}

function ejecutaReporte(reporte, params) {
    $modalDialogBusquedas.modal("hide");
    top.location = "Reporteador?reporte="+reporte+"&"+params;
    //setTimeout(function(){ top.location = "DownloadEtiqueta?reporte="+reporte+"&"+params; }, 10000);
}

function abreOpciones(titulo, opciones) {
    var $div = $("<div></div>");

    $.each(opciones, function(n, elem) {
        $div.append("<div class=\"reporte\"><button type=\"button\" class=\"btn btn-outline-secondary reporte-button\" "
            +"onclick=\""+elem.funcion+"\">"+elem.nombre+"</button></div>");
    });

    var $buttonAceptar = $("<button type=\"button\" class=\"btn btn-outline-success\">Aceptar</button>");
    $buttonAceptar.click(function() {
        $modalDialogBusquedas.modal("hide");
    });
    var $buttonCancelar = $("<button type=\"button\" class=\"btn btn-outline-secondary\">Cancelar</button>");
    $buttonCancelar.click(function() {
        $modalDialogBusquedas.modal("hide");
    });

    $("#modalDialogBusquedasLabel").html(titulo);
    $("#modalDialogBusquedasDocument").addClass("modal-md");
    $("#modalDialogBusquedasHeader").removeClass();
    $("#modalDialogBusquedasHeader").addClass("modal-header bg-info text-white");
    $("#modalDialogBusquedasBody").empty();
    $("#modalDialogBusquedasBody").append($div);
    $("#modalDialogBusquedasFooter").empty();
    $("#modalDialogBusquedasFooter").append($buttonCancelar);
    $("#modalDialogBusquedasFooter").append($buttonAceptar);

    $modalDialogBusquedas.unbind("shown.bs.modal");
    $modalDialogBusquedas.unbind("hidden.bs.modal");

    $modalDialogBusquedas.modal({
        backdrop: "static"
    });
}

//
//
//

function pushState(state) {
    //console.log("pushState");
    //console.log(state);
    window.history.pushState(state, null, "");
}

function renderState(state) {
    //console.log("renderState");
    //console.log(state);
    if (!state)
        return;
    if (!state.func)
        return;
    if (!state.data) {
        var fn = window[state.func];
        if (typeof fn==="function")
            fn.apply(null, null);
    } else {
        if (state.func==="_pedidosCaptura") {
            var rowdata = {
                compania: state.data.compania,
                flpedido: state.data.flpedido
            };
            _pedidosCaptura(rowdata);
        }
        else if (state.func==="_catalogoDireccionesCliente") {
            var rowdata = {
                compania: state.data.compania,
                cliente: state.data.cliente
            };
            _catalogoDireccionesCliente(rowdata);
        }
    }
}

