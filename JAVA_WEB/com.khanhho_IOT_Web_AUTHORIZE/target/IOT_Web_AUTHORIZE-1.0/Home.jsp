<%@page import="entity.AccessLog"%>
<%@page import="java.util.List"%>
<%@page import="service.AccessLogService"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Smart Lock</title>

        <!-- Bootstrap Bundle (gồm cả Popper.js) -->
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
        <link rel="stylesheet" href="home/style.css"/>
    </head>

    <body>
        <%@include file="Header.jsp" %>

        <div class="container">
            <h1>Door Access Log</h1>



            <%                
                List<AccessLog> accessLogList = (List<AccessLog>) request.getAttribute("accessLogList");
            %>

            <div class="table-wrapper">
                <table class="modern-table">
                    <thead>
                        <tr>
                            <th style="border-bottom-left-radius: 12px; border-top-left-radius: 12px;"><i class="fas fa-hashtag icon"></i>No</th>
                            <th class="filter-header" onclick="toggleDropdown('typeDropdown')" >
                                <i class="fas fa-tag icon"></i>Type<i class="bi bi-caret-down-fill" style="margin-left: 10px"></i>
                                <div id="typeDropdown" class="dropdown-menu">
                                    <div onclick="filterByType('')">All</div>
                                    <div onclick="filterByType('UNLOCK')">UNLOCK</div>
                                    <div onclick="filterByType('WARNING')">WARNING</div>
                                </div>
                            </th>
                            <th class="filter-header" onclick="toggleDropdown('methodDropdown')">
                                <i class="fas fa-key icon"></i>Method<i class="bi bi-caret-down-fill" style="margin-left: 10px"></i>
                                <div id="methodDropdown" class="dropdown-menu">
                                    <div onclick="filterByMethod('')">All</div>
                                    <div onclick="filterByMethod('Face')">Face</div>
                                    <div onclick="filterByMethod('Fingerprint')">Fingerprint</div>
                                    <div onclick="filterByMethod('Web')">Web</div>
                                    <div onclick="filterByMethod('SOS')">SOS</div>
                                </div>
                            </th>
                            <th><i class="fas fa-user icon"></i>Name</th>
                            <th><i class="fas fa-image icon"></i>Image</th>
                            <th style="border-bottom-right-radius: 12px; border-top-right-radius: 12px;">
                                <div class="dropdown-wrapper" onclick="toggleDropdown('time-dropdown')">
                                    <span class="filter-header">
                                        <i class="fas fa-clock icon"></i>Time<i class="bi bi-caret-down-fill" style="margin-left: 10px"></i>
                                    </span>
                                    <div id="time-dropdown" class="dropdown-menu" onclick="event.stopPropagation();">
                                        <label for="from-date">From:</label>
                                        <input type="date" id="from-date" class="date-input" />

                                        <label for="to-date">To:</label>
                                        <input type="date" id="to-date" class="date-input" />

                                        <button onclick="applyTimeFilter(event)">Apply</button>
                                    </div>
                                </div>
                            </th>

                        </tr>
                    </thead>

                    <tbody>
                        <%
                            int i = 1;
                            for (AccessLog accessLog : accessLogList) {
                        %>


                        <tr>
                            <td><%= i++%></td>
                            <td><span class="tag <%= accessLog.getType()%> <%= accessLog.getMethod()%>"><%= accessLog.getType()%></span></td>
                            <td><%= accessLog.getMethod()%></td>
                            <td><%= accessLog.getName() == null ? "---" : accessLog.getName()%></td>
                            <td><%= accessLog.getImagePath() == null ? "-----------------" : "<img class=\"thumbnail-img\" onclick=\"showFullImage(this.src)\" src=\"" + accessLog.getImagePath() + "\" alt=\"" + accessLog.getMethod() + "\"/>"%></td>
                            <td><%= accessLog.getFormatedDate()%></td>
                        </tr>

                        <%
                            }
                        %>

                    </tbody>
                </table>
            </div>
        </div>

        <!-- Modal hiển thị ảnh -->
        <dialog id="imageDialog" onclick="this.close()">
            <img id="dialogImage" src="" alt="Phóng to ảnh"/>
        </dialog>

        <script src="home/script.js"></script>

        <!-- Bootstrap Bundle (gồm cả Popper.js) -->
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>


    </body>
</html>