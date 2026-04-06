<%@page import="service.FingerprintDataService"%>
<%@page import="entity.FingerprintData"%>
<%@page import="java.util.List"%>
<%@page import="entity.IPAddress"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>


<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Fingerprint Management</title>
        <link rel="stylesheet" href="fingerprint/style.css"/>
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">

    </head>
    <body>
        <%@include file="Header.jsp" %>
        <div class="container">

            <div class="row  mb-5">
                <div class="col ">
                    <div class="card text-center p-4" data-bs-toggle="collapse" data-bs-target="#createForm">
                        <i class="fas fa-fingerprint"></i>
                        <h5>Create New Fingerprint</h5>
                    </div>
                    <div class="collapse mt-3" id="createForm">
                        <form id="createFingerprintForm">
                            <input type="text" class="form-control mb-2" id="fingerNameInput" placeholder="Fingerprint Name">
                            <button type="button" class="btn btn-success" onclick="submitFingerprint()">Add</button>
                        </form>
                    </div>
                </div>

                <div class="modal fade" id="fingerprintModal" tabindex="-1" aria-labelledby="fingerprintModalLabel" aria-hidden="true">
                    <div class="modal-dialog modal-dialog-centered">
                        <div class="modal-content rounded-4 p-4 text-center">
                            <h5 id="fingerprintModalLabel" class="mb-3 fw-bold">Đăng ký vân tay</h5>
                            <div class="d-flex justify-content-center align-items-center gap-3">
                                <div class="icon-wrapper position-relative">
                                    <i id="fingerIcon" class="fi fi-rr-fingerprint fs-1 text-secondary"></i>
                                    <div id="scanLine"></div> <!-- dòng quét -->
                                </div>
                                <div class="flex-grow-1">
                                    <p id="fingerStatus" class="mb-0 fs-5 text-start">Đặt vân tay lần 1</p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col">
                    <div class="card text-center p-4" data-bs-toggle="collapse" data-bs-target="#deleteForm">
                        <i class="fas fa-user-minus"></i>
                        <h5>Delete Fingerprint</h5>
                    </div>
                    <div class="collapse mt-3" id="deleteForm">
                        <form action="Fingerprint" method="POST">
                            <input type="hidden" name="delete" value="id">
                            <input type="number" name="fingerprintId" class="form-control mb-2" placeholder="Enter Fingerprint's ID">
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
                                <form action="Fingerprint" method="POST">
                                    <input type="hidden" name="delete" value="all">
                                    <button type="submit" class="btn btn-danger">Xóa tất cả</button>
                                </form>
                                
                            </div>

                        </div>
                        
                    </div>
                    
                </div>

            </div>
            

            <%@include file="Notification.jsp" %>

            <%
                FingerprintDataService fingerprintDataService = new FingerprintDataService();
                List<FingerprintData> fingerprintDataList = fingerprintDataService.getFingerprintList();
            %>

            <div class="MemberList">
                <div class="card-header">
                    <i class="fas fa-users icon"></i>Fingerprint List
                </div>
                <table>
                    <thead>
                        <tr>
                            <th><i class="fas fa-hashtag icon"></i>ID</th>
                            <th><i class="fas fa-user icon"></i>Fingerprint Name</th>
                            <th><i class="fas fa-calendar icon"></i>Register Date</th>
                        </tr>
                    </thead>
                    <tbody>
                        <%
                            for (FingerprintData fingerprintData : fingerprintDataList) {

                        %>
                        <tr>
                            <td><%= fingerprintData.getFingerId()%></td>
                            <td><%= fingerprintData.getName()%></td>
                            <td><%= fingerprintData.getFormatedDate()%></td>
                        </tr>
                        <%
                            }
                        %>
                    </tbody>
                </table>

                <%
                    if (fingerprintDataList.isEmpty()) {
                %>
                <h3 style="margin-top: 30px; text-align: center">Không tìm thấy dữ liệu vân tay</h3>
                <%
                    }
                %>

            </div>
        </div>
                
        <script>
            let source = null;

            function showFingerprintModal(id = null) {
                // Nếu ESP trả về ID sau đó → cập nhật
                

                updateFingerprintStatus('waiting');

                const modal = new bootstrap.Modal(document.getElementById('fingerprintModal'));
                modal.show();
            }

            function updateFingerprintStatus(message) {
                const icon = document.getElementById('fingerIcon');
                const messageElem = document.getElementById('fingerStatus');
                const scanLine = document.getElementById('scanLine');

                icon.classList.remove('text-warning', 'text-success', 'text-danger', 'text-secondary');
                scanLine.style.display = 'none';

                let statusMessage = "";

                // Mapping trạng thái
                if (message === "waiting") {
                    statusMessage = "Vui lòng đợi";
                } else if (message === "place1") {
                    statusMessage = "Vui lòng đặt ngón tay lên cảm biến";
                } else if (message === "scanning") {
                    statusMessage = "Đang quét";
                } else if (message === "fail1" || message === "fail2") {
                    statusMessage = "Đọc vân tay thất bại";
                } else if (message === "done1" || message === "done2") {
                    statusMessage = "Đọc vân tay thành công";
                } else if (message === "remove") {
                    statusMessage = "Nhấc tay ra";
                } else if (message === "place2") {
                    statusMessage = "Vui lòng đặt ngón tay lên cảm biến lần 2";
                } else if (message === "processing") {
                    statusMessage = "Đang tạo mẫu vân tay";
                } else if (message === "fail processing") {
                    statusMessage = "Tạo mẫu vân tay thất bại";
                } else if (message === "success") {
                    statusMessage = "Đăng kí vân tay thành công";
                } else if (message === "fail enroll") {
                    statusMessage = "Đăng kí vân tay thất bại";
                } else if (message.startsWith("id:")) {
                    const id = message.split(":")[1];
                    statusMessage = "Đăng kí vân tay thành công (Id:" + id + ")";
                } else {
                    statusMessage = message;
                }

                messageElem.textContent = statusMessage;

                // Đổi màu icon
                if (message.includes("place")) {
                    icon.classList.add('text-warning');
                } else if (message.includes("scanning") || message === "processing") {
                    icon.classList.add('text-warning');
                    scanLine.style.display = 'block';
                } else if (message.includes("done")) {
                    icon.classList.add('text-success');
                } else if (message.includes("fail")) {
                    icon.classList.add('text-danger');
                } else if (message.includes("success")) {
                    icon.classList.add('text-success');
                } else if (message.includes("remove")) {
                    icon.classList.add('text-secondary');
                } else if (message.startsWith("id:")) {
                    icon.classList.add('text-success');
                } else {
                    icon.classList.add('text-secondary');
                }
            }

            function startFingerprintStream() {
                const url = "https://<%= IPAddress.getNGROK_TOMCAT_SERVER() %>/IOT201_AUTHORIZE/ESPProxy?method=fingerprint&value=1";
                source = new EventSource(url);

                source.onmessage = function (event) {
                    const message = event.data;
                    console.log("Nhận:", message);
                    updateFingerprintStatus(message);


                    // Khi ESP gửi về: id:5
                    if (message.startsWith("id:")) {
                        const id = parseInt(message.split(":")[1]);
                        console.log("⏳ Chuẩn bị gửi DB:", id, name);

                        // 🟩 Gửi ID + Name vào Servlet để lưu DB
                        saveFingerprintToDatabase(id, currentFingerprintName);
                    }

                    if (message.includes("id:") || message.includes("fail")) {
                        source.close();
                        source = null;
                    }
                };
            }

            // Gửi dữ liệu đến Servlet
            function saveFingerprintToDatabase(id, name) {
                fetch("Fingerprint", {
                    method: "POST",
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                        id: id,
                        name: name
                    })
                })
                        .then(res => res.json())
                        .then(data => {
                            console.log("Lưu vào DB thành công:", data);
                        })
                        .catch(err => {
                            console.error("Lỗi khi lưu DB:", err);
                        });
            }

            function submitFingerprint() {
                const name = document.getElementById('fingerNameInput').value.trim();
                if (!name) {
                    alert("Vui lòng nhập tên vân tay");
                    return;
                }

                currentFingerprintName = name;
                showFingerprintModal(); // Hiện modal trước
                startFingerprintStream(); // Gửi SSE
            }

            document.getElementById('fingerprintModal').addEventListener('hidden.bs.modal', function () {
                if (source) {
                    console.warn("Modal đóng — dừng SSE");
                    source.close();
                    source = null;
                }
            }
            );
        </script> 

    </body>
</html>
