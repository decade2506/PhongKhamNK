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
