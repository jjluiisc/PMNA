
function initCatalogo() {
    var _catalogo;
    var catalogo = new catalogoABC();
    catalogo.registroCatalogo = "mx.com.quezada.web.dao.entity.ProveedorDAO";

    catalogo.initialize = function() {
        var $compania = $("#datos [name=compania]");
        $compania.val(usuario.compania);
        var onComplete = function(response) {
            var $razonsocial = $("#datos [name=compania_razonsocial]");
            if(response !=  undefined && response  != null)
                $razonsocial.val(response.razonsocial);
        };
        buscarCompania(usuario.compania, onComplete);
        
        $("#nuevo-span").click(function() {
            _catalogo.nuevoRegistro();
        });

        var $proveedor = $("#datos [name=proveedor]");
        $proveedor.keypress(function(e) {
            if (e.keyCode===13) {
                _catalogo.buscarRegistros();
            }
        });
        $proveedor.focus();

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
        var $idproveedor = $("#datos [name=idproveedor]");
        var $proveedor = $("#datos [name=proveedor]");
        $idproveedor.val(response.idproveedor);
        $proveedor.val(response.proveedor);
        
        deshabilitaProveedores();

        notify_info("Listo.");
    };

    catalogo.buscarRegistrosValores = function() {
        var $compania = $("#datos [name=compania]");
        var compania = $compania.val();
        if (compania==="") {
            $compania.focus();
            return;
        }
        var $proveedor = $("#datos [name=proveedor]");
        var proveedor = $proveedor.val();
        
        deshabilitaProveedores();

        return compania+"|"+proveedor;
    };

    catalogo.buscarRegistrosBusqueda = function(complete, error) {
        var $proveedor = $("#datos [name=proveedor]");
        
        deshabilitaProveedores();

        busquedaProveedores($proveedor.val(), complete, error);
    };

    catalogo.buscarRegistrosOnAceptar = function() {
        var $proveedor = $("#datos [name=proveedor]");
        $proveedor.select();
        $proveedor.focus();
        
        deshabilitaProveedores();
    };

    catalogo.buscarRegistrosOnComplete = function(response) {
        pasaValoresForma("#datos", response);
        
        deshabilitaProveedores();
        
        notify_info("Listo.");
    };

    catalogo.guardarRegistroOnComplete = function(response) {
        notify_success("Registro guardado correctamente.");
    };

    catalogo.borrarRegistroConfirmadoOnComplete = function(response) {
        notify_success("Registro borrado correctamente.");

        _catalogo.limpiarRegistro();
    };

    catalogo.limpiarRegistroInit = function() {
        var $proveedor = $("#datos [name=proveedor]");
        $proveedor.val("");
        habilitaProveedores();
        $proveedor.focus();
    };

    catalogo.reportesRegistro = function() {
        var $proveedor = $("#datos [name=proveedor]");
        var proveedor = $proveedor.val();

        var opciones = [
            {nombre: "Cuenta por Pagar", funcion: "ejecutaReporte('CuentaPorPagar','compania="+usuario.compania+"&proveedor="+proveedor+"'); return false;"}
        ];
        abreOpciones("Reportes de Proveedores", opciones);
    };

    catalogo.initCaptura();

    _catalogo = catalogo;
}

function deshabilitaProveedores(){
    $("#datos [name=proveedor]").attr("disabled", true);
}

function habilitaProveedores(){
    $("#datos [name=proveedor]").attr("disabled", false);
}

function generarReporteCXP(){
    var $proveedor = $("#datos [name=proveedor]");
    var proveedor = $proveedor.val();
    
    var parametros = getValoresForma("#datos");;
    parametros["compania"] = usuario.compania;
    parametros["usuario"] = usuario.usuario;
    parametros["proveedor"] = proveedor;
    
    var reporte = "CuentasporPagar";

    notify_secondary("Generando Reporte ...");

    var complete = function() {
        notify_success("Reporte Generado.");
    };
    download("ExportadorExcel?export="+reporte+getValoresParametros(parametros), complete);
}