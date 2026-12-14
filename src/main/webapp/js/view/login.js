
function initLogin() {
    $("#navTop").hide();
    $("#navBottom").hide();

    var login = gcv("login");
    if (login) {
        var valores = JSON.parse(login);
        pasaValoresForma("#form-login", valores);
    }
}

function iniciaSesion() {
    var $form = $("#form-login");
    var pass = validaDatosForma($form);
    if (!pass)
        notify_error("Hay errores con los datos, favor de corregirlos.");

    var data = getValoresForma("#form-login");

    if (data.recordar==="1") {
        scv("login", JSON.stringify(data), 7);
    } else {
        rcv("login");
    }

    data["id"] = "IniciaSesion";

    var done = function(response) {
        var inicio = function() {
            top.location = "/pmna";
        };
        mensaje("Bienvenido <b>"+response.nombre+"</b> a la aplicaci&oacute;n de PMNA - Portal.", inicio);
    };
    var fail = function(err) {
        error("Error al Iniciar la Sesi&oacute;n.<br><br><b>("+err.status+") "+err.statusText+"</b>");
    };
    mvc(data, done, fail);
}
