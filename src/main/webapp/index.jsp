<%@page contentType="text/html" pageEncoding="UTF-8"%>

<!doctype html>

<%@page import="java.lang.reflect.Field"%>
<%@page import="mx.com.quezada.web.to.UsuarioTO" %>

<%
    UsuarioTO usuario = (UsuarioTO)session.getAttribute("usuario");
    boolean loggeado = usuario!=null;
    if (usuario==null)
        usuario = new UsuarioTO();
%>

<%
    response.setHeader("Cache-Control", "no-cache");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 60);
%>

<html lang="en">
    <head>
        <!-- Required meta tags -->
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
        <meta name="description" content="">
        <meta name="author" content="">
        <link rel="icon" href="img/favicon.ico">

        <!-- Bootstrap CSS -->
        <!--<link rel="stylesheet" id="css-main" href="css/codebase.min.css">-->
        <link rel="stylesheet" type="text/css" href="css/bootstrap/bootstrap.css">
        <link rel="stylesheet" type="text/css" href="css/bootstrap/font-awesome.min.css">
        <link rel="stylesheet" type="text/css" href="css/jqx/jqx.base.css">
        <link rel="stylesheet" type="text/css" href="css/jqx/jqx.arctic.css">
        <link rel="stylesheet" type="text/css" href="css/quezada.css">

        <title>PMNA - Portal</title>

        <script type="text/javascript">
            var index = "index.jsp";
            var loggeado = <%=loggeado%>;
            var usuario = {
            <%
    Field[] fields = usuario.getClass().getDeclaredFields();
    for (Field field : fields) {
        Object value = field.get(usuario);
        String comillas = value instanceof String ? "\"" : "";
        out.write("                " + field.getName() + ": " + comillas + value + comillas + ",\n");
    }
            %>
            };
        </script>
    </head>

    <body>

        <%@include file="/view/content/header.html"%>
        <div style="height: 80px;"></div>
        <div class="container" id="mainContent">
        </div>
        <div style="height: 80px;"></div>
        <%@include file="/view/content/footer.html"%>

        <div id="modalDialog" class="modal fade" tabindex="-1" role="dialog" aria-labelledby="modalDialogLabel" aria-hidden="true">
            <div class="modal-dialog" id="modalDialogDocument" role="document">
                <div class="modal-content">
                    <div class="modal-header" id="modalDialogHeader">
                        <h5 class="modal-title" id="modalDialogLabel">Modal title</h5>
                        <button type="button" class="close" data-dismiss="modal" aria-label="Close">
                            <span aria-hidden="true">&times;</span>
                        </button>
                    </div>
                    <div class="modal-body" id="modalDialogBody">
                    </div>
                    <div class="modal-footer" id="modalDialogFooter">
                    </div>
                </div>
            </div>
        </div>
        <div id="modalDialog2" class="modal fade" tabindex="-1" role="dialog" aria-labelledby="modalDialogLabel" aria-hidden="true">
            <div class="modal-dialog" id="modalDialogDocument2" role="document">
                <div class="modal-content">
                    <div class="modal-header" id="modalDialogHeader2">
                        <h5 class="modal-title" id="modalDialogLabel2">Modal title</h5>
                        <button type="button" class="close" data-dismiss="modal" aria-label="Close">
                            <span aria-hidden="true">&times;</span>
                        </button>
                    </div>
                    <div class="modal-body" id="modalDialogBody2">
                    </div>
                    <div class="modal-footer" id="modalDialogFooter2">
                    </div>
                </div>
            </div>
        </div>
        <div id="modalDialog3" class="modal fade" tabindex="-1" role="dialog" aria-labelledby="modalDialog3Label" aria-hidden="true">
            <div class="modal-dialog" id="modalDialog3Document" role="document">
                <div class="modal-content">
                    <div class="modal-header" id="modalDialog3Header">
                        <h5 class="modal-title" id="modalDialog3Label">Modal title</h5>
                        <button type="button" class="close" data-dismiss="modal" aria-label="Close">
                            <span aria-hidden="true">&times;</span>
                        </button>
                    </div>
                    <div class="modal-body" id="modalDialog3Body">
                    </div>
                    <div class="modal-footer" id="modalDialog3Footer">
                    </div>
                </div>
            </div>
        </div>
        <div id="modalDialogBusquedas" class="modal fade" tabindex="-1" role="dialog" aria-labelledby="modalDialogBusquedasLabel" aria-hidden="true">
            <div class="modal-dialog" id="modalDialogBusquedasDocument" role="document">
                <div class="modal-content">
                    <div class="modal-header" id="modalDialogBusquedasHeader">
                        <h5 class="modal-title" id="modalDialogBusquedasLabel">Modal title</h5>
                        <button type="button" class="close" data-dismiss="modal" aria-label="Close">
                            <span aria-hidden="true">&times;</span>
                        </button>
                    </div>
                    <div class="modal-body" id="modalDialogBusquedasBody">
                    </div>
                    <div class="modal-footer" id="modalDialogBusquedasFooter">
                    </div>
                </div>
            </div>
        </div>

        <!--<script src="js/lib/codebase.app.min.js"></script>-->
        <!--<script src="js/lib/jquery.min.js"></script>-->
        <script src="js/jquery/jquery-3.3.1.js"></script>
        <script src="js/bootstrap/bootstrap.js"></script>
        <script src="js/jqx/jqxcore.js"></script>
        <script src="js/jqx/jqxdata.js"></script>
        <script src="js/jqx/jqxscrollbar.js"></script>
        <script src="js/jqx/jqxbuttons.js"></script>
        <script src="js/jqx/jqxmenu.js"></script>
        <script src="js/jqx/jqxgrid.js"></script>
        <script src="js/jqx/jqxgrid.sort.js"></script>
        <script src="js/jqx/jqxgrid.selection.js"></script>
        <script src="js/jqx/jqxgrid.edit.js"></script>
        <script src="js/jqx/jqxgrid.columnsresize.js"></script>
        <script src="js/jqx/jqxgrid.aggregates.js"></script>
        <script src="js/jqx/jqxgrid.grouping.js"></script>
        <script src="js/jquery/jquery.fileDownload.js"></script>
        <script src="js/chart.js"></script>
        <script src="js/dom.js"></script>
        <script src="js/hashmap.js"></script>
        <script src="js/quezada.js"></script>
        <script src="js/busquedas.js"></script>
        <script src="js/view/catalogo.js"></script>
        <script src="js/view/maestrodetalle.js"></script>
        <script>
            if (!loggeado) {
                login();
            } else {
                main();
            }
            window.history.replaceState(null, null, "");
            window.onpopstate = function (event) {
                if (event.state) {
                    renderState(event.state);
                }
            };
        </script>
    </body>
</html>