
package service;

import dao.UserDAO;
import entity.SecurityKey;
import entity.User;
import utils.FlaskRequestSender;

public class UserService {
    public boolean checkKey(String key) {
        return key.equals(SecurityKey.getSECURITY_KEY());
    }

    // ❌ Không dùng DAO nữa → gọi Flask để kiểm tra username tồn tại
    public boolean isExistUsername(String username) {
        return FlaskRequestSender.checkUsernameExist(username);
    }

    // 👉 Gửi đăng ký qua Flask
    public boolean registerUser(User user) {
        return FlaskRequestSender.sendRegisterUser(
                user.getUsername(),
                user.getFullname(),
                user.getEmail(),
                user.getPhone(),
                user.getPassword(),
                user.getDoors().isEmpty() ? null : user.getDoors().get(0)+"" // nếu có doorId
        );
    }

    // 👉 Gửi login qua Flask, trả về user nếu đúng
    public User checkLogin(String username, String password) {
        return FlaskRequestSender.sendLoginUser(username, password);
    }
}
