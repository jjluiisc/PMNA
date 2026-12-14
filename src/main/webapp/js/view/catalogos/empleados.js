function initCatalogo() {
    var _catalogo;
    var catalogo = new catalogoABC();
    catalogo.registroCatalogo = "mx.com.quezada.web.dao.entity.EmpledoDAO";

    catalogo.initialize = function() {
        //var $compania = $("#datos [name=compania]");
        //$compania.val(usuario.compania);
        //var onComplete = function(response) {
        //    var $razonsocial = $("#datos [name=compania_razonsocial]");
        //    $razonsocial.val(response.razonsocial);
        //};
        //buscarCompania(usuario.compania, onComplete);
        
        $("#nuevo-span").click(function() {
            _catalogo.nuevoRegistro();
        });

        var $numero = $("#datos [name=numero]");
        $numero.keypress(function(e) {
            if (e.keyCode===13) {
                _catalogo.buscarRegistros();
            }
        });
        
        $("#btn-importar").click(function() {
            _catalogo.importarDatos();
        });
        
        $numero.focus();
        notify_info("Listo.");
    };
    
    catalogo.nuevoRegistroValores = function() {
        //var $compania = $("#datos [name=compania]");
        //var compania = $compania.val();
        //if (compania==="") {
        //    $compania.focus();
        //    return;
        //}

        var valores = {
            //compania: compania
        };
        return JSON.stringify(valores);
    };

    catalogo.nuevoRegistroOnComplete = function(response) {
        
        var $salario = $("#datos [name=salario]");
        var $prestamomonto = $("#datos [name=prestamomonto]");
        var $prestamofaltante = $("#datos [name=prestamofaltante]");
        var $altaimss = $("#datos [name=altaimss]");
        var $fechanacimiento = $("#datos [name=fechanacimiento]");
        
        $salario.val(response.salario);
        $prestamomonto.val(response.prestamomonto);
        $prestamofaltante.val(response.prestamofaltante);
        $altaimss.val(response.altaimss);
        $fechanacimiento.val(response.fechanacimiento);
        
        
        habilitaEmpleados();

        notify_info("Listo.");
    };

    catalogo.buscarRegistrosValores = function() {
        var $numero = $("#datos [name=numero]");
        var numero = $numero.val();
        
        deshabilitaEmpleados();

        return numero;
    };

    catalogo.buscarRegistrosBusqueda = function(complete, error) {
        var $numero = $("#datos [name=numero]");
        
        deshabilitaEmpleados();

        busquedaEmpleados($numero.val(), complete, error);
    };

    catalogo.buscarRegistrosOnAceptar = function() {
        var $numero = $("#datos [name=numero]");
        $linea.select();
        $linea.focus();
        
        deshabilitaEmpleados();
    };

    catalogo.guardarRegistroOnComplete = function(response) {
        notify_success("Registro guardado correctamente.");
    };

    catalogo.borrarRegistroConfirmadoOnComplete = function(response) {
        notify_success("Registro borrado correctamente.");

        _catalogo.limpiarRegistro();
    };

    catalogo.limpiarRegistroInit = function() {
        var $numero = $("#datos [name=numero]");
        $numero.val("");
        habilitaEmpleados();
        $numero.focus();
    };
    
    catalogo.importarDatos = function() {
        
        var $notify = $("#notificacion");
        //
        // El Certificado ya se agrego, salgo
        //
        var $archivoimportar = $("#form-importar [name=archivoimportar]");
        if ($archivoimportar.val()=="") {
            notify_error("Selecciona un archivo.", $notify);
            return;
        }

        _catalogo.archivoImportacionValidado();
              
    };
    
    catalogo.archivoImportacionValidado = function() {
        wm();

        var $notify = $("#notificacion");
        
        $("#form-importar").submit(function (e) {
            var formObj = $("#form-importar");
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
    
                    notify_success("Archivo importado correctamente.", $notify);
                    
                },
                error: function (jqXHR, textStatus, errorThrown) {
                    cwm();
                    notify_error(errorThrown, $notify);
                }
            });
            e.preventDefault();
            //e.unbind();
        });
        $("#form-importar").submit();        
    };

    catalogo.initCaptura();

    _catalogo = catalogo;
}

function deshabilitaEmpleados(){
    $("#datos [name=numero]").attr("disabled", true);
}

function habilitaEmpleados(){
    $("#datos [name=numero]").attr("disabled", false);
}

