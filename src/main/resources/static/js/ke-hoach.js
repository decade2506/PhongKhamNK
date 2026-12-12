/*
 * Form lập kế hoạch điều trị (UC16): thêm / bỏ giai đoạn, đánh lại chỉ số tên trường
 * (giaiDoans[i].xxx) cho Spring, tính chi phí dự kiến theo các dịch vụ đã chọn.
 */
(() => {
    const form = document.getElementById('formKeHoach');
    if (!form) return;

    const ds = document.getElementById('dsGiaiDoan');
    const mau = document.getElementById('mauGiaiDoan');
    const tong = document.getElementById('tongChiPhi');
    const theoGiaiDoan = document.getElementById('chiPhiTheoGiaiDoan');
    const tien = (so) => so.toLocaleString('vi-VN') + ' ₫';

    function danhLaiChiSo() {
        ds.querySelectorAll('.nk-giai-doan').forEach((card, i) => {
            card.querySelector('[data-role="stt"]').textContent = i + 1;
            card.querySelectorAll('[name^="giaiDoans["]').forEach((o) => {
                o.name = o.name.replace(/^giaiDoans\[\d+]/, 'giaiDoans[' + i + ']');
            });
            // Luôn giữ ít nhất một giai đoạn trên form
            card.querySelector('[data-role="xoa"]').disabled = ds.children.length === 1;
        });
    }

    function tinhChiPhi() {
        let tongCong = 0;
        theoGiaiDoan.replaceChildren();
        ds.querySelectorAll('.nk-giai-doan').forEach((card, i) => {
            let cong = 0;
            card.querySelectorAll('input[type="checkbox"]:checked').forEach((o) => { cong += Number(o.dataset.gia); });
            tongCong += cong;
            const ten = card.querySelector('[name$=".tenGiaiDoan"]').value.trim();
            const li = document.createElement('li');
            li.className = 'd-flex justify-content-between gap-2 py-1';
            const trai = document.createElement('span');
            trai.className = 'text-secondary text-truncate';
            trai.textContent = (i + 1) + '. ' + (ten || 'Giai đoạn chưa đặt tên');
            const phai = document.createElement('span');
            phai.className = 'fw-semibold text-nowrap';
            phai.textContent = tien(cong);
            li.append(trai, phai);
            theoGiaiDoan.append(li);
        });
        tong.textContent = tien(tongCong);
    }

    document.getElementById('themGiaiDoan').addEventListener('click', () => {
        const i = ds.children.length;
        const ban = mau.content.cloneNode(true);
        ban.querySelectorAll('[name]').forEach((o) => { o.name = o.name.replace('__i__', i); });
        ds.append(ban);
        danhLaiChiSo();
        tinhChiPhi();
        ds.lastElementChild.querySelector('[name$=".tenGiaiDoan"]').focus();
    });

    ds.addEventListener('click', (e) => {
        const nut = e.target.closest('[data-role="xoa"]');
        if (!nut || ds.children.length === 1) return;
        nut.closest('.nk-giai-doan').remove();
        danhLaiChiSo();
        tinhChiPhi();
    });

    ds.addEventListener('change', tinhChiPhi);
    ds.addEventListener('input', (e) => { if (e.target.name && e.target.name.endsWith('.tenGiaiDoan')) tinhChiPhi(); });

    danhLaiChiSo();
    tinhChiPhi();
})();
