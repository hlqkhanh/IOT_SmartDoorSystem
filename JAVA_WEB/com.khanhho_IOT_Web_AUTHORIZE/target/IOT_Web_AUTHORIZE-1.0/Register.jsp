
<%@page contentType="text/html" pageEncoding="UTF-8"%>



<html>
    <head>
        <meta charset="UTF-8">
        <title>Smart Lock</title>
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
        <link rel="stylesheet" href="register/style.css">
    </head>
    <body>
        <%@ include file="Header.jsp" %>

        <div class="row login-wrapper">
            <!-- Left side -->
            <div class="col left-info text-white">
                <h2 style="color: blue">
                    Nền tảng hỗ sự sử dụng 
                    <span style="color: blue">Smart Lock</span>
                    <img src="image/vet.png" alt="underline" class="w-[148px] sm:w-[119.41px] md:w-[198px] h-[8.97px] sm:h-3 md:h-3">
                </h2>


                <img src="image/iotlogo.png" alt="alt" style="width: 450px; margin-left: 150px"/>


            </div>

            <!-- Right side (Login Form) -->
            <div class="col d-flex align-items-center justify-content-center">
                <section class="login-section">
                    <h2>Đăng ký</h2>
                    
                    <%@include file="Notification.jsp" %>
                    
                    <form action="Register" method="POST">
                        <div class="form-group mb-4 input-group">
                            <span class="input-icon"><i class="fas fa-user"></i></span>
                            <input type="text" class="form-control" name="username" placeholder="Username" required>
                        </div>

                        <div class="form-group mb-4 input-group">
                            <span class="input-icon"><i class="fas fa-id-card"></i></span>
                            <input type="text" class="form-control" name="fullname" placeholder="Họ và tên" required>
                        </div>

                        <div class="form-group mb-4 input-group">
                            <span class="input-icon"><i class="fas fa-envelope"></i></span>
                            <input type="email" class="form-control" name="email" placeholder="Email" required>
                        </div>

                        <div class="form-group mb-4 input-group">
                            <span class="input-icon"><i class="fas fa-phone"></i></span>
                            <input type="tel" class="form-control" name="phone" placeholder="SĐT" required>
                        </div>

                        <div class="form-group mb-4 input-group">
                            <span class="input-icon"><i class="fas fa-lock"></i></span>
                            <input type="password" class="form-control" name="password" id="signup-password" placeholder="Password" required>
                        </div>

                        <div class="form-group mb-4 input-group">
                            <span class="input-icon"><i class="fas fa-lock"></i></span>
                            <input type="password" class="form-control" name="confirmPassword" id="signup-password2" placeholder="Confirm Password" required oninput="matchPass()">
                        </div>
                        
                        <div class="form-group mb-4 input-group">
                            <span class="input-icon"><i class="fas fa-key"></i></span>
                            <input type="text" class="form-control" name="espId" placeholder="ESP ID" required>
                        </div>

                        <div class="form-group mb-4 input-group">
                            <span class="input-icon"><i class="fas fa-key"></i></span>
                            <input type="text" class="form-control" name="key" placeholder="Security Key" required>
                        </div>

                        <button type="submit" class="btn btn-submit submit-button">Đăng ký</button>

                        <div class="text-center mt-4">
                            <p>Bạn đã có tài khoản?</p>
                            <a href="Login.jsp">Đăng nhập ngay</a>
                        </div>



                    </form>

                    <%
                        Boolean checkKey = (Boolean) request.getAttribute("checkKey");

                        if (checkKey != null) {
                            if (!checkKey) {


                    %>
                    <div class="msg" style="background-color: red; color: white; margin-bottom: -30px;padding: 7px; text-align: center; width: fit-content; justify-self: center; border-radius: 5px">Đăng nhập thất bại ! Security Key không khớp</div>
                    <%                            } else {
                        Boolean isExist = (Boolean) request.getAttribute("isExistedUsername");

                        if (isExist != null) {
                            if (isExist) {
                    %>
                    <div class="msg" style="background-color: red; color: white; margin-bottom: -30px;padding: 7px; text-align: center; width: fit-content; justify-self: center; border-radius: 5px">Tên đăng nhập đã tồn tại</div>

                    <%
                    } else {
                        Boolean isSucess = (Boolean) request.getAttribute("addSuccess");

                        if (isSucess != null) {
                            if (isSucess) {
                    %>
                    <div class="msg" style="background-color: green; color: white; margin-bottom: -30px;padding: 7px; text-align: center; width: fit-content; justify-self: center; border-radius: 5px">Đăng ký thành công</div>;
                    <%
                    } else {
                    %>
                    <div class="msg" style="background-color: red; color: white; margin-bottom: -30px;padding: 7px; text-align: center; width: fit-content; justify-self: center; border-radius: 5px">Đăng nhập thất bại ! Đã xảy ra lỗi</div>
                    <%
                                            }
                                        }
                                    }

                                }
                            }
                        }


                    %>

                </section>
            </div>

            <script>
                function matchPass() {
                    let pass = document.querySelector("#signup-password");
                    let pass2 = document.querySelector("#signup-password2");
                    let submitButton = document.querySelector(".submit-button");

                    if (pass2.value === "") {
                        pass2.style.border = "2px solid #ccc";
                        submitButton.disabled = false;
                        submitButton.style.backgroundColor = "#B02A37";
                    } else if (pass.value === pass2.value) {
                        pass2.style.border = "2px solid green";
                        submitButton.disabled = false;
                        submitButton.style.backgroundColor = "white";
                    } else {
                        pass2.style.border = "2px solid red";
                        submitButton.disabled = true;
                        submitButton.style.backgroundColor = "grey";
                    }
                }
            </script>                

        </div>



    </body>
</html>
