
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    String methodNoti = (String) session.getAttribute("methodNoti");
    String titleNoti = (String) session.getAttribute("titleNoti");
    Boolean statusNoti = (Boolean) session.getAttribute("statusNoti");
    String messageNoti = (String) session.getAttribute("messageNoti");

    session.removeAttribute("methodNoti");
    session.removeAttribute("titleNoti");
    session.removeAttribute("statusNoti");
    session.removeAttribute("messageNoti");

    if (titleNoti != null) {
        String statusTitle = "";
        String statusColor = "";
        String strokeColor = "";
        String statusNote = "";
        String textColor = "";
        String svgIcon = "";

        if (statusNoti) {
            statusTitle = titleNoti + " thành công";
            statusColor = "linear-gradient(135deg, #d0f0dc, #e6fff2)";
            statusNote = messageNoti;
            textColor = "text-success";
            strokeColor = "#28a745";
        } else {
            statusTitle = titleNoti + " thất bại";
            statusColor = "linear-gradient(135deg, #ffe2e2, #fff5f5)";
            statusNote = messageNoti;
            textColor = "text-danger";
            strokeColor = "#dc3545";
        }

        if (methodNoti.equalsIgnoreCase("FaceID")) {
            svgIcon = """
                      <path d="M7 3H5C3.89543 3 3 3.89543 3 5V7" />
                <path d="M17 3H19C20.1046 3 21 3.89543 21 5V7" />
                <path d="M16 8L16 10" />
                <path d="M8 8L8 10" />
                <path d="M9 16C9 16 10 17 12 17C14 17 15 16 15 16" />
                <path d="M12 8L12 13L11 13" />
                <path d="M7 21H5C3.89543 21 3 20.1046 3 19V17" />
                <path d="M17 21H19C20.1046 21 21 20.1046 21 19V17" />
                      """;
        } else if (methodNoti.equalsIgnoreCase("Delete")) {
            svgIcon = """
                      <path d="M10 12V17" />
  <path d="M14 12V17" />
  <path d="M4 7H20" />
  <path d="M6 10V18C6 19.6569 7.34315 21 9 21H15C16.6569 21 18 19.6569 18 18V10" />
  <path d="M9 5C9 3.89543 9.89543 3 11 3H13C14.1046 3 15 3.89543 15 5V7H9V5Z" />
                      """;
        } else if (methodNoti.equalsIgnoreCase("Unlock")) {
            svgIcon = """
                      <path d="M13.5 16.5854C13.5 17.4138 12.8284 18.0854 12 18.0854C11.1716 18.0854 10.5 17.4138 10.5 16.5854C10.5 15.7569 11.1716 15.0854 12 15.0854C12.8284 15.0854 13.5 15.7569 13.5 16.5854Z" fill="#0F0F0F"/>
<path fill-rule="evenodd" clip-rule="evenodd" d="M6.33367 10C6.20971 9.64407 6.09518 9.27081 5.99836 8.88671C5.69532 7.68444 5.54485 6.29432 5.89748 4.97439C6.26228 3.60888 7.14664 2.39739 8.74323 1.59523C10.3398 0.793061 11.8397 0.806642 13.153 1.32902C14.4225 1.83396 15.448 2.78443 16.2317 3.7452C16.4302 3.98851 16.6166 4.23669 16.7907 4.48449C17.0806 4.89706 16.9784 5.45918 16.5823 5.7713C16.112 6.14195 15.4266 6.01135 15.0768 5.52533C14.9514 5.35112 14.8197 5.17831 14.6819 5.0094C14.0088 4.18414 13.2423 3.51693 12.4138 3.18741C11.6292 2.87533 10.7252 2.83767 9.64112 3.38234C8.55703 3.92702 8.04765 4.6748 7.82971 5.49059C7.5996 6.35195 7.6774 7.36518 7.93771 8.39788C8.07953 8.96054 8.26936 9.50489 8.47135 10H18C19.6569 10 21 11.3431 21 13V20C21 21.6569 19.6569 23 18 23H6C4.34315 23 3 21.6569 3 20V13C3 11.3431 4.34315 10 6 10H6.33367ZM19 13C19 12.4477 18.5523 12 18 12H6C5.44772 12 5 12.4477 5 13V20C5 20.5523 5.44772 21 6 21H18C18.5523 21 19 20.5523 19 20V13Z" fill="#0F0F0F"/>
                      """;

        } else if (methodNoti.equalsIgnoreCase("Warning")) {
            svgIcon = """
  <path d="M18 17H6C6 12 8 9 8 7a4 4 0 1 1 8 0c0 2 2 5 2 10Z"/>
  <path d="M15 17H9"/>
  <path d="M10 21h4"/>
                  """;
        } else if (methodNoti.equalsIgnoreCase("keypad")) {
            svgIcon = """
                  <path d="M7 5H4a1 1 0 0 1-1-1V2a1 1 0 0 1 1-1h3a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1zm.001-1L7 4.5zM4 2v2h3V2zm10 3h-3a1 1 0 0 1-1-1V2a1 1 0 0 1 1-1h3a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1zm.001-1L14 4.5zM11 2v2h3V2zm10 3h-3a1 1 0 0 1-1-1V2a1 1 0 0 1 1-1h3a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1zm.001-1L21 4.5zM18 2v2h3V2zM7 11H4a1 1 0 0 1-1-1V8a1 1 0 0 1 1-1h3a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1zm.001-1L7 10.5zM4 8v2h3V8zm10 3h-3a1 1 0 0 1-1-1V8a1 1 0 0 1 1-1h3a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1zm.001-1l-.001.5zM11 8v2h3V8zm10 3h-3a1 1 0 0 1-1-1V8a1 1 0 0 1 1-1h3a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1zm.001-1l-.001.5zM18 8v2h3V8zM7 17H4a1 1 0 0 1-1-1v-2a1 1 0 0 1 1-1h3a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1zm.001-1L7 16.5zM4 14v2h3v-2zm10 3h-3a1 1 0 0 1-1-1v-2a1 1 0 0 1 1-1h3a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1zm.001-1l-.001.5zM11 14v2h3v-2zm10 3h-3a1 1 0 0 1-1-1v-2a1 1 0 0 1 1-1h3a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1zm.001-1l-.001.5zM18 14v2h3v-2zm-4 9h-3a1 1 0 0 1-1-1v-2a1 1 0 0 1 1-1h3a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1zm.001-1l-.001.5zM11 20v2h3v-2z"/><path fill="none" d="M0 0h24v24H0z"/>
                  """;
        }else if(methodNoti.equalsIgnoreCase("key")){
        svgIcon = """
<path d="M21.0667 5C21.6586 5.95805 22 7.08604 22 8.29344C22 11.7692 19.1708 14.5869 15.6807 14.5869C15.0439 14.5869 13.5939 14.4405 12.8885 13.8551L12.0067 14.7333C11.272 15.465 11.8598 15.465 12.1537 16.0505C12.1537 16.0505 12.8885 17.075 12.1537 18.0995C11.7128 18.6849 10.4783 19.5045 9.06754 18.0995L8.77362 18.3922C8.77362 18.3922 9.65538 19.4167 8.92058 20.4412C8.4797 21.0267 7.30403 21.6121 6.27531 20.5876C6.22633 20.6364 5.952 20.9096 5.2466 21.6121C4.54119 22.3146 3.67905 21.9048 3.33616 21.6121L2.45441 20.7339C1.63143 19.9143 2.1115 19.0264 2.45441 18.6849L10.0963 11.0743C10.0963 11.0743 9.3615 9.90338 9.3615 8.29344C9.3615 4.81767 12.1907 2 15.6807 2C16.4995 2 17.282 2.15509 18 2.43738"/>
<path d="M17.8851 8.29353C17.8851 9.50601 16.8982 10.4889 15.6807 10.4889C14.4633 10.4889 13.4763 9.50601 13.4763 8.29353C13.4763 7.08105 14.4633 6.09814 15.6807 6.09814C16.8982 6.09814 17.8851 7.08105 17.8851 8.29353Z"/>                  """;
    }else if(methodNoti.equalsIgnoreCase("Register")){
    svgIcon = """
              <path id="Path_184" data-name="Path 184" d="M57.5,41a.5.5,0,0,0-.5.5V43H47V31h2v.5a.5.5,0,0,0,.5.5h5a.5.5,0,0,0,.5-.5V31h2v.5a.5.5,0,0,0,1,0v-1a.5.5,0,0,0-.5-.5H55v-.5A1.5,1.5,0,0,0,53.5,28h-3A1.5,1.5,0,0,0,49,29.5V30H46.5a.5.5,0,0,0-.5.5v13a.5.5,0,0,0,.5.5h11a.5.5,0,0,0,.5-.5v-2A.5.5,0,0,0,57.5,41ZM50,29.5a.5.5,0,0,1,.5-.5h3a.5.5,0,0,1,.5.5V31H50Zm11.854,4.646-2-2a.5.5,0,0,0-.708,0l-6,6A.5.5,0,0,0,53,38.5v2a.5.5,0,0,0,.5.5h2a.5.5,0,0,0,.354-.146l6-6A.5.5,0,0,0,61.854,34.146ZM54,40V38.707l5.5-5.5L60.793,34.5l-5.5,5.5Zm-2,.5a.5.5,0,0,1-.5.5h-2a.5.5,0,0,1,0-1h2A.5.5,0,0,1,52,40.5Zm0-3a.5.5,0,0,1-.5.5h-2a.5.5,0,0,1,0-1h2A.5.5,0,0,1,52,37.5ZM54.5,35h-5a.5.5,0,0,1,0-1h5a.5.5,0,0,1,0,1Z" transform="translate(-46 -28)"/>
              """;
    }else if(methodNoti.equalsIgnoreCase("ProtectMode")){
    svgIcon = """
<path d="M15 12L12 12M12 12L9 12M12 12L12 9M12 12L12 15"/>
<path d="M3 10.4167C3 7.21907 3 5.62028 3.37752 5.08241C3.75503 4.54454 5.25832 4.02996 8.26491 3.00079L8.83772 2.80472C10.405 2.26824 11.1886 2 12 2C12.8114 2 13.595 2.26824 15.1623 2.80472L15.7351 3.00079C18.7417 4.02996 20.245 4.54454 20.6225 5.08241C21 5.62028 21 7.21907 21 10.4167C21 10.8996 21 11.4234 21 11.9914C21 14.4963 20.1632 16.4284 19 17.9041M3.19284 14C4.05026 18.2984 7.57641 20.5129 9.89856 21.5273C10.62 21.8424 10.9807 22 12 22C13.0193 22 13.38 21.8424 14.1014 21.5273C14.6796 21.2747 15.3324 20.9478 16 20.5328"/> 
              """;
    }


%>


<!-- Face ID Success Panel -->
<div class="card border-0 shadow-lg rounded-4 p-4 mx-auto mt-5 fade-in alert-auto-hide"
     style="max-width: 500px; background: <%= statusColor%>;" id="common-alert">
    <div class="d-flex align-items-center">

        <!-- Face ID Apple-style Icon -->
        <div class="me-4">
            <svg width="60" height="60" viewBox="0 0 24 24" fill="none"
                 xmlns="http://www.w3.org/2000/svg"
                 style="stroke: <%= strokeColor%>; stroke-width: 1.5; stroke-linecap: round; stroke-linejoin: round;">
                <%= svgIcon%>
            </svg>

        </div>

        <!-- Nội dung -->
        <div>
            <h5 class="fw-bold <%= textColor%> mb-1"><%= statusTitle%></h5>
            <p class="mb-0 text-muted"><%= statusNote%></p>
        </div>

        <!-- Nút đóng -->
        <button type="button" class="btn-close position-absolute top-0 end-0 m-3" aria-label="Close"
                onclick="document.getElementById('common-alert').style.display = 'none'"></button>
    </div>   

</div>

<div style="height: 30px;"></div>

<% }%>

<!-- Tự động hiển thị modal -->
<script>
    window.onload = function () {
        const alertBox = document.getElementById('common-alert');

        // Hiển thị alert (nếu ẩn mặc định bằng CSS)
        alertBox.style.display = 'block';

        // Tự động ẩn sau 5 giây
        setTimeout(function () {
            alertBox.style.opacity = '0';
            setTimeout(() => {
                alertBox.style.display = 'none';
            }, 500); // chờ hiệu ứng mờ dần xong rồi ẩn luôn
        }, 5000);
    };
</script>

<!-- Bootstrap Icons -->
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.5/font/bootstrap-icons.css">





