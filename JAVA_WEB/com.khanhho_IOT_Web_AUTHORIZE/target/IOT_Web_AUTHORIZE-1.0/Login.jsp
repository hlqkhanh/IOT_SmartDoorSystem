
<%@page contentType="text/html" pageEncoding="UTF-8"%>



<html>
    <head>
        <meta charset="UTF-8">
        <title>Smart Lock</title>
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
        <link rel="stylesheet" href="login/style.css">
    </head>
    <body>
        <%@ include file="Header.jsp" %>

        <div class="row login-wrapper">
            <!-- Left side -->
            <div class="col-md-6 left-info text-white">
                <h2 style="color: blue">
                    Nền tảng hỗ trợ sử dụng 
                    <span style="color: blue">Smart Lock </span>
                    <img src="image/vet.png" alt="underline" class="w-[148px] sm:w-[119.41px] md:w-[198px] h-[8.97px] sm:h-3 md:h-3">
                </h2>


                <img src="image/iotlogo.png" alt="alt" style="width: 450px; margin-left: 150px"/>

            </div>

            <!-- Right side (Login Form) -->
            <div class="col-md-6 d-flex justify-content-center" >
                <section class="login-section" style="background-color: #0d1b2a;">
                    <h2>Đăng Nhập</h2>
                    <form action="Login" method="POST">
                        <div class="form-group mb-4">
                            <input type="text" class="form-control" name="username" id="username" placeholder="Nhập username của bạn" required>
                        </div>
                        <div class="form-group mb-4">
                            <input type="password" class="form-control" name="password" id="password" placeholder="Nhập mật khẩu" required>
                        </div>
                        <button type="submit" class="btn btn-submit">Đăng Nhập</button>
                        <div class="text-center mt-3" style="color: white">
                            <p>Chưa có tài khoản?</p>
                            <a href="Register">Đăng ký ngay</a>
                            <p style="color: ${mess_check == 'Login successful' ? 'greenyellow' : 'red'}; margin-top: 15px">
                                ${mess_check}
                            </p>
                        </div> 
                        <hr style="color: white">
                        <div class="social-login">
                            <p style="color: white">Hoặc tiếp tục với</p>
                            <div class="social-icons">
                                <a href="#" class="social-btn microsoft"><i class="fab fa-windows"></i></a>
                                <a href="#" class="social-btn google"><i class="fab fa-google"></i></a>
                                <a href="#" class="social-btn github"><i class="fab fa-github"></i></a>
                            </div>
                        </div>
                    </form>

                    <%
                        Boolean checkLogin = (Boolean) request.getAttribute("checkLogin");
                        if (checkLogin != null && checkLogin == false) {
                    %>
                    <div class="msg" style="background-color: red; color: white;padding: 7px; text-align: center; width: fit-content; justify-self: center; border-radius: 5px">Đăng nhập thất bại!</div>       
                    <%
                        }
                    %>
                </section>
                            
                
            </div>
                            
                          
        </div>



    </body>
</html>
