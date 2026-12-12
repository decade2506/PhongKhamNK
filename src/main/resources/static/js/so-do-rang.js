/*
 * Sơ đồ răng FDI ở trang lần khám (UC15).
 * Trạng thái lưu trong các input ẩn soRang / tinhTrang / ghiChuRang của #cacRang để gửi kèm form.
 * Không có hộp thoại #rangModal (người xem không phải bác sĩ khám) thì sơ đồ chỉ để xem.
 */
(() => {
    const soDo = document.getElementById('soDoRang');
    if (!soDo) return;

    const cacTinhTrang = soDo.dataset.tinhTrang.split('|');
    const hop = document.getElementById('cacRang');
    const ds = document.getElementById('dsRang');
    const modalEl = document.getElementById('rangModal');

    // Đọc trạng thái ban đầu từ input ẩn do server dựng
    const trangThai = new Map();
    const so = hop.querySelectorAll('input[name="soRang"]');
    const tt = hop.querySelectorAll('input[name="tinhTrang"]');
    const gc = hop.querySelectorAll('input[name="ghiChuRang"]');
    so.forEach((o, i) => trangThai.set(Number(o.value), { tinhTrang: tt[i].value, ghiChu: gc[i] ? gc[i].value : '' }));

    const lopMau = (tinhTrang) => {
        const i = cacTinhTrang.indexOf(tinhTrang);
        return 'nk-rang-' + (i >= 0 ? i : cacTinhTrang.length - 1);
    };

    function veLai() {
        // Nút răng
        soDo.querySelectorAll('.nk-rang').forEach((nut) => {
            const r = trangThai.get(Number(nut.dataset.so));
            nut.className = 'nk-rang' + (r ? ' ' + lopMau(r.tinhTrang) : '');
            nut.title = r ? r.tinhTrang + (r.ghiChu ? ': ' + r.ghiChu : '') : 'Răng ' + nut.dataset.so;
            nut.disabled = !modalEl && !r;
        });

        // Input ẩn
        hop.replaceChildren();
        const cacSo = [...trangThai.keys()].sort((a, b) => a - b);
        cacSo.forEach((s) => {
            const r = trangThai.get(s);
            [['soRang', s], ['tinhTrang', r.tinhTrang], ['ghiChuRang', r.ghiChu || '']].forEach(([ten, giaTri]) => {
                const input = document.createElement('input');
                Object.assign(input, { type: 'hidden', name: ten, value: giaTri });
                hop.append(input);
            });
        });

        // Danh sách tóm tắt
        ds.replaceChildren();
        if (cacSo.length === 0) {
            const p = document.createElement('div');
            p.className = 'small text-secondary';
            p.textContent = 'Chưa ghi nhận răng nào. Các răng không đánh dấu được xem là bình thường.';
            ds.append(p);
            return;
        }
        const ul = document.createElement('ul');
        ul.className = 'list-unstyled small mb-0 nk-ds-rang';
        cacSo.forEach((s) => {
            const r = trangThai.get(s);
            const li = document.createElement('li');
            const o = document.createElement('i');
            o.className = 'nk-o ' + lopMau(r.tinhTrang);
            const b = document.createElement('strong');
            b.textContent = 'Răng ' + s + ': ';
            li.append(o, b, document.createTextNode(r.tinhTrang + (r.ghiChu ? ' (' + r.ghiChu + ')' : '')));
            ul.append(li);
        });
        ds.append(ul);
    }

    if (modalEl) {
        const modal = new bootstrap.Modal(modalEl);
        const chon = document.getElementById('rangTinhTrang');
        const ghiChu = document.getElementById('rangGhiChu');
        let rangDangSua = null;

        soDo.addEventListener('click', (e) => {
            const nut = e.target.closest('.nk-rang');
            if (!nut) return;
            rangDangSua = Number(nut.dataset.so);
            const r = trangThai.get(rangDangSua);
            modalEl.querySelector('[data-role="so"]').textContent = rangDangSua;
            chon.value = r ? r.tinhTrang : '';
            ghiChu.value = r ? r.ghiChu : '';
            modal.show();
        });

        modalEl.addEventListener('shown.bs.modal', () => chon.focus());

        modalEl.querySelector('[data-role="luu"]').addEventListener('click', () => {
            if (chon.value) {
                trangThai.set(rangDangSua, { tinhTrang: chon.value, ghiChu: ghiChu.value.trim() });
            } else {
                trangThai.delete(rangDangSua);
            }
            modal.hide();
            veLai();
        });
    }

    veLai();
})();
