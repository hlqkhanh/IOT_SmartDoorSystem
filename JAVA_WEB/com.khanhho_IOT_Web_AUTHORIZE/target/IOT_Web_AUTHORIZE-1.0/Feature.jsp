<%@page import="entity.IPAddress"%>
<%@page import="entity.StatusVariable"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>


<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Features</title>

        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
        <link rel="stylesheet" href="feature/style.css"/>
    </head>
    <body>
        <%@include file="Header.jsp" %>


        <% String form = (String) request.getAttribute("form");%>

        <div class="container">



            <div class="row">

                <form id="form1" method="POST" action="Feature" style="display:none;">
                    <input type="hidden" name="message" value="form1">
                </form>

                <div class="col">
                    <div class="card" onclick=" document.getElementById('form1').submit();">
                        <i class="fas fa-video"></i>
                        <h5>Check Camera</h5>
                    </div>
                </div>


                <form id="form2" method="POST" action="Feature" style="display:none;">
                    <input type="hidden" name="message" value="form2">
                </form>

                <div class="col">
                    <div class="card" id="button2" onclick=" document.getElementById('form2').submit(); shakebell();">
                        <i class="fas fa-bell"></i>
                        <h5>Alarm</h5>
                    </div>
                </div>


                <form id="form3" method="POST" action="Feature" style="display:none;">
                    <input type="hidden" name="message" value="form3">
                </form>

                <div class="col">
                    <div class="card <%= StatusVariable.protectMode ? "active" : ""%>" id="protectCard" onclick="document.getElementById('form3').submit(); toggleProtect();">
                        <i class="fas fa fa-shield" aria-hidden="true"></i>
                        <h5>Protect Mode</h5>
                    </div>
                </div>


                <form id="form4" method="POST" action="Feature" style="display:none;">
                    <input type="hidden" name="message" value="form4">
                </form>
                <div class="col">
                    <div class="card" onclick=" document.getElementById('form4').submit(); showUnlockNotification();">
                        <i class="fas fa-door-open"></i>
                        <h5>Unlock</h5>
                    </div>
                </div>
            </div>
            
            <%@include file="Notification.jsp" %>

            <%
                if (StatusVariable.cameraOn) {
            %>
            <div id="cameraScreen" style="margin-top: 50px; text-align: center">
                <h4>🔴 Live Camera</h4>
                <img src="https://<%= IPAddress.getNGROK_TOMCAT_SERVER() %>/IOT201_AUTHORIZE/Proxy" />
            </div>
            <%
                }

            %>


        </div>





        <script>
            <% if (form != null) {
                    if (form.equals("form1")) {

            %>

            <%            } else if (form.equals("form2")) {
            %>
            window.onload = function () {
                shakeBell(document.getElementById('button2')); // gọi hàm khi trang Feature.jsp load lại
            }

            <%
            } else if (form.equals("form3")) {
            %>
            window.onload = function () {
                toggleProtect(); // gọi hàm khi trang Feature.jsp load lại
            }

            <%
            } else if (form.equals("form4")) {
            %>
            window.onload = function () {
                showUnlockNotification(); // gọi hàm khi trang Feature.jsp load lại
            }


            <%
                    }
                }
            %>
        </script>



        <script>


            function shakeBell(element) {
                element.classList.add("shake");
                setTimeout(() => element.classList.remove("shake"), 500);
            }

            function toggleProtect() {
                const card = document.getElementById("protectCard");
                card.classList.toggle("active");



            }



            function showUnlockNotification() {
                const notif = document.getElementById("notification");
                notif.style.display = "block";
                setTimeout(() => {
                    notif.style.display = "none";
                }, 3000);
            }
        </script>
        
        <script src="faceID/script.js"></script>
    </body>
</html>