// Lập hóa đơn (UC23): chọn tất cả và tính tổng tiền theo các dịch vụ đã chọn.
// Ghi nhận thanh toán (UC27): nút "Thanh toán toàn bộ" điền số tiền còn lại.
(() => {
    const dinhDang = (so) => new Intl.NumberFormat('vi-VN').format(so) + ' ₫';

    const form = document.getElementById('formLapHoaDon');
    if (form) {
        const cacO = [...form.querySelectorAll('.nk-chon-dvth')];
        const chonTatCa = document.getElementById('chonTatCa');
        const capNhat = () => {
            const daChon = cacO.filter(o => o.checked);
            const tong = daChon.reduce((s, o) => s + Number(o.dataset.gia), 0);
            document.getElementById('soDaChon').textContent = daChon.length;
            document.getElementById('tongTien').textContent = dinhDang(tong);
            document.getElementById('nutLap').disabled = daChon.length === 0;
            chonTatCa.checked = daChon.length === cacO.length;
            chonTatCa.indeterminate = daChon.length > 0 && daChon.length < cacO.length;
            cacO.forEach(o => o.closest('tr').classList.toggle('table-active', o.checked));
        };
        chonTatCa.addEventListener('change', () => {
            cacO.forEach(o => { o.checked = chonTatCa.checked; });
            capNhat();
        });
        cacO.forEach(o => o.addEventListener('change', capNhat));
        // Bấm vào bất kỳ chỗ nào trên dòng cũng chọn / bỏ chọn dịch vụ
        form.querySelectorAll('tbody tr').forEach(tr => tr.addEventListener('click', (e) => {
            if (e.target.closest('input, label, a')) return;
            const o = tr.querySelector('.nk-chon-dvth');
            o.checked = !o.checked;
            capNhat();
        }));
        capNhat();
    }

    document.querySelectorAll('.nk-tra-het').forEach(a => a.addEventListener('click', (e) => {
        e.preventDefault();
        const o = document.getElementById('soTien');
        o.value = a.dataset.conLai;
        o.focus();
    }));
})();
