
function initCatalogo(rowdata) {
    var _catalogo;
    var catalogo = new catalogoABC();
    catalogo.registroCatalogo = "mx.com.quezada.web.dao.entity.ClienteDAO";

    catalogo.initialize = function() {
        var _this = this;

        var $compania = $("#datos [name=compania]");
        $compania.val(usuario.compania);
        var onComplete = function(response) {
            var $razonsocial = $("#datos [name=compania_razonsocial]");
            $razonsocial.val(response.razonsocial);
        };
        buscarCompania(usuario.compania, onComplete);

        var $cliente = $("#datos [name=cliente]");
        $cliente.keypress(function(e) {
            if (e.keyCode===13) {
                _catalogo.buscarRegistros();
            }
        });
        $cliente.focus();

        _this.initGrid();

        $("#btn-modificar-direccion").click(function() {
            _catalogo.modificarDireccion();
        });
        $("#btn-agregar-direccion").click(function() {
            _catalogo.agregarDireccion();
        });
        $("#btn-borrar-direccion").click(function() {
            _catalogo.borrarDireccion();
        });

        if (rowdata) {
            var $cliente = $("#datos [name=cliente]");
            $cliente.val(rowdata.cliente);

            _this.buscarRegistros();
        }

        notify_info("Listo.");
    };

    catalogo.initGrid = function() {
        var sourceGrid = {
            localdata: [],
            datafields: [
                {name: "direccion", type: "string"},
                {name: "calle", type: "string"},
                {name: "noexterior", type: "string"},
                {name: "nointerior", type: "string"},
                {name: "colonia", type: "string"},
                {name: "dscolonia", type: "string"},
                {name: "poblacion", type: "string"},
                {name: "dspoblacion", type: "string"},
                {name: "entidadfederativa", type: "string"},
                {name: "dsentidadfederativa", type: "string"},
                {name: "pais", type: "string"},
                {name: "dspais", type: "string"},
                {name: "codigopostal", type: "string"}
            ],
            datatype: "array"
        };
        var cellclass = function (row, columnfield, value) {
            return "";
        };
        var dataAdapter = new $.jqx.dataAdapter(sourceGrid);
        var $grid = $("<div id=\"grid-direcciones\"></div>");
        $grid.jqxGrid({
            width: "100%",
            height: "200px",
            altrows: true,
            sortable: true,
            columnsresize: true,
            source: dataAdapter,
            columns: [
                {text: "Calle", datafield: "calle", width: "20%", cellclassname: cellclass},
                {text: "Ext.", datafield: "noexterior", width: "5%", cellclassname: cellclass},
                {text: "Int.", datafield: "nointerior", width: "5%", cellclassname: cellclass},
                {text: "Colonia", datafield: "dscolonia", width: "20%", cellclassname: cellclass},
                {text: "Poblacion", datafield: "dspoblacion", width: "20%", cellclassname: cellclass},
                {text: "Estado", datafield: "dsentidadfederativa", width: "15%", cellclassname: cellclass},
                {text: "Pais", datafield: "dspais", width: "10%", cellclassname: cellclass},
                {text: "C.P.", datafield: "codigopostal", width: "5%", cellclassname: cellclass}
            ],
            ready: function() {
                //$grid.jqxGrid("selectrow", 0);
                //$grid.jqxGrid("focus");
            }
        });
        $grid.on("rowunselect", function (event) {
            var unselectedrowindex = event.args.rowindex;

            //selectedRows.put(unselectedrowindex, false);
            $grid.jqxGrid("refresh");
        });
        $grid.on("rowselect", function (event) {
            var selectedrowindex = event.args.rowindex;
            if (selectedrowindex===-1)
                return;

            //selectedRows.put(selectedrowindex, true);
            $grid.jqxGrid("refresh");

            var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        });

        $("#direcciones").append($grid);
    };

    catalogo.buscarRegistrosValores = function() {
        var $compania = $("#datos [name=compania]");
        var compania = $compania.val();
        if (compania==="") {
            $compania.focus();
            return;
        }
        var $cliente = $("#datos [name=cliente]");
        var cliente = $cliente.val();

        return compania+"|"+cliente;
    };

    catalogo.buscarRegistrosBusqueda = function(complete, error) {
        var $compania = $("#datos [name=compania]");
        var $cliente = $("#datos [name=cliente]");

        busquedaClientes($compania.val(), $cliente.val(), complete, error);
    };

    catalogo.buscarRegistrosOnAceptar = function() {
        var $cliente = $("#datos [name=cliente]");
        $cliente.select();
        $cliente.focus();
    };

    catalogo.buscarRegistrosOnComplete = function(response) {
        pasaValoresForma("#datos", response);
        _catalogo.buscaDirecciones();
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
        var $grid = $("#grid-direcciones");
        $grid.jqxGrid("clear");
        $grid.jqxGrid("clearselection");

        var $cliente = $("#datos [name=cliente]");
        $cliente.focus();
    };

    catalogo.reportesRegistro = function() {
    };

    catalogo.buscaDirecciones = function() {
        var $compania = $("#datos [name=compania]");
        var $cliente = $("#datos [name=cliente]");

        var $grid = $("#grid-direcciones");
        $grid.jqxGrid("clear");
        $grid.jqxGrid("clearselection");

        var onAceptar = function() {
        };
        var onFail = function(err) {
            var msg = "Error al buscar las Direcciones.<br><br><b>("+err.status+") "+err.statusText+"</b>";
            notify_error(msg);
        };
        var onError = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                precaucion(response.mensaje, onAceptar);
                notify_warning(response.mensaje);
            } else {
                error(response.exception, onAceptar);
                notify_error(response.exception);
            }
        };
        var onComplete = function(response) {
            for(var index=0; index<response.length; index++) {
                var rowdata = response[index];
                var commit = $grid.jqxGrid("addrow", response.direccion, rowdata);
            }

            notify_info("Listo.");
        };

        var where = "cd.compania = '"+$compania.val()+"' AND cd.cliente = '"+$cliente.val()+"'";

        notify_secondary("Buscando las Direcciones del Cliente ...");
        coleccion("mx.com.quezada.web.collection.ClienteDireccionesCollection", where,
            onComplete, onError, onFail);
    };

    catalogo.capturaDireccion = function() {
        var $compania = $("#datos [name=compania]");
        var $cliente = $("#datos [name=cliente]");

        var state = {
            func: "_catalogoDireccionesCliente",
            data: {
                compania: $compania.val(),
                cliente: $cliente.val()
            }
        };
        pushState(state);

        _catalogo.modificaDireccion();
    };

    catalogo.agregarDireccion = function() {
        var $cliente = $("#datos [name=cliente]");
        var cliente = $cliente.val();

        var $direccion = $("#datos [name=direccion]");

        var data = {
            id: "AgregarDireccionCliente",
            compania: usuario.compania,
            cliente: cliente
        };

        var onAceptar = function() {
        };
        var onFail = function(err) {
            var msg = "Error al agregar la direccion.<br><br><b>("+err.status+") "+err.statusText+"</b>";
            notify_error(msg);
        };
        var onError = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                precaucion(response.mensaje, onAceptar);
                notify_warning(response.mensaje);
            } else {
                error(response.exception, onAceptar);
                notify_error(response.exception);
            }
        };
        var onComplete = function(response) {
            $direccion.val(response.direccion);
            _catalogo.capturaDireccion();

            notify_info("Listo.");
        };
        mvc(data, onComplete, onFail, onError);
    };

    catalogo.borrarDireccion = function() {
        var $grid = $("#grid-direcciones");
        var selectedrowindex = $grid.jqxGrid("selectedrowindex");
        if (selectedrowindex===-1) {
            var msg = "Debe de seleccionar una direcci&oacute;n.";
            precaucion(msg);
            notify_warning(msg);
            return;
        }

        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

        var $compania = $("#datos [name=compania]");
        var $cliente = $("#datos [name=cliente]");

        var data = {
            id: "BorrarDireccionCliente",
            compania: $compania.val(),
            cliente: $cliente.val(),
            direccion: rowdata.direccion
        };

        var onAceptar = function() {
        };
        var onFail = function(err) {
            var msg = "Error al borrar la direccion.<br><br><b>("+err.status+") "+err.statusText+"</b>";
            notify_error(msg);
        };
        var onError = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                precaucion(response.mensaje, onAceptar);
                notify_warning(response.mensaje);
            } else {
                error(response.exception, onAceptar);
                notify_error(response.exception);
            }
        };
        var onComplete = function(response) {
            var $grid = $("#grid-direcciones");

            var rowid = $grid.jqxGrid("getrowid", selectedrowindex);
            var commit = $grid.jqxGrid("deleterow", rowid);
            $grid.jqxGrid("ensurerowvisible", 0);
            $grid.jqxGrid("clearselection");

            notify_info("Listo.");
        };
        mvc(data, onComplete, onFail, onError);
    };

    catalogo.modificarDireccion = function() {
        var $grid = $("#grid-direcciones");
        var selectedrowindex = $grid.jqxGrid("selectedrowindex");
        if (selectedrowindex===-1) {
            var msg = "Debe de seleccionar una direcci&oacute;n.";
            precaucion(msg);
            notify_warning(msg);
            return;
        }

        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

        var $direccion = $("#datos [name=direccion]");
        $direccion.val(rowdata.direccion);
        _catalogo.capturaDireccion();
    };

    var direccion = new direccionABC();
    catalogo.modificaDireccion = direccion.modificaDireccion;
    catalogo.buscarDireccion = direccion.buscarDireccion;
    catalogo.buscarColonia = direccion.buscarColonia;
    catalogo.pasaValoresDireccion = direccion.pasaValoresDireccion;

    catalogo.initCaptura();

    _catalogo = catalogo;
}
