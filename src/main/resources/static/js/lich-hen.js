/*
 * Form tạo / cập nhật lịch hẹn (UC08, UC11):
 *  - chuyển giữa "đã có hồ sơ" và "chưa có hồ sơ", tìm và chọn bệnh nhân;
 *  - nạp khung giờ trống của bác sĩ theo ngày (UC12) và hiển thị thành các nút chọn.
 */
(() => {
    const form = document.getElementById('formLichHen');
    if (!form) return;

    // ----- Người hẹn -----
    const khoiCoHoSo = document.getElementById('khoiCoHoSo');
    const khoiKhongHoSo = document.getElementById('khoiKhongHoSo');
    form.querySelectorAll('input[name="coHoSo"]').forEach((r) => r.addEventListener('change', () => {
        const coHoSo = form.querySelector('input[name="coHoSo"]:checked').value === 'true';
        khoiCoHoSo.classList.toggle('d-none', !coHoSo);
        khoiKhongHoSo.classList.toggle('d-none', coHoSo);
    }));

    const oMa = document.getElementById('maBenhNhan');
    const daChon = document.getElementById('benhNhanDaChon');
    const khoiTim = document.getElementById('timBenhNhan');
    const oTim = document.getElementById('oTimBenhNhan');
    const ketQua = document.getElementById('ketQuaTim');
    let hen = null;

    const chuCaiDau = (ten) => (ten.trim().split(/\s+/).pop() || '?').charAt(0).toUpperCase();

    function chon(bn) {
        oMa.value = bn.ma;
        daChon.querySelector('[data-role="avatar"]').textContent = chuCaiDau(bn.hoTen);
        daChon.querySelector('[data-role="ten"]').textContent = bn.hoTen;
        daChon.querySelector('[data-role="phu"]').textContent = bn.ma + ' · ' + bn.soDienThoai;
        daChon.classList.remove('d-none');
        khoiTim.classList.add('d-none');
        ketQua.classList.add('d-none');
    }

    document.getElementById('doiBenhNhan').addEventListener('click', () => {
        oMa.value = '';
        daChon.classList.add('d-none');
        khoiTim.classList.remove('d-none');
        oTim.value = '';
        oTim.focus();
    });

    oTim.addEventListener('input', () => {
        clearTimeout(hen);
        const q = oTim.value.trim();
        if (q.length < 2) { ketQua.classList.add('d-none'); return; }
        hen = setTimeout(async () => {
            const res = await fetch(oTim.dataset.url + '?q=' + encodeURIComponent(q));
            if (!res.ok) return;
            const ds = await res.json();
            ketQua.replaceChildren();
            if (ds.length === 0) {
                const trong = document.createElement('div');
                trong.className = 'list-group-item small text-secondary';
                trong.textContent = 'Không tìm thấy. Chọn "Chưa có hồ sơ" để nhập họ tên và số điện thoại.';
                ketQua.append(trong);
            }
            ds.forEach((bn) => {
                const nut = document.createElement('button');
                nut.type = 'button';
                nut.className = 'list-group-item list-group-item-action';
                const ten = document.createElement('div');
                ten.className = 'fw-semibold';
                ten.textContent = bn.hoTen;
                const phu = document.createElement('div');
                phu.className = 'small text-secondary';
                phu.textContent = [bn.ma, bn.soDienThoai, bn.namSinh ? 'sinh ' + bn.namSinh : null].filter(Boolean).join(' · ');
                nut.append(ten, phu);
                nut.addEventListener('click', () => chon(bn));
                ketQua.append(nut);
            });
            ketQua.classList.remove('d-none');
        }, 250);
    });

    document.addEventListener('click', (e) => {
        if (!khoiTim.contains(e.target)) ketQua.classList.add('d-none');
    });

    // ----- Khung giờ (UC12) -----
    const chonBacSi = document.getElementById('maBacSi');
    const chonNgay = document.getElementById('ngay');
    const hop = document.getElementById('khungGio');
    let gioDangChon = hop.dataset.gio || '';

    function thongBao(noiDung) {
        const div = document.createElement('div');
        div.className = 'text-secondary small py-3';
        div.textContent = noiDung;
        hop.replaceChildren(div);
        return div;
    }

    async function napKhungGio() {
        const bacSi = chonBacSi.value;
        const ngay = chonNgay.value;
        if (!bacSi || !ngay) { thongBao('Chọn bác sĩ và ngày để xem khung giờ trống.'); return; }

        thongBao('Đang tải khung giờ...');
        const url = new URL(hop.dataset.url, window.location.origin);
        url.searchParams.set('bacSi', bacSi);
        url.searchParams.set('ngay', ngay);
        if (hop.dataset.boQua) url.searchParams.set('boQua', hop.dataset.boQua);
        const res = await fetch(url);
        if (!res.ok) { thongBao('Không tải được khung giờ, vui lòng thử lại.'); return; }
        const cacCa = await res.json();

        if (cacCa.length === 0) {
            const div = thongBao('Bác sĩ không có ca làm việc trong ngày này. ');
            const link = document.createElement('a');
            link.href = hop.dataset.lichLamViec + '?bacSi=' + encodeURIComponent(bacSi) + '&tuan=' + ngay;
            link.textContent = 'Xem lịch làm việc';
            div.append(link);
            return;
        }

        hop.replaceChildren();
        let conTrong = 0;
        cacCa.forEach((ca) => {
            const nhom = document.createElement('div');
            nhom.className = 'mb-3';
            const tieuDe = document.createElement('div');
            tieuDe.className = 'small fw-semibold text-secondary mb-2';
            tieuDe.textContent = 'Ca ' + ca.batDau + ' – ' + ca.ketThuc;
            const luoi = document.createElement('div');
            luoi.className = 'd-flex flex-wrap gap-2';
            ca.khungGios.forEach((k) => {
                const id = 'gio-' + k.gio.replace(':', '');
                const input = document.createElement('input');
                Object.assign(input, { type: 'radio', className: 'btn-check', name: 'gio', id, value: k.gio, disabled: !k.trong });
                input.checked = k.trong && k.gio === gioDangChon;
                input.addEventListener('change', () => { gioDangChon = k.gio; });
                const label = document.createElement('label');
                label.className = 'btn nk-slot ' + (k.trong ? 'btn-outline-primary' : 'btn-light');
                label.htmlFor = id;
                label.textContent = k.gio;
                if (!k.trong) label.title = k.lyDo;
                if (k.trong) conTrong++;
                luoi.append(input, label);
            });
            nhom.append(tieuDe, luoi);
            hop.append(nhom);
        });
        if (conTrong === 0) {
            const het = document.createElement('div');
            het.className = 'alert alert-warning py-2 small mb-0';
            het.textContent = 'Bác sĩ đã kín lịch trong ngày này, vui lòng chọn ngày hoặc bác sĩ khác.';
            hop.append(het);
        }
    }

    chonBacSi.addEventListener('change', napKhungGio);
    chonNgay.addEventListener('change', napKhungGio);
    napKhungGio();
})();
