function initCaptura() {
    notify_info("");
    var interval = setInterval(function () { revisaPaquete(); }, 10000);
}

function detenAlerta() {
    document.getElementById('mireproductor').load();
}

function revisaPaquete() {
    console.log('Executed!');
    var valores = {};
        valores["idpaquete"] = "1";
        valores["id"] = "ValidaPaquete";

        var $btnvalidar = $("#btn-revisar");

        var onAceptar = function() {
            $btnvalidar.focus();
        };
        var onFail = function(err) {
            var msg = "Error al ejecutar la accion en el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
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
            //notify_info(response.status);

            var msgs = "";
            for (var indx=0; indx<response.mensajes.length; indx++)
                msgs += response.mensajes[indx].msg+"<br>";
            if (msgs.length>0)
				if(response.status == "NOK"){
					msgs = msgs+"<br>";
					document.getElementById('mireproductor').play();
				}else
					msgs = msgs+"<br>";
                        var msgAnterior = $("#notificacion").html();            
			notify_info( msgAnterior + msgs);
            //mensaje(msgs);
        };
        //notify_info("Validando el registro ...");
        mvc(valores, onComplete, onFail, onError);
}