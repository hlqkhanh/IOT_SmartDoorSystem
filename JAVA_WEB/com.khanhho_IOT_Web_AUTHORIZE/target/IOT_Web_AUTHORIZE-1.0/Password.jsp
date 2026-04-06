<%@page contentType="text/html" pageEncoding="UTF-8"%>


<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Password Management</title>
        

        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
        <link rel="stylesheet" href="password/style.css">
    </head>
    <body>

        <%@include file="Header.jsp" %>
        <div class="container">
            <div class="row g-4 mb-5">
                <div class="col">
                    <div class="card text-center p-4" data-bs-toggle="collapse" data-bs-target="#createPassword">
                        <i class="fas fa-key"></i>
                        <h5>Change Security Key</h5>
                    </div>
                    <div class="collapse mt-3" id="createPassword">
                        <form action="Password" method="POST">
                            <input type="hidden" name="formMessage" value="key">
                            <input type="password" name="oldpass" class="form-control mb-2" placeholder="Old Key" required>
                            <input type="password" name="newpass" class="form-control mb-2" placeholder="New Key" required>
                            <button class="btn btn-warning text-white">Update</button>
                        </form>
                    </div>
                </div>

                <div class="col">
                    <div class="card text-center p-4" data-bs-toggle="collapse" data-bs-target="#changePassword">
                        <i class="fas fa-sync-alt"></i>
                        <h5>Change Password</h5>
                    </div>
                    <div class="collapse mt-3" id="changePassword">
                        <form action="Password" method="POST">
                            <input type="hidden" name="formMessage" value="keypad">
                            <input type="password" name="oldpass" class="form-control mb-2" required placeholder="Old Password" pattern="^\d{4,}$" title="Nhập ít nhất 4 chữ số">
                            <input type="password" name="newpass" class="form-control mb-2" required placeholder="New Password" pattern="^\d{4,}$" title="Nhập ít nhất 4 chữ số">
                            <button class="btn btn-warning text-white">Update</button>
                        </form>
                    </div>
                </div>

               
            </div>
            <%@include file="Notification.jsp" %>
            
        </div>
            
    </body>
</html>