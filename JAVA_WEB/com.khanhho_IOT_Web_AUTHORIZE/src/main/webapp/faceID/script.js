// Tự động ẩn tất cả các alert có class "alert-auto-hide" sau 5 giây
window.addEventListener("DOMContentLoaded", () => {
  const alerts = document.getElementsByClassName("alert-auto-hide");

  Array.from(alerts).forEach(alertBox => {
    setTimeout(() => {
      alertBox.style.transition = "opacity 0.5s ease, transform 0.5s ease";
      alertBox.style.opacity = "0";
      alertBox.style.transform = "scale(0.9)";
      setTimeout(() => alertBox.style.display = "none", 500);
    }, 5000);
  });
});