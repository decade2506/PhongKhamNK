// Form nhập / xuất kho (UC31, UC32): hiện tồn kho, đơn vị tính của vật tư đang chọn;
// form xuất giới hạn số lượng theo tồn khả dụng (thanh lý: theo tồn kho).
(() => {
    const chon = document.querySelector('.nk-chon-vat-tu');
    if (!chon) return;
    const thongTin = document.getElementById('thongTinTon');
    const soLuong = document.getElementById('soLuong');
    const dvt = document.querySelector('.nk-dvt');
    const cacLyDo = [...document.querySelectorAll('input[name="lyDo"]')];
    const laXuat = cacLyDo.length > 0;

    const capNhat = () => {
        const o = chon.selectedOptions[0];
        if (!o || !o.value) {
            thongTin.innerHTML = '&nbsp;';
            dvt.textContent = '—';
            soLuong.removeAttribute('max');
            return;
        }
        const ton = Number(o.dataset.ton);
        const donVi = o.dataset.dvt.toLowerCase();
        dvt.textContent = donVi;
        let text = `Tồn kho hiện tại: ${ton} ${donVi} · tối thiểu ${o.dataset.toiThieu}`;
        if (laXuat) {
            const khaDung = Number(o.dataset.khaDung);
            const thanhLy = cacLyDo.some(r => r.checked && r.value === 'Thanh lý');
            const toiDa = thanhLy ? ton : khaDung;
            if (khaDung < ton) text += ` · khả dụng ${khaDung} (${ton - khaDung} thuộc lô đã hết hạn)`;
            text += ` · xuất tối đa ${toiDa}`;
            soLuong.max = toiDa;
            soLuong.classList.toggle('is-invalid', soLuong.value !== '' && Number(soLuong.value) > toiDa);
        }
        thongTin.textContent = text;
    };

    chon.addEventListener('change', capNhat);
    soLuong.addEventListener('input', capNhat);
    cacLyDo.forEach(r => r.addEventListener('change', capNhat));
    capNhat();
})();
