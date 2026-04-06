// Mở ảnh lớn khi nhấn vào ảnh nhỏ
function showFullImage(src) {
    const dialog = document.getElementById('imageDialog');
    const img = document.getElementById('dialogImage');
    img.src = src;
    dialog.showModal();
}

function toggleDropdown(id) {
    // Ẩn tất cả dropdown khác
    document.querySelectorAll('.dropdown-menu').forEach(menu => {
        if (menu.id !== id)
            menu.style.display = 'none';
    });

    const menu = document.getElementById(id);
    menu.style.display = (menu.style.display === 'block') ? 'none' : 'block';
}

function filterByType(type) {
    document.getElementById('typeDropdown').style.display = 'none';
    const rows = document.querySelectorAll(".modern-table tbody tr");

    rows.forEach(row => {
        const cellType = row.cells[1].innerText.toUpperCase();
        const match = type === '' || cellType === type.toUpperCase();
        row.style.display = match ? '' : 'none';
    });
    document.getElementById("type-dropdown").style.display = "none";
}

function filterByMethod(method) {
    document.getElementById('methodDropdown').style.display = 'none';
    const rows = document.querySelectorAll(".modern-table tbody tr");

    rows.forEach(row => {
        const cellMethod = row.cells[2].innerText.toUpperCase();
        const match = method === '' || cellMethod === method.toUpperCase();
        row.style.display = match ? '' : 'none';
    });
    document.getElementById("method-dropdown").style.display = "none";
}



function toggleTimeDropdown() {
    const dropdown = document.getElementById("timeDropdown");
    dropdown.style.display = (dropdown.style.display === "block") ? "none" : "block";
}

function applyTimeFilter(event) {
    event.stopPropagation();
    const from = document.getElementById("from-date").value;
    const to = document.getElementById("to-date").value;

    const params = new URLSearchParams(window.location.search);
    if (from)
        params.set("from", from);
    if (to)
        params.set("to", to);

    window.location.href = window.location.pathname + "?" + params.toString();
}

document.addEventListener("click", function (event) {
    const isDropdown = event.target.closest(".dropdown-menu");
    const isHeader = event.target.closest(".filter-header");
    
    const isUserDropdown = event.target.closest("#userDropdownToggle");

    if (!isDropdown && !isHeader && !isUserDropdown) {
        document.querySelectorAll(".dropdown-menu").forEach(menu => {
            menu.style.display = "none";
        });
    }
});

