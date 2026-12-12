/*
 * Hộp thoại xác nhận dùng chung cho các thao tác quan trọng (mục 1.4.3 của báo cáo).
 * Cách dùng: thêm data-confirm vào form, có thể kèm tiêu đề và nhãn nút.
 *   <form method="post" th:action="@{...}" data-confirm="Hủy lịch hẹn này?"
 *         data-confirm-title="Hủy lịch hẹn" data-confirm-button="Hủy lịch" data-confirm-variant="danger">
 */
document.addEventListener('DOMContentLoaded', () => {
    const modalEl = document.getElementById('xacNhanModal');
    if (!modalEl) return;

    const modal = new bootstrap.Modal(modalEl);
    const tieuDe = modalEl.querySelector('[data-role="tieu-de"]');
    const noiDung = modalEl.querySelector('[data-role="noi-dung"]');
    const nutDongY = modalEl.querySelector('[data-role="dong-y"]');
    let formDangCho = null;

    document.addEventListener('submit', (e) => {
        const form = e.target;
        if (!form.matches('form[data-confirm]') || form.dataset.daXacNhan === '1') return;
        e.preventDefault();
        formDangCho = form;
        tieuDe.textContent = form.dataset.confirmTitle || 'Xác nhận thao tác';
        noiDung.textContent = form.dataset.confirm;
        nutDongY.textContent = form.dataset.confirmButton || 'Đồng ý';
        nutDongY.className = 'btn btn-' + (form.dataset.confirmVariant || 'primary');
        modal.show();
    });

    nutDongY.addEventListener('click', () => {
        if (!formDangCho) return;
        formDangCho.dataset.daXacNhan = '1';
        modal.hide();
        formDangCho.requestSubmit();
    });

    modalEl.addEventListener('hidden.bs.modal', () => {
        if (formDangCho && formDangCho.dataset.daXacNhan !== '1') formDangCho = null;
    });

    // Mở đúng tab theo #hash trên URL (ví dụ /benh-nhan/BN0001#tab-tien-trinh)
    if (location.hash) {
        const nutTab = document.querySelector('[data-bs-toggle="tab"][data-bs-target="' + CSS.escape(location.hash) + '"]');
        if (nutTab) bootstrap.Tab.getOrCreateInstance(nutTab).show();
    }

    // Tự ẩn thông báo thành công sau 5 giây
    document.querySelectorAll('.alert[data-tu-an]').forEach((el) => {
        setTimeout(() => bootstrap.Alert.getOrCreateInstance(el).close(), 5000);
    });
});

// Tách khỏi listener trên để vẫn chạy ở trang không có hộp thoại xác nhận (#xacNhanModal)
document.addEventListener('DOMContentLoaded', () => {
    /*
     * Trạng thái đang xử lý (mục 1.4.4): khi form thật sự được gửi, khóa các nút submit và hiện spinner.
     * Kiểm tra sau khi mọi handler submit khác đã chạy (setTimeout 0): nếu submit bị chặn (người dùng hủy
     * hộp thoại data-confirm ở trên, hoặc script kiểm tra phía client báo lỗi) thì không khóa.
     * Lúc này trình duyệt đã lấy xong dữ liệu form nên khóa nút không làm mất name/value của nút đã bấm.
     */
    const moKhoa = (form) => {
        form.querySelectorAll('[data-dang-xu-ly]').forEach((nut) => {
            nut.disabled = false;
            nut.innerHTML = nut.dataset.noiDungCu;
            delete nut.dataset.dangXuLy;
            delete nut.dataset.noiDungCu;
        });
        delete form.dataset.daXacNhan;
    };

    document.addEventListener('submit', (e) => {
        const form = e.target;
        if (form.target === '_blank') return;
        setTimeout(() => {
            if (e.defaultPrevented) return;
            const cacNut = form.querySelectorAll('button[type="submit"], button:not([type]), input[type="submit"]');
            const nutBam = e.submitter && form.contains(e.submitter) ? e.submitter : cacNut[0];
            cacNut.forEach((nut) => {
                if (nut.dataset.dangXuLy) return;
                nut.dataset.dangXuLy = '1';
                nut.dataset.noiDungCu = nut.innerHTML;
                nut.disabled = true;
                if (nut === nutBam && nut.tagName === 'BUTTON') {
                    nut.innerHTML = '<span class="spinner-border spinner-border-sm me-1" aria-hidden="true"></span>'
                        + '<span role="status">Đang xử lý…</span>';
                }
            });
        }, 0);
    });

    // Quay lại trang bằng nút Back (trang lấy từ bộ nhớ đệm) thì mở khóa các nút còn đang khóa
    window.addEventListener('pageshow', (e) => {
        if (e.persisted) document.querySelectorAll('form').forEach(moKhoa);
    });
});
