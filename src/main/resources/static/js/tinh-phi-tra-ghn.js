(function () {
    'use strict';
    var box = document.querySelector('[data-ghn-return-quote]');
    if (!box) return;

    var province = document.getElementById('ghnTraTinh');
    var district = document.getElementById('ghnTraHuyen');
    var ward = document.getElementById('ghnTraXa');
    var button = box.querySelector('[data-ghn-return-calculate]');
    var status = box.querySelector('[data-ghn-return-status]');
    var fee = document.getElementById('phiGuiTra');
    var form = document.querySelector('[data-return-approval]');

    function fill(select, items, placeholder) {
        select.replaceChildren(new Option(placeholder, ''));
        items.forEach(function (item) { select.add(new Option(item.ten, item.id)); });
        select.disabled = items.length === 0;
    }

    async function locations(level, id) {
        var query = new URLSearchParams({ cap: level });
        if (id) query.set('ma', id);
        var response = await fetch('/quan-ly/van-chuyen/ghn/dia-chi?' + query.toString(), {
            cache: 'no-store', headers: { 'Accept': 'application/json' }
        });
        var result = await response.json();
        if (!response.ok) throw new Error(result.error || 'Chưa tải được danh mục địa chỉ GHN.');
        return result;
    }

    locations('tinh').then(function (items) {
        fill(province, items, 'Chọn tỉnh / thành phố');
    }).catch(function (error) {
        status.textContent = error.message;
    });

    province.addEventListener('change', async function () {
        fill(district, [], 'Đang tải quận / huyện…');
        fill(ward, [], 'Chọn phường / xã');
        if (!province.value) { district.disabled = true; district.options[0].textContent = 'Chọn quận / huyện'; return; }
        try { fill(district, await locations('huyen', province.value), 'Chọn quận / huyện'); }
        catch (error) { status.textContent = error.message; }
    });

    district.addEventListener('change', async function () {
        fill(ward, [], 'Đang tải phường / xã…');
        if (!district.value) { ward.disabled = true; ward.options[0].textContent = 'Chọn phường / xã'; return; }
        try { fill(ward, await locations('xa', district.value), 'Chọn phường / xã'); }
        catch (error) { status.textContent = error.message; }
    });

    button.addEventListener('click', async function () {
        status.textContent = '';
        if (!province.value || !district.value || !ward.value) {
            status.textContent = 'Vui lòng chọn đủ tỉnh, huyện và phường/xã của khách.';
            (!province.value ? province : (!district.value ? district : ward)).focus();
            return;
        }
        button.disabled = true;
        button.textContent = 'Đang lấy báo giá…';
        try {
            var data = new URLSearchParams({
                tinh: province.value,
                huyen: district.value,
                xa: ward.value,
                csrf: form.querySelector('input[name="csrf"]').value
            });
            var response = await fetch(box.dataset.url, {
                method: 'POST', cache: 'no-store',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8', 'Accept': 'application/json' },
                body: data.toString()
            });
            var result = await response.json();
            if (!response.ok) throw new Error(result.error || 'GHN chưa tính được phí gửi trả.');
            var amount = Number(result.phi);
            if (!Number.isSafeInteger(amount) || amount < 0) throw new Error('GHN trả về phí không hợp lệ.');
            fee.value = amount;
            fee.dispatchEvent(new Event('input', { bubbles: true }));
            status.textContent = 'Phí GHN chiều khách gửi về cửa hàng: ' + amount.toLocaleString('vi-VN') + ' đ. Hãy đối chiếu biên nhận.';
        } catch (error) {
            status.textContent = error.message;
        } finally {
            button.disabled = false;
            button.textContent = 'Tính phí GHN';
        }
    });
})();
