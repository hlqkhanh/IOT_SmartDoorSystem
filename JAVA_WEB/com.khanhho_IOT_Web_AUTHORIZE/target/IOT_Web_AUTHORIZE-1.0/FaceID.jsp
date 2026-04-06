<%@page import="entity.FaceData"%>
<%@page import="java.util.List"%>
<%@page import="service.FaceDataService"%>
<%@page import="entity.IPAddress"%>
<%@page import="entity.StatusVariable"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>


<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Face ID Management</title>

        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
        <!-- Bootstrap Icons CDN -->
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.5/font/bootstrap-icons.css">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

        <link rel="stylesheet" href="faceID/style.css"/>
    </head>
    <body>

        <%@include file="Header.jsp" %>
        <div class="container">
            <div class="row g-4 mb-5">


                <form id="form1" method="POST" action="FaceID" style="display:none;">
                    <input type="hidden" name="formMessage" value="form1">
                </form>

                <div class="col">
                    <div class="card text-center p-4" style="cursor: pointer;" onclick="document.getElementById('form1').submit();">
                        <i class="fas fa-camera"></i>
                        <h5>Create New FaceID</h5>
                    </div>
                </div>

                <%                    if (StatusVariable.cameraOn) {
                %>
                <!-- Panel đăng ký FaceID -->
                <div id="faceOverlay">
                    <div class="card p-4 shadow-lg rounded" style="width: 500px; max-width: 95%; background-color: white; position: relative;">

                        <!-- Nút đóng -->
                        <button class="close-btn" onclick ="document.getElementById('form1').submit();" >×</button>

                        <h4 class="text-center mb-3">Đăng ký Face ID</h4>

                        <!-- Camera Stream -->
                        <div class="text-center mb-3">
                            <img src="https://<%= IPAddress.getNGROK_TOMCAT_SERVER() %>/IOT201_AUTHORIZE/Proxy"
                                 class="img-fluid border rounded"
                                 style="max-height: 300px;"
                                 alt="Live Camera" />
                        </div>

                        <!-- Form đăng ký -->
                        <form action="FaceID" method="POST">
                            <div class="mb-3">
                                <input type="text" name="faceName" class="form-control" placeholder="Nhập tên khuôn mặt" required />
                            </div>
                            <button type="submit" class="btn btn-success w-100">Đăng ký</button>
                        </form>
                    </div>
                </div>
                <%
                    }
                %>


                <div class="col">
                    <div class="card text-center p-4" data-bs-toggle="collapse" data-bs-target="#deleteForm">
                        <i class="fas fa-user-minus"></i>
                        <h5>Delete FaceID</h5>
                    </div>
                    <div class="collapse mt-3" id="deleteForm">
                        <form action="FaceID" method="POST">
                            <input type="number" name="faceID" class="form-control mb-2" placeholder="Enter Face's ID">
                            <button class="btn btn-danger">Delete</button>
                        </form>
                    </div>
                </div>

                <div class="col">
                    <div class="card text-center p-4" role="button"
                         data-bs-toggle="modal" data-bs-target="#confirmDeleteAllModal"
                         style="cursor: pointer;">
                        <i class="fas fa-trash fa-2x mb-2"></i>
                        <h5>Delete All</h5>
                    </div>
                </div>

                <div class="modal fade" id="confirmDeleteAllModal" tabindex="-1" aria-labelledby="confirmDeleteAllLabel" aria-hidden="true">
                    <div class="modal-dialog modal-dialog-centered">
                        <div class="modal-content ">

                            <div class="modal-header" style="background: #cc0000">
                                <h5 class="modal-title text-white" id="confirmDeleteAllLabel">Xác nhận xóa tất cả</h5>
                                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Đóng"></button>
                            </div>

                            <div class="modal-body">
                                Bạn có chắc chắn muốn xóa toàn bộ dữ liệu không? Hành động này không thể hoàn tác.
                            </div>

                            <div class="modal-footer">
                                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Hủy</button>
                                <form action="FaceID" method="POST">
                                    <input type="hidden" name="deleteAll" value="true">
                                    <button type="submit" class="btn btn-danger">Xóa tất cả</button>
                                </form>
                            </div>

                        </div>
                    </div>
                </div>

            </div>


            <%@include file="Notification.jsp" %>



            <%
                FaceDataService faceDataService = new FaceDataService();
                List<FaceData> faceDataList = faceDataService.getFaceDataList();
            %>

            <div class="MemberList">
                <div class="card-header">
                    <i class="fas fa-users icon"></i>FaceID List
                </div>
                <table>
                    <thead>
                        <tr>
                            <th><i class="fas fa-hashtag icon"></i>ID</th>
                            <th><i class="fas fa-user icon"></i>Face Name</th>
                            <th><i class="fas fa-calendar icon"></i>Register Date</th>
                        </tr>
                    </thead>
                    <tbody>
                        <%
                            for (FaceData faceData : faceDataList) {

                        %>
                        <tr>
                            <td><%= faceData.getFaceId()%></td>
                            <td><%= faceData.getFaceName()%></td>
                            <td><%= faceData.getRegisterDate()%></td>
                        </tr>
                        <%
                            }
                        %>
                    </tbody>
                </table>

                <%
                    if (faceDataList.isEmpty()) {
                %>
                <h3 style="margin-top: 30px; text-align: center">Không tìm thấy dữ liệu FaceID</h3>
                <%
                    }
                %>
            </div>

            
        </div>

        <script src="faceID/script.js"></script>
        
    </body>
</html>